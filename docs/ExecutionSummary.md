# Revised project execution

Ran on 7 December 2026 with Maven 3.9.11, JDK 21 and headless Chromium 156. Maven targets Java 17. The browser switch also provides Firefox and Edge. The live run used Chromium.

| Run | Passed | Failed | Skipped | Evidence |
|---|---:|---:|---:|---|
| Login smoke alone | 1 | 0 | 0 | [Maven log](execution/login-smoke.txt) |
| Combined suite | 16 | 1 | 0 | [Maven log](execution/full-suite.txt), [Extent report](execution/extent/index.html), [Surefire XML](execution/TEST-TestSuite.xml) |
| API first, UI classes reordered | 16 | 1 | 0 | [Maven log](execution/alternate-order.txt) |

All 13 UI tests passed in the combined run. The only API failure was the missing-fields case. It received HTTP 500 `Internal Server Error` against the recorded 4xx expectation. The unauthenticated update returned 403, and the deleted ID returned 404.

A separate browser-trust diagnostic produced a [UI failure screenshot](execution/browser-trust-diagnostic.png). The cloud browser settings were supplied through Selenium Manager for the passing runs. The bug reports retain their original live exploratory evidence. The GitHub Actions workflow passed local linting and still needs a hosted run.
