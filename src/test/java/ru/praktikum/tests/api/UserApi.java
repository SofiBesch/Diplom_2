package ru.praktikum.tests.api;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import ru.praktikum.tests.models.User;
import ru.praktikum.tests.models.UserCredentials;

import static io.restassured.RestAssured.given;

public class UserApi {
    private static final String BASE_URL = "https://stellarburgers.education-services.ru/";
    private static final String CREATE_USER_ENDPOINT = "/api/auth/register";
    private static final String LOGIN_USER_ENDPOINT = "/api/auth/login";
    private static final String USER_ENDPOINT = "/api/auth/user";




    @Step("Создание пользователя")
    public static Response createUser(User user) {
        return given()
                .header("Content-type", "application/json")
                .baseUri(BASE_URL)
                .body(user)
                .when()
                .post(CREATE_USER_ENDPOINT);

    }

    @Step("Логин пользователя")
    public static Response loginUser(UserCredentials credentials){
        return given()
                .header("Content-type", "application/json")
                .baseUri(BASE_URL)
                .body(credentials)
                .when()
                .post(LOGIN_USER_ENDPOINT);
    }

    @Step("Удаление пользователя")
    public static Response deleteUser(String accessToken){
        return given()
                .header("Content-type", "application/json")
                .header("Authorithation", accessToken)
                .baseUri(BASE_URL)
                .when()
                .delete(USER_ENDPOINT);
    }
}
