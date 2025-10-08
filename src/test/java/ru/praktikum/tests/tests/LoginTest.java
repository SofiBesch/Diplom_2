package ru.praktikum.tests.tests;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Test;
import ru.praktikum.tests.api.UserApi;
import ru.praktikum.tests.models.User;
import ru.praktikum.tests.models.UserCredentials;
import ru.praktikum.tests.utils.DataGenerator;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class LoginTest {
    private String accessToken;

    @Test
    @DisplayName("Вход под существующим пользователем")
    @Description("Проверка успешного входа с корректными учетными данными")
    public void testLoginWithExistingUser(){
        User user = DataGenerator.getRandomUser();
        Response createResponse = UserApi.createUser(user);
        accessToken = createResponse.jsonPath().getString("accessToken");

        UserCredentials credentials = new UserCredentials(user.getEmail(), user.getPassword());

        Response loginResponse = UserApi.loginUser(credentials);
        loginResponse.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue());

    }


    @Test
    @DisplayName("Вход с неверным логином и паролем")
    @Description("Проверка ошибки при входе с некорректными учетными данными")
    public void testLoginWithInvalidCredentials(){
        UserCredentials invalidCredentials = new UserCredentials("nonexistent@example.com", "wrongpassword");
        Response response = UserApi.loginUser(invalidCredentials);
        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }

    @After
    public void tearDown(){
        if(accessToken !=null){
            UserApi.deleteUser(accessToken);
        }
    }

}
