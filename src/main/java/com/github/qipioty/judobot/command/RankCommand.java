package com.github.qipioty.judobot.command;

import com.github.qipioty.judobot.format.RankingFormatter;
import com.github.qipioty.judobot.model.Gender;
import com.github.qipioty.judobot.model.RankingPage;
import com.github.qipioty.judobot.model.WeightCategory;
import com.github.qipioty.judobot.service.RankingService;
import com.github.qipioty.judobot.service.WeightService;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class RankCommand implements BotCommand, CallbackHandler {

    private static final String USAGE =
            "Формат: /rank пол вес [страница]\n"
                    + "Например: /rank m -73 или /rank f -52 2\n"
                    + "Или просто /rank, и выберите кнопками.\n"
                    + "Список весов: /weights";
    private static final String PREFIX = "rank:";
    private static final int WEIGHTS_PER_ROW = 3;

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
    public Reply reply(String args) {
        String trimmed = args.trim();
        if (trimmed.isEmpty()) {
            return genderChoice();
        }
        String[] parts = trimmed.split("\\s+");
        if (parts.length < 2) {
            return Reply.text(USAGE);
        }
        Gender gender = parseGender(parts[0]);
        if (gender == null) {
            return Reply.text(USAGE);
        }
        String weightName = normalizeWeight(parts[1]);
        Optional<WeightCategory> weight = weightService.getWeights(gender).stream()
                .filter(w -> w.name().equals(weightName))
                .findFirst();
        if (weight.isEmpty()) {
            return Reply.text("Нет такой весовой категории. Посмотрите список: /weights");
        }
        int pageNumber = 1;
        if (parts.length >= 3) {
            try {
                pageNumber = Integer.parseInt(parts[2]);
            } catch (NumberFormatException e) {
                return Reply.text(USAGE);
            }
            if (pageNumber < 1) {
                return Reply.text(USAGE);
            }
        }
        return rankingReply(gender, weight.get(), pageNumber);
    }

    @Override
    public String prefix() {
        return PREFIX;
    }

    @Override
    public Reply handle(String data) {
        if ((PREFIX + "g").equals(data)) {
            return genderChoice();
        }
        String[] parts = data.split(":", -1);
        if (parts.length < 3 || !data.startsWith(PREFIX)) {
            return staleButton();
        }
        Gender gender = genderByCode(parts[2]);
        if (gender == null) {
            return staleButton();
        }
        return switch (parts[1]) {
            case "w" -> parts.length == 3 ? weightChoice(gender) : staleButton();
            case "r" -> parts.length == 5 ? rankingFromCallback(gender, parts[3], parts[4]) : staleButton();
            default -> staleButton();
        };
    }

    private Reply rankingFromCallback(Gender gender, String weight, String pageNumber) {
        int weightId;
        int page;
        try {
            weightId = Integer.parseInt(weight);
            page = Integer.parseInt(pageNumber);
        } catch (NumberFormatException e) {
            return staleButton();
        }
        return page > 0 ? rankingById(gender, weightId, page) : staleButton();
    }

    private Reply genderChoice() {
        return new Reply("Мировой рейтинг (взрослые). Выберите категорию:",
                List.of(List.of(
                        new Reply.Button("Мужчины", PREFIX + "w:m"),
                        new Reply.Button("Женщины", PREFIX + "w:f"))));
    }

    private Reply weightChoice(Gender gender) {
        List<List<Reply.Button>> rows = new ArrayList<>();
        List<Reply.Button> row = new ArrayList<>();
        for (WeightCategory weight : weightService.getWeights(gender)) {
            row.add(new Reply.Button(weight.fullName(),
                    PREFIX + "r:" + code(gender) + ":" + weight.id() + ":1"));
            if (row.size() == WEIGHTS_PER_ROW) {
                rows.add(row);
                row = new ArrayList<>();
            }
        }
        if (!row.isEmpty()) {
            rows.add(row);
        }
        rows.add(List.of(new Reply.Button("↩ Назад", PREFIX + "g")));
        return new Reply("Мировой рейтинг, " + gender.title().toLowerCase()
                + ". Выберите вес:", rows);
    }

    private Reply rankingById(Gender gender, int weightId, int page) {
        Optional<WeightCategory> weight = weightService.getWeights(gender).stream()
                .filter(w -> w.id() == weightId)
                .findFirst();
        if (weight.isEmpty()) {
            return staleButton();
        }
        return rankingReply(gender, weight.get(), page);
    }

    private Reply rankingReply(Gender gender, WeightCategory weight, int page) {
        RankingPage result = rankingService.getRanking(gender, weight, page);
        String text = formatter.format(gender, weight, result);
        String base = PREFIX + "r:" + code(gender) + ":" + weight.id() + ":";

        List<Reply.Button> navigation = new ArrayList<>();
        if (page > 1) {
            navigation.add(new Reply.Button("◀ Назад", base + (page - 1)));
        }
        if (result.hasMore()) {
            navigation.add(new Reply.Button("Вперёд ▶", base + (page + 1)));
        }
        List<List<Reply.Button>> rows = new ArrayList<>();
        if (!navigation.isEmpty()) {
            rows.add(navigation);
        }
        rows.add(List.of(new Reply.Button("↩ Другой вес",
                PREFIX + "w:" + code(gender))));
        return new Reply(text, rows);
    }

    private Reply staleButton() {
        return Reply.text("Эта кнопка устарела. Напишите /rank.");
    }

    private String code(Gender gender) {
        return gender == Gender.MALE ? "m" : "f";
    }

    private Gender genderByCode(String code) {
        return switch (code) {
            case "m" -> Gender.MALE;
            case "f" -> Gender.FEMALE;
            default -> null;
        };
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