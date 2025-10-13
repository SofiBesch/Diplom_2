package ru.praktikum.tests.tests;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import ru.praktikum.tests.api.OrderApi;
import ru.praktikum.tests.api.UserApi;
import ru.praktikum.tests.models.Order;
import ru.praktikum.tests.models.User;
import ru.praktikum.tests.utils.DataGenerator;

import java.util.Arrays;
import java.util.Collections;

import static org.hamcrest.Matchers.*;

public class OrderTest {
    private String accessToken;
    private User user;

    @Before
    public void setUp(){
        user = DataGenerator.getRandomUser();
        Response createResponse = UserApi.createUser(user);
        accessToken = createResponse.jsonPath().getString("accessToken");
    }

    @Test
    @DisplayName("Создание заказа с авторизацией")
    @Description("Проверка успешного создания заказа авторизованным пользователем")
    public void testCreateOrderWithAuth(){


        Order order = new Order(Arrays.asList("61c0c5a71d1f82001bdaaa6d", "61c0c5a71d1f82001bdaaa6f"));

        Response orderResponse = OrderApi.createOrder(order, accessToken);
        orderResponse.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("order.number", notNullValue())
                .body("name", notNullValue());

    }

    @Test
    @DisplayName("Создание заказа без авторизации")
    @Description("Проверка создания заказа без авторизации")
    public void testCreateOrderWithoutAuth(){
        Order order = new Order(Arrays.asList("61c0c5a71d1f82001bdaaa6d", "61c0c5a71d1f82001bdaaa6f"));
        Response orderResponse = OrderApi.createOrder(order, null);
        orderResponse.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));

    }

    @Test
    @DisplayName("Создание заказа с ингредиентами")
    @Description("Проверка успешного создания заказа с корректными ингредиентами")
    public void testCreateOrderWithIngredients(){

        Order order = new Order(Arrays.asList("61c0c5a71d1f82001bdaaa6d", "61c0c5a71d1f82001bdaaa6f", "61c0c5a71d1f82001bdaaa71"));
        Response orderResponse = OrderApi.createOrder(order, accessToken);
        orderResponse.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("order.ingredients", not(empty()));


    }

    @Test
    @DisplayName("Создание заказа без ингредиентов")
    @Description("Проверка ошибки при создании заказа без ингредиентов")
    public void testCreateOrderWithoutIngredients(){

        Order order = new Order(Collections.emptyList());
        Response orderResponse = OrderApi.createOrder(order, accessToken);
        orderResponse.then()
                .statusCode(400)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));


    }

    @Test
    @DisplayName("Создание заказа с неверным хешем ингредиентов")
    @Description("Проверка ошибки при создании заказа с некорректными хешами ингредиентов")
    public void testCreateOrderWithInvalidIngredientHash() {

        Order order = new Order(Arrays.asList("invalid_hash_1", "invalid_hash_2"));
        Response orderResponse = OrderApi.createOrder(order, accessToken);
        orderResponse.then()
                .statusCode(500);


    }

    @After
    public void tearDown(){
        if(accessToken !=null){
            UserApi.deleteUser(accessToken);
        }
    }
}
