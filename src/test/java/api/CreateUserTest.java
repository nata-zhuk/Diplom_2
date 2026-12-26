package api;

import base.BaseTest;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import utils.UserGenerator;

import java.util.Map;
import java.util.stream.Stream;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

class CreateUserTest extends BaseTest {

    private String email;
    private String password;
    private String name;
    private String accessToken;

    @BeforeEach
    void setUp() {
        email = UserGenerator.uniqueEmail();
        password = UserGenerator.DEFAULT_PASSWORD;
        name = UserGenerator.uniqueName();
    }

    @AfterEach
    void tearDown() {
        deleteUser(accessToken);
    }

    @Step("Создание пользователя с неполными данными: {0}")
    private Response registerWithCustomBody(Map<String, String> body) {
        return given()
                .contentType("application/json")
                .body(body)
                .post("/api/auth/register");
    }

    @Test
    @DisplayName("Создание уникального пользователя")
    void shouldCreateUniqueUser() {
        Response response = registerUser(email, password, name);
        accessToken = response.jsonPath().getString("accessToken");

        assertEquals(200, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("success"));
        assertEquals(email, response.jsonPath().getString("user.email"));
        assertEquals(name, response.jsonPath().getString("user.name"));
        assertNotNull(accessToken);
    }

    @Test
    @DisplayName("Создание уже зарегистрированного пользователя")
    void shouldReturn403WhenUserAlreadyExists() {
        Response first = registerUser(email, password, name);
        accessToken = first.jsonPath().getString("accessToken");

        Response second = registerUser(email, password, name);

        assertEquals(403, second.statusCode());
        assertFalse(second.jsonPath().getBoolean("success"));
        assertEquals("User already exists", second.jsonPath().getString("message"));
    }

    static Stream<Arguments> missingFieldsData() {
        return Stream.of(
                Arguments.of("без email", Map.of(
                        "password", UserGenerator.DEFAULT_PASSWORD,
                        "name", UserGenerator.uniqueName()
                )),
                Arguments.of("без password", Map.of(
                        "email", UserGenerator.uniqueEmail(),
                        "name", UserGenerator.uniqueName()
                )),
                Arguments.of("без name", Map.of(
                        "email", UserGenerator.uniqueEmail(),
                        "password", UserGenerator.DEFAULT_PASSWORD
                ))
        );
    }

    @ParameterizedTest(name = "Создание пользователя {0}")
    @MethodSource("missingFieldsData")
    @DisplayName("Создание пользователя без одного из обязательных полей")
    void shouldReturn403WhenRequiredFieldMissing(String caseName, Map<String, String> body) {
        Response response = registerWithCustomBody(body);

        assertEquals(403, response.statusCode());
        assertFalse(response.jsonPath().getBoolean("success"));
        assertEquals("Email, password and name are required fields", response.jsonPath().getString("message"));
    }
}
