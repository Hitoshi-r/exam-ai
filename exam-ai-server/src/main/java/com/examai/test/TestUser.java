package com.examai.test;

import lombok.Data;

@Data
public class TestUser {

    private String name;

    public static void main(String[] args) {
        TestUser user = new TestUser();
        user.setName("123");

    }

}


