package api;

import base.BaseTest;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import utils.UserGenerator;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

class CreateOrderTest extends BaseTest {

    private String accessToken;
    private String validIngredientId;

    @BeforeEach
    void setUp() {
        String email = UserGenerator.uniqueEmail();
        String password = UserGenerator.DEFAULT_PASSWORD;
        String name = UserGenerator.uniqueName();

        Response reg = registerUser(email, password, name);
        accessToken = reg.jsonPath().getString("accessToken");

        Response ingredients = getIngredients();
        validIngredientId = ingredients.jsonPath().getString("data[0]._id");
    }

    @AfterEach
    void tearDown() {
        deleteUser(accessToken);
    }

    @Step("Создание заказа с ингредиентами: {0}, с токеном: {1}")
    private Response createOrder(List<String> ingredientIds, String token) {
        Map<String, Object> body = Map.of("ingredients", ingredientIds);

        if (token == null) {
            return given()
                    .contentType("application/json")
                    .body(body)
                    .post("/api/orders");
        }
        return given()
                .header("Authorization", token)
                .contentType("application/json")
                .body(body)
                .post("/api/orders");
    }

    @Test
    @DisplayName("Создание заказа с авторизацией и ингредиентами")
    void shouldCreateOrderWithAuthAndIngredients() {
        Response response = createOrder(List.of(validIngredientId), accessToken);

        assertEquals(200, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("success"));
        assertNotNull(response.jsonPath().getString("name"));
        assertTrue(response.jsonPath().getInt("order.number") > 0);
    }

    @Test
    @DisplayName("Создание заказа без авторизации (фактическое поведение API — 200, баг)")
    void shouldCreateOrderWithoutAuth() {
        Response response = createOrder(List.of(validIngredientId), null);

        // По документации ожидается 401, но API возвращает 200 (известный баг)
        assertEquals(200, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("success"));
        assertNotNull(response.jsonPath().getString("name"));
        assertTrue(response.jsonPath().getInt("order.number") > 0);
    }

    @Test
    @DisplayName("Создание заказа без ингредиентов возвращает 400")
    void shouldReturn400WhenNoIngredients() {
        Response response = createOrder(Collections.emptyList(), accessToken);

        assertEquals(400, response.statusCode());
        assertFalse(response.jsonPath().getBoolean("success"));
        assertEquals("Ingredient ids must be provided", response.jsonPath().getString("message"));
    }

    @Test
    @DisplayName("Создание заказа с неверным хешем ингредиента возвращает 500")
    void shouldReturn500WhenInvalidIngredientHash() {
        Response response = createOrder(List.of("invalid_hash_123"), accessToken);

        assertEquals(500, response.statusCode());
    }
}
