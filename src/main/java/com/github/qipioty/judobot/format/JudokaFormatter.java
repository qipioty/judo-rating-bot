package com.github.qipioty.judobot.format;

import com.github.qipioty.judobot.model.JudokaInfo;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class JudokaFormatter {

    private static final int MAX_LIST = 10;

    public String format(String query, List<JudokaInfo> found, Map<Integer, String> weightNames) {
        if (found.isEmpty()) {
            return "Не нашёл спортсмена «" + query + "». Проверьте написание.";
        }
        if (found.size() == 1) {
            return card(found.get(0), weightNames);
        }
        StringBuilder text = new StringBuilder("Нашёл несколько спортсменов:\n\n");
        int number = 0;
        for (JudokaInfo judoka : found) {
            if (number == MAX_LIST) {
                text.append("\nУточните запрос, показаны не все.");
                break;
            }
            number++;
            text.append(number).append(". ").append(name(judoka))
                    .append(": ").append(shortInfo(judoka, weightNames)).append("\n");
        }
        return text.toString();
    }

    private String card(JudokaInfo judoka, Map<Integer, String> weightNames) {
        StringBuilder text = new StringBuilder(name(judoka)).append("\n")
                .append(judoka.gender().title());
        if (judoka.weightCategoryId() != null) {
            text.append(", ").append(weightNames.getOrDefault(judoka.weightCategoryId(), "?"));
        }
        text.append("\n");
        if (judoka.rank() == null) {
            text.append("Не в мировом рейтинге");
        } else {
            text.append("Место в мировом рейтинге: ").append(judoka.rank())
                    .append(", очков: ").append(judoka.points());
        }
        return text.toString();
    }

    private String shortInfo(JudokaInfo judoka, Map<Integer, String> weightNames) {
        if (judoka.rank() == null) {
            return "не в мировом рейтинге";
        }
        return weightNames.getOrDefault(judoka.weightCategoryId(), "?")
                + ", место " + judoka.rank() + ", " + judoka.points() + " очк.";
    }

    private String name(JudokaInfo judoka) {
        return judoka.lastName() + " " + judoka.firstName() + " (" + judoka.countryCode() + ")";
    }
}