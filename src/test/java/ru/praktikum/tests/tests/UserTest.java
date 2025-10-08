package ru.praktikum.tests.tests;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Test;
import ru.praktikum.tests.api.UserApi;
import ru.praktikum.tests.models.User;
import ru.praktikum.tests.utils.DataGenerator;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class UserTest {
    private String accessToken;

    @Test
    @DisplayName("Создание уникального пользователя")
    @Description("Проверка успешного создания пользователя с уникальными данными")
    public void testCreateUniqueUser(){
        User user = DataGenerator.getRandomUser();

        Response response = UserApi.createUser(user);
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue());
        accessToken = response.jsonPath().getString("accessToken");
    }

    @Test
    @DisplayName("Создание пользователя, который уже зарегистрирован")
    @Description("Проверка ошибки при попытке создания пользователя с уже существующими данными")
    public void testingCreateExistingUser() {
        User existingUser = DataGenerator.getExistingUser();

        Response createResponse = UserApi.createUser(existingUser);
        String token = createResponse.jsonPath().getString("accessToken");

        Response duplicateResponse = UserApi.createUser(existingUser);
        duplicateResponse.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("User already exists"));
        if (token !=null) {
            UserApi.deleteUser(token);
        }
    }
    @Test
    @DisplayName("Создание пользователя без обязательного поля")
    @Description("Проверка ошибки при попытке создания пользователя без заполнения обязательного поля email")
    public void testCreateUserWithoutRequiredField() {
        User user = new User();
        user.setPassword("password123");
        user.setName("Test User");

        Response response = UserApi.createUser(user);
        response.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @After
    public void tearDown(){
        if(accessToken !=null){
            UserApi.deleteUser(accessToken);
        }
    }


}
