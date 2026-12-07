# Assignment rules and coverage

The four-page **QA Assignment (1).pdf** allows any easy-to-follow folder structure and explicitly accepts Java, Selenium and TestNG for UI and REST Assured for API. The project follows ICTERP’s browser switch, typed config reader and PageFactory constructors, plus the QA Automation Lab endpoint, specification and test layout. Both are combined in one Maven project for one install and one test command.

## How the assignment affects the examples

| Rule | How this project follows it |
|---|---|
| Keep URLs and passwords in one config file. | Both suites read their URLs and credentials from `config.properties`. |
| Each test must work independently and in any order. | UI tests start fresh sessions and create their own cart. API tests keep the token and booking ID in the test. Each test creates the data it needs. |
| Use page objects or reusable classes, condition-based waits, a failure screenshot and a report. | UI uses `BasePage`, PageFactory and explicit waits. The listener captures UI failures and writes the Extent report. |
| Booking calls send `Accept: application/json`. Use the actual token from auth. | The request specification sends the literal header. Restful Booker uses the documented token cookie for update and delete, while the API reference project uses Bearer for its own service. |
| Assert actual page data and API read-back behavior. | The sorting tests compare values read from the page. The booking test reads after update and after delete. Negative expectations are recorded before execution. |

## Coverage map

| Task | Code or other evidence |
|---|---|
| A1 | `LoginTest.loginPageLoads` |
| A2 | Four named tests in `LoginTest` |
| A3 | Three named tests in `ProductsTest` |
| A4 | `CartTest.addsTwoProductsAndRemovesOne` |
| A5 | `CheckoutTest` and `CheckoutDataProvider` |
| A6 | `BaseClass`, page objects, `TestListener`. See [execution evidence](execution/). |
| B1–B5 | `BookingTest.bookingLifecycle` and the `apis` and `specification` packages |
| B6 | Three negative tests in `BookingTest`. See [API expectations](ApiExpectations.md). |
| C | [Bug reports](BugReports.md) and recorded browser evidence |
| D1–D3 | ZIP, README and bug reports |
| D4 | AI note in README, with the candidate's personal correction pending |
| D5 | Optional GitHub Actions workflow. Hosted execution remains pending. |

The shop and API suites can run separately or together. A checkout test performs its own login and cart setup. The booking lifecycle uses auth and create results inside one test. The negative cases prepare their own data. The result for each suite is in the [execution summary](ExecutionSummary.md).
