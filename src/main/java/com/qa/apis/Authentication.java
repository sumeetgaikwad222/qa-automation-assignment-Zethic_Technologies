package com.qa.apis;

import com.qa.specification.ReqSpec;
import com.qa.utilities.ConfigReader;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class Authentication {
    public Response login() {
        Map<String, String> credentials = Map.of(
                "username", ConfigReader.getProperty("api.username"),
                "password", ConfigReader.getProperty("api.password"));

        return given()
                .spec(ReqSpec.bookingRequest())
                .contentType(ContentType.JSON)
                .body(credentials)
                .post("/auth");
    }
}
