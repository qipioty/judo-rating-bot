package com.github.qipioty.judobot.model;

public enum Gender {
    MALE("Мужчины"),
    FEMALE("Женщины");

    private final String title;

    Gender(String title) {
        this.title = title;
    }

    public String title() {
        return title;
    }
}