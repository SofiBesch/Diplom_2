package ru.praktikum.tests.tests;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import ru.praktikum.tests.api.UserApi;
import ru.praktikum.tests.models.User;
import ru.praktikum.tests.models.UserCredentials;
import ru.praktikum.tests.utils.DataGenerator;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class LoginTest {
    private String accessToken;
    private User user;
    private String userEmail;
    private String userPassword;

    @Before
    public void setUp(){
        user = DataGenerator.getRandomUser();
        Response createResponse = UserApi.createUser(user);
        accessToken = createResponse.jsonPath().getString("accessToken");
        userEmail = user.getEmail();
        userPassword = user.getPassword();
    }

    @Test
    @DisplayName("Вход под существующим пользователем")
    @Description("Проверка успешного входа с корректными учетными данными")
    public void testLoginWithExistingUser(){

        UserCredentials credentials = new UserCredentials(user.getEmail(), user.getPassword());

        Response loginResponse = UserApi.loginUser(credentials);
        loginResponse.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue())
                .body("user.email", equalTo(user.getEmail()))
                .body("user.name", equalTo(user.getName()));

    }

    @Test
    @DisplayName("Вход с неверным логином")
    @Description("Проверка ошибки при входе с некорректным email")
    public void testLoginWithInvalidEmail() {

        UserCredentials invalidCredentials = new UserCredentials("nonexistent@example.com", userPassword);
        Response response = UserApi.loginUser(invalidCredentials);
        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }

    @Test
    @DisplayName("Вход с неверным паролем")
    @Description("Проверка ошибки при входе с некорректным паролем")
    public void testLoginWithInvalidPassword() {

        UserCredentials invalidCredentials = new UserCredentials(userEmail, "wrongpassword");
        Response response = UserApi.loginUser(invalidCredentials);
        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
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
