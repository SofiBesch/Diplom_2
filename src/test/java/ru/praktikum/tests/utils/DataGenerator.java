package ru.praktikum.tests.utils;

import ru.praktikum.tests.models.User;

import java.util.UUID;

public class DataGenerator {
    public static User getRandomUser(){
        String randomEmail = "testuser_" + UUID.randomUUID().toString().substring(0, 8) + "@example.com";
        String randomName = "TestUser_" + UUID.randomUUID().toString().substring(0, 8);
        return new User(randomEmail, "password123", randomName);
    }

}
