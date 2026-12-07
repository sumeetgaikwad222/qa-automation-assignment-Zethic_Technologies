package com.qa.apis;

import com.qa.specification.ReqSpec;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class BookingApi {
    private final RequestSpecification requestSpec = ReqSpec.bookingRequest();

    public Response create(Map<String, Object> booking) {
        return given().spec(requestSpec)
                .contentType(ContentType.JSON)
                .body(booking)
                .post("/booking");
    }

    public Response get(int bookingId) {
        return given().spec(requestSpec).get("/booking/{id}", bookingId);
    }

    public Response update(int bookingId, String token, Map<String, Object> booking) {
        RequestSpecification request = given().spec(requestSpec)
                .contentType(ContentType.JSON)
                .body(booking);

        if (token != null) {
            request.cookie("token", token);
        }
        return request.put("/booking/{id}", bookingId);
    }

    public Response delete(int bookingId, String token) {
        return given().spec(requestSpec)
                .cookie("token", token)
                .delete("/booking/{id}", bookingId);
    }
}
