package ru.praktikum.tests.tests;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import ru.praktikum.tests.api.UserApi;
import ru.praktikum.tests.models.User;
import ru.praktikum.tests.utils.DataGenerator;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class UserTest {
    private String accessToken;
    private User user;

    @Before
    public void setUp(){
        user = DataGenerator.getRandomUser();
    }

    @Test
    @DisplayName("Создание уникального пользователя")
    @Description("Проверка успешного создания пользователя с уникальными данными")
    public void testCreateUniqueUser(){

        Response response = UserApi.createUser(user);
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue())
                .body("user.email", equalTo(user.getEmail()))
                .body("user.name", equalTo(user.getName()));
        accessToken = response.jsonPath().getString("accessToken");
    }

    @Test
    @DisplayName("Создание пользователя, который уже зарегистрирован")
    @Description("Проверка ошибки при попытке создания пользователя с уже существующими данными")
    public void testingCreateExistingUser() {
        User existingUser = new User("existinguser@example.com", "password123", "ExistingUser");

        Response createResponse = UserApi.createUser(existingUser);
        String token = createResponse.jsonPath().getString("accessToken");

        Response duplicateResponse = UserApi.createUser(existingUser);
        duplicateResponse.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("User already exists"));

    }

    @Test
    @DisplayName("Создание пользователя без email")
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

    @Test
    @DisplayName("Создание пользователя без пароля")
    @Description("Проверка ошибки при попытке создания пользователя без заполнения поля password")
    public void testCreateUserWithoutPassword() {
        User user = new User();
        user.setEmail("test@example.com");
        user.setName("Test User");

        Response response = UserApi.createUser(user);
        response.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Создание пользователя без имени")
    @Description("Проверка ошибки при попытке создания пользователя без заполнения поля name")
    public void testCreateUserWithoutName() {
        User user = new User();
        user.setEmail("test@example.com");
        user.setPassword("password123");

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
