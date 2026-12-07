package com.qa.specification;

import com.qa.utilities.ConfigReader;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.specification.ProxySpecification;
import io.restassured.specification.RequestSpecification;
import java.net.URI;

public final class ReqSpec {
    private ReqSpec() {}

    public static RequestSpecification bookingRequest() {
        int timeout = ConfigReader.getIntProperty("api.timeoutMs");
        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setBaseUri(ConfigReader.getProperty("api.url"))
                .setAccept("application/json")
                .addHeader("Cache-Control", "no-cache")
                .setConfig(RestAssuredConfig.config().httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", timeout)
                        .setParam("http.socket.timeout", timeout)));

        String proxy = ConfigReader.getProperty("api.proxyUrl");
        if (!proxy.isBlank()) {
            URI address = URI.create(proxy);
            builder.setProxy(new ProxySpecification(address.getHost(), address.getPort(), address.getScheme()));
        }
        return builder.build();
    }
}
