# Setup and Run Guide

This project is a Spring Boot REST API for order analytics and product data. It does not include a web UI.

## Requirements

- Windows 10 or 11
- JDK 17 or newer
- Apache Maven 3.9 or newer

## Install Java

In PowerShell, you can install a JDK with Windows Package Manager:

```powershell
winget install --id ojdkbuild.openjdk.17.jdk --exact
```

Close and reopen the terminal after installation, then verify:

```powershell
java -version
```

If `java` is not recognized, set `JAVA_HOME` to the installed JDK directory and add its `bin` folder to your Windows `Path`. For example:

```text
JAVA_HOME=C:\Program Files\ojdkbuild\java-17-openjdk-<installed-version>
Path includes %JAVA_HOME%\bin
```

Use the actual directory name installed on your computer.

## Install Maven

1. Download the binary ZIP from the [Apache Maven download page](https://maven.apache.org/download.cgi).
2. Extract it to a stable location, for example `C:\Tools\apache-maven`.
3. Add the Maven `bin` folder (for example, `C:\Tools\apache-maven\bin`) to your Windows `Path`.
4. Open a new PowerShell terminal and verify:

```powershell
mvn -version
```

The output should report Maven 3.9 or newer and Java 17 or newer.

## Run the application

In PowerShell, change to the project root (the directory containing `pom.xml`):

```powershell
cd 'D:\Research And Development\SpecToShip Project All Details\POC For Testing\Improvements and Enhancements POC\order-analytics-poc'
mvn spring-boot:run
```

Wait for Spring Boot to finish starting. The API listens on port `8080`. The first run may take longer while Maven downloads dependencies.

If you are in the `src` directory, return to the project root first:

```powershell
cd ..
```

If `mvn` is not recognized, Maven is not on `Path`; complete the Maven installation steps above or invoke `mvn.cmd` by its full path.

## Check the API

Open this URL in a browser:

```text
http://localhost:8080/api/dashboard/stats
```

It should return dashboard statistics as JSON. Other available endpoints include:

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/products` | Product catalog |
| GET | `/api/products/{id}` | Product details |
| GET | `/api/products/{id}/market-data` | Market data for a product |
| GET | `/api/orders/summary` | Order summaries |
| GET | `/api/analytics/product-sales` | Product sales |
| GET | `/api/dashboard/stats` | Dashboard statistics |
| GET | `/api/reports/orders.csv` | CSV export of order lines |

## Stop the application

Focus the terminal running Spring Boot and press `Ctrl+C`.

## Run tests

From the project root, run:

```powershell
mvn test
```

## Data and configuration

The application uses an in-memory H2 database. Sample data is seeded at startup, and the database is recreated when the application stops. The default server port and database settings are in `src/main/resources/application.properties`.
