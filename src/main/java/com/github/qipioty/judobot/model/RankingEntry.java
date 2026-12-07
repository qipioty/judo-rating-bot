package com.github.qipioty.judobot.model;

public record RankingEntry(int place, int previousPlace, String firstName,
                           String lastName, String countryCode, int points) {
}