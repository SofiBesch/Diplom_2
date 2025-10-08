package ru.praktikum.tests.utils;

import groovyjarjarantlr4.v4.codegen.model.SrcOp;
import ru.praktikum.tests.models.User;

import java.util.UUID;

public class DataGenerator {
    public static User getRandomUser(){
        String randomEmail = "testuser_" + UUID.randomUUID().toString().substring(0, 8) + "@example.com";
        String randomName = "TestUser_" + UUID.randomUUID().toString().substring(0, 8);
        return new User(randomEmail, "password123", randomName);
    }

    public static User getExistingUser(){
        return new User("existinguser@example.com", "password123", "ExistingUser");
    }
}
