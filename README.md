# QA Automation Assignment

This Java project tests the [SauceDemo shop](https://www.saucedemo.com/) with Selenium and the [Restful Booker API](https://restful-booker.herokuapp.com/apidoc/index.html) with REST Assured. Maven runs both suites through TestNG.

## How to run

1. Install a full JDK 17 or 21, Maven 3.9 and Google Chrome. Verify Java and Maven with `java -version` and `mvn -version`.
2. Unzip the project and open the folder that contains `pom.xml`.
3. Run a command from that folder.

| Run | Command |
|---|---|
| Everything | `mvn clean test` |
| UI only | `mvn -Dsuite=testng-ui.xml test` |
| API only | `mvn -Dsuite=testng-api.xml test` |
| Just the login smoke test | `mvn "-Dtest=LoginTest#loginPageLoads" test` |
| Just the booking lifecycle | `mvn "-Dtest=BookingTest#bookingLifecycle" test` |

Chrome runs headless by default. Change `browser` to `firefox` or `edge` in `src/test/resources/config.properties` to select an installed browser. Set `headless=false` to see the browser window. Maven also accepts overrides such as `-Dbrowser=firefox` or `-Dheadless=false`. Selenium Manager finds the browser and can download its driver. You can also put a matching driver on your PATH. The first run needs network access. For private credentials, use environment variables such as `UI_PASSWORD` and `API_PASSWORD`.

## Where to start reading

| Code | What it does |
|---|---|
| `tests/ui/LoginTest.java` | Starts at the login page and checks success or the exact error message |
| `base/BaseClass.java` | Reads the browser setting, opens a fresh browser for each UI test, and closes it afterward |
| `pages/BasePage.java` and `pages/LoginPage.java` | Wait for elements and perform actions such as entering credentials and clicking Login |
| `tests/api/BookingTest.java` | Tests the booking lifecycle and three independent error cases |
| `apis/Authentication.java` and `apis/BookingApi.java` | Send the REST Assured requests. `ReqSpec` and `ResSpec` hold common settings. |

UI tests call page methods and make assertions. API tests call endpoint methods, then assert the responses. Each API test stores its token and booking ID in local variables. Follow-up reads confirm the update and delete. Cleanup uses only IDs returned from a create request in that test.

## What is covered

- **UI.** Login, product names and prices, actual sorting order, cart contents and badge, checkout total and required fields. These checks cover the main shop journey and common validation errors.
- **API.** Auth, create, retrieve, update, delete and three negative cases. The tests compare returned field values and types and verify persisted changes.
- **Exploratory.** The two special users and comparative login timings were checked separately, where visual observations and timing matter. There is no performance SLA.

The demos are shared and can be unavailable or reset during a run. A fresh browser session isolates each UI test. If more time were available, I would add a test for the observed five-item subtotal defect and use an isolated booking environment for repeat runs.

## Results and evidence

Open `target/extent/index.html` for the report and `target/extent/screenshots/` for UI failure images. Surefire details are under `target/surefire-reports/`. The live API returns HTTP 500 when required create fields are missing. The test preserves the expected 4xx and reports a failure. See [results](docs/ExecutionSummary.md), [assignment rules and coverage](docs/RequirementTraceability.md), [bug reports](docs/BugReports.md), and the [short walkthrough](docs/InterviewWalkthrough.md).

## AI use

- I used OpenAI Codex to help write the Selenium and REST Assured tests and prepare the documentation.
- I reviewed the generated `BaseClass` and asked Codex to replace its Chrome setup with the ICTERP-style browser switch and configuration reader.
- I ran the API tests in Eclipse and confirmed that the missing-fields request returned HTTP 500.
