# API expectations recorded before test execution

Reviewed the official [rendered reference](https://restful-booker.herokuapp.com/apidoc/index.html) and its [underlying endpoint data](https://restful-booker.herokuapp.com/apidoc/api_data.json). Auth, create, retrieve and update show HTTP 200. Update and delete document the token cookie. Delete's response field group says “Success 200” while its example and field description say 201. This implementation uses the explicit HTTP 201 example and checks the resulting absence. The reference marks first and last name, total price, deposit flag, and both dates as required. The test payloads supply additional needs.

| Scenario | Expected before execution | Basis |
|---|---|---|
| B6.1 | HTTP 403 and unchanged booking | Update requires the token cookie or Basic auth. The exact 403 is a test assumption since the reference does not list error responses. |
| B6.2 | HTTP 404 after deleting a test-owned booking | GET addresses one resource by ID. HTTP 404 is the conventional missing-resource status and an explicit test assumption. |
| B6.3 | A client-error HTTP 4xx response, with no booking created | The docs mark omitted fields as required, but give no error status or schema. 4xx is a test assumption for invalid client input. 5xx is an observed anomaly if it occurs, with no exact negative-response contract available. |

The tests log status and a constrained response body description for the negative request. Error bodies have no published schema. If an invalid request returns a booking ID, the same cleanup path handles it.
