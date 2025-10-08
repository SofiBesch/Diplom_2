package ru.praktikum.tests.api;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import ru.praktikum.tests.models.Order;


import static io.restassured.RestAssured.given;

public class OrderApi {
    private static final String BASE_URL = "https://stellarburgers.nomoreparties.site";
    private static final String ORDERS_ENDPOINT = "/api/orders";

    @Step("Создание заказа")
    public static Response createOrder (Order order, String accessToken){
        if(accessToken !=null && !accessToken.isEmpty()) {
            return given()
                    .header("Content-type", "application/json")
                    .header("Authorization", accessToken)
                    .baseUri(BASE_URL)
                    .body(order)
                    .when()
                    .post(ORDERS_ENDPOINT);
        }else {
            return given()
                    .header("Content-type", "application/json")
                    .baseUri(BASE_URL)
                    .body(order)
                    .when()
                    .post(ORDERS_ENDPOINT);
        }
    }
    @Step("Получение заказов пользователя")
    public static Response getUserOrder (String accessToken){
        return given()
                .header("Content-type", "application/json")
                .header("Authorization", accessToken)
                .baseUri(BASE_URL)
                .body(accessToken)
                .when()
                .get(ORDERS_ENDPOINT);

    }
}
