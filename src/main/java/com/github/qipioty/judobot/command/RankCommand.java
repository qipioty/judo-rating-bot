package com.github.qipioty.judobot.command;

import com.github.qipioty.judobot.format.RankingFormatter;
import com.github.qipioty.judobot.model.Gender;
import com.github.qipioty.judobot.model.RankingPage;
import com.github.qipioty.judobot.model.WeightCategory;
import com.github.qipioty.judobot.service.RankingService;
import com.github.qipioty.judobot.service.WeightService;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class RankCommand implements BotCommand {

    private static final String USAGE =
            "Формат: /rank пол вес [страница]\n"
                    + "Например: /rank m -73 или /rank f -52 2\n"
                    + "Список весов: /weights";

    private final WeightService weightService;
    private final RankingService rankingService;
    private final RankingFormatter formatter;

    public RankCommand(WeightService weightService,
                       RankingService rankingService,
                       RankingFormatter formatter) {
        this.weightService = weightService;
        this.rankingService = rankingService;
        this.formatter = formatter;
    }

    @Override
    public String name() {
        return "/rank";
    }

    @Override
    public String execute(String args) {
        String[] parts = args.trim().split("\\s+");
        if (parts.length < 2) {
            return USAGE;
        }
        Gender gender = parseGender(parts[0]);
        if (gender == null) {
            return USAGE;
        }
        String weightName = normalizeWeight(parts[1]);
        Optional<WeightCategory> weight = weightService.getWeights(gender).stream()
                .filter(w -> w.name().equals(weightName))
                .findFirst();
        if (weight.isEmpty()) {
            return "Нет такой весовой категории. Посмотрите список: /weights";
        }
        int pageNumber = 1;
        if (parts.length >= 3) {
            try {
                pageNumber = Integer.parseInt(parts[2]);
            } catch (NumberFormatException e) {
                return USAGE;
            }
            if (pageNumber < 1) {
                return USAGE;
            }
        }
        RankingPage page = rankingService.getRanking(gender, weight.get(), pageNumber);
        String text = formatter.format(gender, weight.get(), page);
        if (page.hasMore()) {
            text += "\nСледующая страница: /rank " + parts[0] + " " + parts[1]
                    + " " + (pageNumber + 1);
        }
        return text;
    }

    private Gender parseGender(String value) {
        return switch (value.toLowerCase()) {
            case "m", "м", "муж" -> Gender.MALE;
            case "f", "ж", "жен" -> Gender.FEMALE;
            default -> null;
        };
    }

    private String normalizeWeight(String value) {
        if (value.startsWith("-") || value.startsWith("+")) {
            return value;
        }
        return "-" + value;
    }
}