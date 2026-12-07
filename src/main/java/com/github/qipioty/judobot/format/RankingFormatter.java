package com.github.qipioty.judobot.format;

import com.github.qipioty.judobot.model.Gender;
import com.github.qipioty.judobot.model.RankingEntry;
import com.github.qipioty.judobot.model.RankingPage;
import com.github.qipioty.judobot.model.WeightCategory;
import org.springframework.stereotype.Component;

@Component
public class RankingFormatter {

    public String format(Gender gender, WeightCategory weight, RankingPage page) {
        if (page.entries().isEmpty()) {
            return "В этой категории нет данных.";
        }
        StringBuilder text = new StringBuilder("Мировой рейтинг, ")
                .append(gender.title().toLowerCase())
                .append(", ")
                .append(weight.fullName())
                .append("\n\n");
        for (RankingEntry entry : page.entries()) {
            text.append(entry.place()).append(". ")
                    .append(trend(entry)).append(" ")
                    .append(entry.lastName()).append(" ")
                    .append(entry.firstName())
                    .append(" (").append(entry.countryCode()).append("), ")
                    .append(entry.points()).append(" очк.\n");
        }
        return text.toString();
    }

    private String trend(RankingEntry entry) {
        if (entry.previousPlace() > entry.place()) {
            return "▲";
        }
        if (entry.previousPlace() < entry.place()) {
            return "▼";
        }
        return "=";
    }
}