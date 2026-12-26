package base;

import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.filter.log.LogDetail;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class BaseTest {

    protected static final String BASE_URL = "https://stellarburgers.education-services.ru";

    static {
        RestAssured.baseURI = BASE_URL;
        RestAssured.filters(new AllureRestAssured());
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails(LogDetail.ALL);
    }

    @Step("Создание пользователя с email: {0}")
    protected Response registerUser(String email, String password, String name) {
        return given()
                .contentType("application/json")
                .body(Map.of(
                        "email", email,
                        "password", password,
                        "name", name
                ))
                .post("/api/auth/register");
    }

    @Step("Авторизация пользователя с email: {0}")
    protected Response loginUser(String email, String password) {
        return given()
                .contentType("application/json")
                .body(Map.of(
                        "email", email,
                        "password", password
                ))
                .post("/api/auth/login");
    }

    @Step("Удаление пользователя")
    protected void deleteUser(String accessToken) {
        if (accessToken != null) {
            given()
                    .header("Authorization", accessToken)
                    .delete("/api/auth/user");
        }
    }

    @Step("Получение списка ингредиентов")
    protected Response getIngredients() {
        return given()
                .get("/api/ingredients");
    }
}
