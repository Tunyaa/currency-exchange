Currency Exchange REST API
REST API для работы с валютами и обменными курсами. Позволяет просматривать и редактировать список валют и курсов, а также конвертировать произвольные суммы из одной валюты в другую. Веб-интерфейс не предусмотрен — только HTTP/JSON.

Демо: http://193.124.80.247:8080/exchange

Стек
Java 25 (OpenJDK)

Jakarta Servlet 6.1 (без Spring)

Apache Tomcat 11

SQLite через JDBC (sqlite-jdbc)

Jackson для JSON

Maven для сборки

Требования
JDK 25

Maven 3.9+

Tomcat 11

Установка и запуск
1. Клонировать репозиторий

git clone https://github.com/Tunyaa/currency-exchange.git
cd currency-exchange
2. Собрать WAR

mvn clean package
В target/ появится exchange.war.

3. ⚠️ Настроить Tomcat — обязательно
В conf/server.xml в блоке <Connector port="8080" ...> добавить атрибут:

xml
parseBodyMethods="POST,PATCH"
Без этого PATCH-запросы не будут парсить поля формы, rate всегда будет null.

4. Задеплоить
Скопировать target/exchange.war в TOMCAT_HOME/webapps/ и запустить Tomcat:


$TOMCAT_HOME/bin/startup.sh    # Linux/Mac
%TOMCAT_HOME%\bin\startup.bat  # Windows
Подождать 10–15 секунд, пока WAR распакуется и приложение инициализирует схему БД.

5. Проверить

curl http://193.124.80.247:8080/exchange/currencies
# []
Приложение доступно по адресу http://193.124.80.247:8080/exchange/.

База данных: файл exchange.db создаётся автоматически в рабочей директории Tomcat (TOMCAT_HOME/bin/exchange.db). Схема читается из schema.sql (в classpath, WEB-INF/classes/schema.sql) и применяется один раз при старте классом DatabaseInitializer.

Расположение БД можно переопределить:

Файл db.properties (src/main/resources/db.properties):

properties
db.url=jdbc:sqlite:exchange.db
Переменная окружения DB_URL — имеет приоритет над файлом:


DB_URL=jdbc:sqlite:/var/lib/exchange/exchange.db
На сервере задаётся через systemd:

ini
Environment="DB_URL=jdbc:sqlite:/var/lib/exchange/exchange.db"
Endpoints
Метод	Путь	Тело (form-urlencoded)	Успех	Ошибки
GET	/currencies	—	200 JSON-массив	—
GET	/currency/{code}	—	200 JSON-объект	400 (невалидный код), 404
POST	/currencies	name, code, sign	201 JSON-объект	400, 409 (дубликат code)
GET	/exchangeRates	—	200 JSON-массив	—
GET	/exchangeRate/{pair}	—	200 JSON-объект	400 (невалидная пара), 404
POST	/exchangeRates	baseCurrencyCode, targetCurrencyCode, rate	201 JSON-объект	400, 404 (валюта не найдена), 409
PATCH	/exchangeRate/{pair}	rate	200 JSON-объект	400, 404
GET	/exchange?from=&to=&amount=	—	200 JSON-объект	400, 404 (валюта или курс не найдены)
Коды валют — три латинские буквы ([A-Z]{3}), регистр не важен: usd нормализуется в USD. Валидация выполняется во всех эндпоинтах через CurrencyCodeValidator.

Примеры запросов
Создать валюту

curl -i -X POST http://193.124.80.247:8080/exchange/currencies -d "name=US Dollar&code=USD&sign=$"
Список валют

curl -i http://193.124.80.247:8080/exchange/currencies
Одна валюта

curl -i http://193.124.80.247:8080/exchange/currency/USD
Создать курс

curl -i -X POST http://193.124.80.247:8080/exchange/exchangeRates -d "baseCurrencyCode=USD&targetCurrencyCode=RUB&rate=90"
Список курсов

curl -i http://193.124.80.247:8080/exchange/exchangeRates
Один курс

curl -i http://193.124.80.247:8080/exchange/exchangeRate/USDRUB
Обновить курс

