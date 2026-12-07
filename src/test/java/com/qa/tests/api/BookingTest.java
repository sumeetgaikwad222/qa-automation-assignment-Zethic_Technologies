package com.qa.tests.api;

import com.qa.apis.Authentication;
import com.qa.apis.BookingApi;
import com.qa.specification.ResSpec;
import io.restassured.response.Response;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class BookingTest {
    private static final Logger LOG = LogManager.getLogger(BookingTest.class);
    private static final Set<String> EXPECTED_ERROR_TEXT =
            Set.of("Forbidden", "Not Found", "Bad Request", "Internal Server Error");

    @Test
    public void bookingLifecycle() {
        BookingApi api = new BookingApi();
        String token = loginToken();
        Map<String, Object> original = bookingData();
        Response create = api.create(original);
        int bookingId = createdId(create);
        boolean deleted = false;

        try {
            assertCreated(create, bookingId, original);
            assertBooking(api.get(bookingId), original, "Created booking");

            Map<String, Object> changed = new HashMap<>(original);
            changed.put("totalprice", 175);
            changed.put("depositpaid", false);

            assertBooking(api.update(bookingId, token, changed), changed, "Update response");
            assertBooking(api.get(bookingId), changed, "Booking after update");

            Response remove = api.delete(bookingId, token);
            assertEquals(remove.statusCode(), 201, "Delete status");
            deleted = true;
            assertEquals(remove.asString(), "Created", "Delete response");
            assertEquals(api.get(bookingId).statusCode(), 404, "Booking should be gone");
        } finally {
            if (!deleted) {
                cleanup(api, bookingId, token);
            }
        }
    }

    @Test
    public void rejectsUpdateWithoutToken() {
        BookingApi api = new BookingApi();
        String token = loginToken();
        Map<String, Object> original = bookingData();
        Response create = api.create(original);
        int bookingId = createdId(create);

        try {
            assertCreated(create, bookingId, original);
            Map<String, Object> changed = new HashMap<>(original);
            changed.put("totalprice", 999);

            Response update = api.update(bookingId, null, changed);
            logResponse("B6.1", update);
            assertEquals(update.statusCode(), 403, "Unauthenticated update");
            assertBooking(api.get(bookingId), original, "Booking after unauthenticated update");
        } finally {
            cleanup(api, bookingId, token);
        }
    }

    @Test
    public void returnsNotFoundForDeletedBooking() {
        BookingApi api = new BookingApi();
        String token = loginToken();
        Map<String, Object> booking = bookingData();
        Response create = api.create(booking);
        int bookingId = createdId(create);
        boolean deleted = false;

        try {
            assertCreated(create, bookingId, booking);
            assertEquals(api.delete(bookingId, token).statusCode(), 201, "Delete test booking");
            deleted = true;
            Response missing = api.get(bookingId);
            logResponse("B6.2", missing);
            assertEquals(missing.statusCode(), 404, "Retrieve deleted booking");
        } finally {
            if (!deleted) {
                cleanup(api, bookingId, token);
            }
        }
    }

    @Test
    public void rejectsCreateWithMissingFields() {
        BookingApi api = new BookingApi();
        String token = loginToken();
        Map<String, Object> incomplete = new HashMap<>(bookingData());
        incomplete.remove("lastname");
        incomplete.remove("totalprice");
        incomplete.remove("bookingdates");

        Response create = api.create(incomplete);
        int bookingId = createdId(create);
        try {
            logResponse("B6.3", create);
            int status = create.statusCode();
            assertTrue(status >= 400 && status < 500, "Expected HTTP 4xx, received " + status);
            assertEquals(bookingId, 0, "Invalid data should not create a booking");
        
        } finally {
            cleanup(api, bookingId, token);
        }
    }

    private String loginToken() {
        Response response = new Authentication().login();
        response.then().spec(ResSpec.OK_JSON);

        Object token = response.jsonPath().get("token");
        assertTrue(token instanceof String && !((String) token).isBlank(),
                "Auth response should have a nonempty string token");
        return (String) token;
    }

    private Map<String, Object> bookingData() {
        LocalDate checkIn = LocalDate.now().plusDays(10);
        return Map.of(
                "firstname", "Qa" + UUID.randomUUID().toString().substring(0, 8),
                "lastname", "Demo",
                "totalprice", 125,
                "depositpaid", true,
                "bookingdates", Map.of("checkin", checkIn.toString(), "checkout", checkIn.plusDays(2).toString()),
                "additionalneeds", "Breakfast");
    }

    private int createdId(Response response) {
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            return 0;
        }
        Object id = response.jsonPath().get("bookingid");
        return id instanceof Integer ? (Integer) id : 0;
    }

    private void assertCreated(Response response, int id, Map<String, Object> expected) {
        response.then().spec(ResSpec.OK_JSON);
        assertTrue(id > 0, "Expected a positive integer booking ID");
        assertEquals(response.jsonPath().getMap("booking"), expected, "Created booking fields and types");
    }

    private void assertBooking(Response response, Map<String, Object> expected, String message) {
        response.then().spec(ResSpec.OK_JSON);
        // Map equality checks the actual values and types, including inside bookingdates.
        assertEquals(response.jsonPath().getMap("$"), expected, message);
    }

    private void cleanup(BookingApi api, int id, String token) {
        if (id <= 0) {
            return;
        }
        try {
            int status = api.delete(id, token).statusCode();
            if (status != 201 && status != 404) {
                LOG.warn("Could not clean up the test booking. HTTP {}", status);
            }
        } catch (RuntimeException error) {
            LOG.warn("Could not clean up the test booking. {}", error.getClass().getSimpleName());
        }
    }

    private void logResponse(String scenario, Response response) {
        String body = response.asString().strip();
        LOG.info("{} HTTP {}. Body: {}", scenario, response.statusCode(),
                EXPECTED_ERROR_TEXT.contains(body) ? body : "(omitted)");
    }
}
