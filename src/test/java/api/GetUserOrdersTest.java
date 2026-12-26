package api;

import base.BaseTest;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import utils.UserGenerator;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

class GetUserOrdersTest extends BaseTest {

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

        given()
                .header("Authorization", accessToken)
                .contentType("application/json")
                .body(Map.of("ingredients", List.of(validIngredientId)))
                .post("/api/orders");
    }

    @AfterEach
    void tearDown() {
        deleteUser(accessToken);
    }

    @Step("Получение заказов пользователя")
    private Response getUserOrders(String token) {
        if (token == null) {
            return given()
                    .get("/api/orders");
        }
        return given()
                .header("Authorization", token)
                .get("/api/orders");
    }

    @Test
    @DisplayName("Получение заказов авторизованным пользователем")
    void shouldGetOrdersForAuthorizedUser() {
        Response response = getUserOrders(accessToken);

        assertEquals(200, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("success"));
        assertNotNull(response.jsonPath().getList("orders"));
        assertFalse(response.jsonPath().getList("orders").isEmpty());
    }

    @Test
    @DisplayName("Получение заказов неавторизованным пользователем возвращает 401")
    void shouldReturn401WhenGetOrdersWithoutAuth() {
        Response response = getUserOrders(null);

        assertEquals(401, response.statusCode());
        assertFalse(response.jsonPath().getBoolean("success"));
        assertEquals("You should be authorised", response.jsonPath().getString("message"));
    }
}