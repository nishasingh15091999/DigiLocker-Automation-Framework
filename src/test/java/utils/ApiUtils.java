package utils;

import io.restassured.RestAssured;
import io.restassured.response.Response;

public class ApiUtils {

    private static final String BASE_URL = "http://localhost:8080";

    public static Response post(String endpoint, Object body) {
        if (body == null) {
            return RestAssured.given()
                    .contentType("application/json")
                    .post(BASE_URL + endpoint);
        }

        return RestAssured.given()
                .contentType("application/json")
                .body(body)
                .post(BASE_URL + endpoint);
    }

    public static Response get(String endpoint) {
        return RestAssured.given()
                .get(BASE_URL + endpoint);
    }
}
