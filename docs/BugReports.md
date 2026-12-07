# Exploratory bug reports

Environment for UI reports: live SauceDemo, Chromium 156.0.8078.79 on Linux, headless ChromeDriver, tested on 7 December 2026. Each account started with a fresh session. Trials 1 and 2 used a 1440 × 1000 window and trial 3 a 500 × 900 window. Use the supplied demo password. The [recorded DOM observations](evidence/exploration-observations.json) include all trials. Priorities are QA proposals.

## SD-01 — Catalog shows the same image for all products

| Field | Finding |
|---|---|
| Module and account | Catalog, problem_user |
| Preconditions | Fresh browser at the login page |
| Steps | Sign in and inspect the images on all six catalog cards. Repeat with standard_user. |
| Expected | Each product displays its own recognizable image. |
| Actual | All six problem-user cards use the same placeholder asset. Standard-user cards show distinct item images. |
| Severity and priority | Moderate, P2 |
| Reproducibility | 3/3 |
| Evidence | [Problem catalog](evidence/problem-catalog.png), [baseline catalog](evidence/standard-catalog.png) |

## SD-02 — Price Low to High leaves items unsorted

| Field | Finding |
|---|---|
| Module and account | Catalog sorting, problem_user |
| Preconditions | Fresh authenticated Products page |
| Steps | Open the sorter and select Price (low to high). Read prices from top to bottom. Repeat on standard_user. |
| Expected | Numeric prices increase from $7.99 to $49.99. |
| Actual | Order stays $29.99, $9.99, $15.99, $49.99, $7.99, $15.99. The standard user gets ascending order. |
| Severity and priority | Moderate, P2 |
| Reproducibility | 3/3 |
| Evidence | [Catalog after selecting Low to High](evidence/problem-price-sort.png), before/after arrays in the DOM observations |

## SD-03 — Backpack link opens the fleece jacket detail

| Field | Finding |
|---|---|
| Module and account | Inventory product details, problem_user |
| Preconditions | Fresh authenticated Products page |
| Steps | Click the Sauce Labs Backpack title. Compare the detail heading to the clicked card. |
| Expected | The detail heading and image belong to Sauce Labs Backpack. |
| Actual | The detail page displays Sauce Labs Fleece Jacket. The baseline opens the backpack. |
| Severity and priority | Major, P2 |
| Reproducibility | 3/3 |
| Evidence | [Problem detail](evidence/problem-backpack-detail.png), [baseline detail](evidence/standard-backpack-detail.png) |

## SD-04 — Add to cart ignores clicks for three products

| Field | Finding |
|---|---|
| Module and account | Cart, problem_user |
| Preconditions | Fresh authenticated Products page and empty cart |
| Steps | Click Add to cart on each product. Check the badge after each click. Open the cart and inspect its contents. |
| Expected | Each successful click adds a row, increments the badge and changes the button to Remove. |
| Actual | Bolt T-Shirt, Fleece Jacket and red Test.allTheThings() T-Shirt remain unadded. The badge ends at 3 and the cart contains Backpack, Bike Light and Onesie only. Removing the first of those three in the cart worked. |
| Severity and priority | Major, P1 |
| Reproducibility | 3/3 |
| Evidence | [Buttons and badge after all clicks](evidence/problem-add-to-cart.png), per-click badge and cart contents in the DOM observations |

## SD-05 — Checkout last-name input alters first name and blocks progress

| Field | Finding |
|---|---|
| Module and account | Checkout information, problem_user |
| Preconditions | Sign in with a fresh session and add the Backpack |
| Steps | Open the cart and click Checkout. Type Jordan, Tester and 10001 into first name, last name and postal code respectively. Click Continue. |
| Expected | The form retains all three values and opens order overview. |
| Actual | After typing, first name is “r”, last name is blank and postal code is 10001. Continue displays “Error: Last Name is required”. Standard and performance accounts completed checkout. |
| Severity and priority | Critical, P1 |
| Reproducibility | 3/3 |
| Evidence | [Failed checkout](evidence/problem-checkout-last-name.png), input DOM values in the observations |

## Performance observation — Login latency increases for performance_glitch_user

Measured elapsed WebDriver login-click command time using a monotonic clock, then confirmed the Products control was present. This includes the click command and any navigation wait it incurred. It is a small comparative sample with no agreed SLA.

| Trial | standard_user | performance_glitch_user |
|---|---:|---:|
| Desktop 1 | 70 ms | 5,061 ms |
| Desktop 2 | 167 ms | 5,060 ms |
| Narrow 3 | 68 ms | 5,080 ms |

Both users reached Products and completed the exercised order. At the measured narrow viewport (500 × 757 pixels), the inventory document had no horizontal overflow for the three users. The first standard-user logout attempt hit a stale automation element after completion. Later trials returned to the login path. See [recorded timings and navigation](evidence/exploration-observations.json).

## API-01 — Invalid create request returns server error

| Field | Finding |
|---|---|
| Module and account | Restful Booker, POST /booking; public demo test context |
| Environment | Hosted Heroku demo, live REST Assured execution with JSON Accept and Content-Type |
| Preconditions | Test-local synthetic booking data and configured API endpoint |
| Steps | Omit last name, total price and booking dates from an otherwise populated payload. POST it to the booking endpoint. |
| Expected | Client-error response in the HTTP 4xx range. The reference marks the fields required and does not specify an exact error status. |
| Actual | HTTP 500 with body “Internal Server Error”. No booking ID was returned. |
| Severity and priority | Moderate, P2 proposed |
| Reproducibility | Repeated live runs, including combined suite execution |
| Evidence | [Before-run expectations](ApiExpectations.md), [execution log](execution/full-suite.txt) |

This is reproducible validation behavior against a stated test expectation. The public documentation leaves the exact negative response unspecified.

## SD-06 — Five-item checkout shows excess digits in the subtotal

| Field | Finding |
|---|---|
| Module and account | Checkout overview, standard_user and performance_glitch_user |
| Preconditions | Fresh login and all six items available |
| Steps | Add all six items, remove Sauce Labs Backpack from the cart, enter valid checkout details and continue to overview. |
| Expected | The five remaining prices sum to a two-decimal USD subtotal of $99.95. |
| Actual | Subtotal renders as $99.94999999999999. The total renders as $107.95. |
| Severity and priority | Minor, P3 |
| Reproducibility | 3/3 per account during exploratory runs, then reproduced in a dedicated screenshot session as standard_user |
| Evidence | [Overview subtotal](evidence/checkout-subtotal-format.png), subtotal labels in the trial observations |