curl -i -X PATCH http://193.124.80.247:8080/exchange/exchangeRate/USDRUB -d "rate=95"
Конвертация

curl -i "http://193.124.80.247:8080/exchange/exchange?from=USD&to=RUB&amount=100"
Ответ:

json
{
  "baseCurrency": {"id": 1, "name": "US Dollar", "code": "USD", "sign": "$"},
  "targetCurrency": {"id": 2, "name": "Russian Ruble", "code": "RUB", "sign": "₽"},
  "rate": 95.000000,
  "amount": 100,
  "convertedAmount": 9500.000000
}
Логика конвертации
Если прямой пары нет — алгоритм ищет в порядке приоритета:

Прямой курс — есть from → to.

Обратный курс — есть to → from, тогда коэффициент = 1 / rate(to → from).

Транзитный курс через USD — есть from → USD (обратный) и USD → to (прямой). Коэффициент = произведение двух плеч.

Если ни один сценарий не подходит — 404 "Exchange rate not found: FROM -> TO".


Коды ответов
Код	Когда
200	Успешный GET/PATCH
201	Успешное создание (POST)
400	Неверные параметры: отсутствуют поля формы, пустые, невалидный code, невалидный rate/amount, отрицательный rate, отрицательный amount, from == to
404	Сущность не найдена (валюта, курс, пара)
409	Дубликат (code валюты или пара курса уже существует)
500	Внутренняя ошибка сервера (RepositoryException, непойманное исключение)
Все ошибки возвращаются в едином формате:



## Структура проекта


src/
└── main/
    ├── java/
    │   └── tunyaa/
    │       └── currencyexchange/
    │           ├── config/
    │           │   ├── AppContextListener.java       # Создание зависимостей, ServletContext
    │           │   ├── DatabaseInitializer.java      # Применяет schema.sql при старте
    │           │   └── DbConfig.java                 # URL БД (db.properties + DB_URL)
    │           │
    │           ├── currency/
    │           │   ├── Currency.java
    │           │   ├── CurrencyController.java       # GET /currency/{code}
    │           │   ├── CurrencyListController.java   # GET, POST /currencies
    │           │   ├── CurrencyRepository.java
    │           │   ├── CurrencyResponse.java          # DTO
    │           │   ├── CurrencyService.java
    │           │   └── JdbcCurrencyRepository.java
    │           │
    │           ├── exception/
    │           │   ├── CurrencyNotFoundException.java
    │           │   ├── DuplicateException.java
    │           │   ├── ExchangeRateNotFoundException.java
    │           │   ├── RateNotFoundException.java
    │           │   └── RepositoryException.java
    │           │
    │           ├── exchange/
    │           │   ├── ExchangeController.java       # GET /exchange
    │           │   ├── ExchangeResponse.java          # DTO
    │           │   ├── ExchangeService.java           # Оркестрация + calculate
    │           │   └── findcoefficient/
    │           │       └── FindCoefficient.java      # Прямой / обратный / транзит через USD
    │           │
    │           ├── exchangerate/
    │           │   ├── ExchangeRate.java
    │           │   ├── ExchangeRateController.java   # GET, POST /exchangeRates
    │           │   ├── ExchangeRatePairController.java # GET, PATCH /exchangeRate/{pair}
    │           │   ├── ExchangeRateRepository.java
    │           │   ├── ExchangeRateResponse.java      # DTO
    │           │   ├── ExchangeRateService.java
    │           │   └── JdbcExchangeRateRepository.java
    │           │
    │           ├── filter/
    │           │   └── ExceptionHandlingFilter.java
    │           │
    │           └── util/
    │               ├── CurrencyCodeValidator.java   # [A-Z]{3}, trim, toUpperCase
    │               ├── ErrorResponse.java             # DTO ошибки
    │               └── JsonUtil.java                  # Jackson ObjectMapper
    │
    └── resources/
        ├── db.properties                             # db.url=jdbc:sqlite:exchange.db
        └── schema.sql                                # CREATE TABLE currencies, exchange_rates

