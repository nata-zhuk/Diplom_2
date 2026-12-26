package api;

import base.BaseTest;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import utils.UserGenerator;

import static org.junit.jupiter.api.Assertions.*;

class LoginUserTest extends BaseTest {

    private String email;
    private String password;
    private String accessToken;

    @BeforeEach
    void setUp() {
        email = UserGenerator.uniqueEmail();
        password = UserGenerator.DEFAULT_PASSWORD;
        String name = UserGenerator.uniqueName();

        Response reg = registerUser(email, password, name);
        accessToken = reg.jsonPath().getString("accessToken");
    }

    @AfterEach
    void tearDown() {
        deleteUser(accessToken);
    }

    @Test
    @DisplayName("Логин под существующим пользователем")
    void shouldLoginExistingUser() {
        Response response = loginUser(email, password);

        assertEquals(200, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("success"));
        assertEquals(email, response.jsonPath().getString("user.email"));
        assertNotNull(response.jsonPath().getString("accessToken"));
        assertNotNull(response.jsonPath().getString("refreshToken"));
    }

    @Test
    @DisplayName("Логин с неверным логином и паролем")
    void shouldReturn401WithInvalidCredentials() {
        Response response = loginUser("wrong_" + email, "wrong_" + password);

        assertEquals(401, response.statusCode());
        assertFalse(response.jsonPath().getBoolean("success"));
        assertEquals("email or password are incorrect", response.jsonPath().getString("message"));
    }
}