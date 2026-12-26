package api;

import base.BaseTest;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import utils.UserGenerator;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

class UpdateUserTest extends BaseTest {

    private String email;
    private String password;
    private String name;
    private String accessToken;

    @BeforeEach
    void setUp() {
        email = UserGenerator.uniqueEmail();
        password = UserGenerator.DEFAULT_PASSWORD;
        name = UserGenerator.uniqueName();

        Response reg = registerUser(email, password, name);
        accessToken = reg.jsonPath().getString("accessToken");
    }

    @AfterEach
    void tearDown() {
        deleteUser(accessToken);
    }

    @Step("Обновление данных пользователя: {0}")
    private Response updateUser(Map<String, String> body, String token) {
        if (token == null) {
            return given()
                    .contentType("application/json")
                    .body(body)
                    .patch("/api/auth/user");
        }
        return given()
                .header("Authorization", token)
                .contentType("application/json")
                .body(body)
                .patch("/api/auth/user");
    }

    @Test
    @DisplayName("Изменение email с авторизацией")
    void shouldUpdateEmailWithAuth() {
        String newEmail = UserGenerator.uniqueEmail();
        Response response = updateUser(Map.of("email", newEmail), accessToken);

        assertEquals(200, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("success"));
        assertEquals(newEmail, response.jsonPath().getString("user.email"));
    }

    @Test
    @DisplayName("Изменение name с авторизацией")
    void shouldUpdateNameWithAuth() {
        String newName = UserGenerator.uniqueName();
        Response response = updateUser(Map.of("name", newName), accessToken);

        assertEquals(200, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("success"));
        assertEquals(newName, response.jsonPath().getString("user.name"));
    }

    @Test
    @DisplayName("Изменение password с авторизацией")
    void shouldUpdatePasswordWithAuth() {
        String newPassword = UserGenerator.uniquePassword();
        Response response = updateUser(Map.of("password", newPassword), accessToken);

        assertEquals(200, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("success"));

        Response loginWithNewPassword = loginUser(email, newPassword);
        assertEquals(200, loginWithNewPassword.statusCode());
        assertTrue(loginWithNewPassword.jsonPath().getBoolean("success"));
    }

    @Test
    @DisplayName("Изменение данных без авторизации возвращает 401")
    void shouldReturn401WhenUpdateWithoutAuth() {
        Response response = updateUser(Map.of("name", UserGenerator.uniqueName()), null);

        assertEquals(401, response.statusCode());
        assertFalse(response.jsonPath().getBoolean("success"));
        assertEquals("You should be authorised", response.jsonPath().getString("message"));
    }
}