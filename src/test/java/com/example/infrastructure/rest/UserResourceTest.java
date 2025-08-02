package com.example.infrastructure.rest;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;

@QuarkusTest
class UserResourceTest {

    @Test
    void testUsersEndpoint() {
        given()
          .when().get("/users")
          .then()
             .statusCode(200)
             .body("size()", is(0));
    }
}