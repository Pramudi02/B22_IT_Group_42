# B22_IT_Group_42

IS4600 IT Quality Assurance - automated API and UI tests for the QA Training App.

Built with Cucumber, Playwright, Java and Maven.

## Architecture

![Test automation architecture](docs/architecture.png)

## Setup

Do this once. Use PowerShell or Git Bash.

**1. Install** Java 21 or newer, MySQL 8 or newer, and Google Chrome. Maven is not needed, the project brings its own (`mvnw`).

**2. Get the project**

```
git clone https://github.com/Pramudi02/B22_IT_Group_42.git
cd B22_IT_Group_42
```

**3. Add the app.** Copy `qa-training-app.jar` and `application.yml` from the Task 3 zip into the `app` folder.

**4. Create the database.** Run this in MySQL. Use the password under `datasource` in `app/application.yml`.

```sql
CREATE DATABASE qa_training_app;
CREATE USER 'qa_user'@'%' IDENTIFIED BY '<password>';
GRANT ALL PRIVILEGES ON qa_training_app.* TO 'qa_user'@'%';
```

Skip this step if you have already run the app on your computer.

**5. Add the passwords.** Copy `config.local.example.properties`, name the copy `config.local.properties` and fill in the admin and client passwords. They are under `seed` in `app/application.yml`.

## Run the tests

**1. Start the app** in one terminal and leave it open:

```
cd app
java -jar qa-training-app.jar
```

It is ready when http://localhost:8080/api/health shows `"status":"UP"`.

**2. Check the setup** in a second terminal, in the project folder:

```
./mvnw clean test "-Dcucumber.filter.tags=@smoke"
```

It should end with `4 scenarios (4 passed)`.

**3. Run the tests**

| To run | Command |
|---|---|
| All tests of all members | `./mvnw clean test` |
| One member | `./mvnw clean test "-Dcucumber.filter.tags=@m6"` |
| One member, API only (or `@ui`) | `./mvnw clean test "-Dcucumber.filter.tags=@m6 and @api"` |
| One test case | `./mvnw clean test "-Dcucumber.filter.tags=@G42-M6-UI-01"` |

To watch the browser, add `"-Dheadless=false" "-Dslow.motion.ms=500"`.

Scenarios tagged `@bug` check the defects in our bug report. They fail until the app is fixed, so a full run ends with `BUILD FAILURE`. To leave them out, use `"-Dcucumber.filter.tags=not @bug"`.

## See the report

After a run:

```
./mvnw allure:serve
```

This opens the Allure report in the browser. Press Ctrl+C to stop it. There is also a simple report in `target/cucumber-report.html`.

## Jenkins

The [Jenkinsfile](Jenkinsfile) runs the tests and publishes the Allure report. New commits on GitHub are built automatically.

**1. Start the app**, then start Jenkins in a second terminal, in the project folder:

```
./jenkins/start-jenkins.cmd
```

The first start downloads Jenkins and can take 10 to 20 minutes. Press Ctrl+C to stop it.

**2. Open** http://localhost:9090 and log in as `admin` with the admin password from `config.local.properties`.

Jenkins shows the current branch and `main`. To run only some tests, open a branch, click **Build with Parameters** and enter a tag such as `@m6`.

| Build | Meaning |
|---|---|
| Green | All tests passed |
| Yellow | The tests ran and some failed. Open **Allure Report** in the build |
| Red | The tests could not run, for example because the app is not running |

## If something goes wrong

| Problem | Fix |
|---|---|
| `Missing setting: admin.password` | Setup step 5 is not done |
| `ECONNREFUSED` | The app is not running |
| `Admin login failed` | The password in `config.local.properties` is wrong |
| Port 8080 is in use | Change `port` in `app/application.yml` and add `"-Dbase.url=http://localhost:<port>"` to the test command |

## Project structure

```
app/                      the app under test (not in Git)
docs/                     guide for members, architecture diagram
jenkins/                  Jenkins settings and start script
src/test/resources/       settings
src/test/java/com/group42/
  common/                 shared code
  category/  plant/  sales/  client/  users/  catalog/
                          one folder per module, each with:
    features/             scenarios
    steps/                step definitions and assertions
    pages/                page objects
    api/                  API classes
```

Adding tests: see [docs/GUIDE.md](docs/GUIDE.md).

## Members

| Member | Name | Index | Area | Folder |
|---|---|---|---|---|
| M1 | Samarawickrama P.P.N. | 224169D | Category Management | `category` |
| M2 | Hettiarachchi H.A.S.S. | 224073D | Plant Management | `plant` |
| M3 | Randula J.W.M.J. | 225090J | Sales Management | `sales` |
| M4 | Siththara M.S.S. | 224187F | Registration, Plant Details, My Purchases | `client` |
| M5 | Senanayaka S.M.C.S. | 224176V | User Management, Dashboard | `users` |
| M6 | Wimalasuriya A.G.A.B. | 224220D | Plant Catalog, Buy Plant | `catalog` |
