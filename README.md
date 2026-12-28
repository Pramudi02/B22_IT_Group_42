# B22_IT_Group_42

IS4600 IT Quality Assurance - test automation for the QA Training App.

Cucumber + Playwright (Java, Maven)

## Structure

- `app/` - the application under test
- `src/test/java/com/group42/common` - shared code
- `src/test/java/com/group42/m1category` ... `m6catalog` - one folder per member

Each member folder has the same layers:

| Folder | Holds |
|---|---|
| `features` | scenarios in Gherkin |
| `steps` | step definitions and assertions |
| `pages` | page objects (UI) |
| `api` | API classes |

## Setup

Needs Java 21 or newer, MySQL 8 and Google Chrome. Without Maven installed, use `./mvnw` (Windows: `.\mvnw`) instead of `mvn`.

1. Copy `qa-training-app.jar` and `application.yml` into `app/`.
2. Copy `config.local.example.properties` to `config.local.properties` and fill in the passwords.
3. Start the app and keep it running:

   ```
   cd app
   java -jar qa-training-app.jar
   ```

## Run

In PowerShell keep the quotes around the `-D` options.

| Command | Runs |
|---|---|
| `mvn test` | everything |
| `mvn test "-Dcucumber.filter.tags=@smoke"` | setup check |
| `mvn test "-Dcucumber.filter.tags=@m6 and @api"` | one member's API tests |
| `mvn test "-Dcucumber.filter.tags=@G42-M6-UI-01"` | one test case |
| `mvn test "-Dheadless=false" "-Dslow.motion.ms=500"` | with the browser visible |

## Reports

- `target/cucumber-report.html` after every run
- `mvn allure:serve` opens the Allure report

A scenario tagged `@bug` covers a defect from our bug report. It fails until the app is fixed.

Working on your part: see [docs/GUIDE.md](docs/GUIDE.md).

## Members

| Member | Index | Area | Folder |
|---|---|---|---|
| M1 | 224169D | Category Management | `m1category` |
| M2 | 224073D | Plant Management | `m2plant` |
| M3 | 225090J | Sales Management | `m3sales` |
| M4 | 224187F | Registration, Plant Details, My Purchases | `m4client` |
| M5 | 224176V | User Management, Dashboard | `m5users` |
| M6 | 224220D | Plant Catalog, Buy Plant | `m6catalog` |
