package com.github.qipioty.judobot.model;

public record JudokaInfo(int id, String firstName, String lastName, Gender gender,
                         String countryCode, Integer weightCategoryId,
                         Integer rank, Integer points) {
}