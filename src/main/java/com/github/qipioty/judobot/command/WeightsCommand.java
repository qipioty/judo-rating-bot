package com.github.qipioty.judobot.command;

import com.github.qipioty.judobot.model.Gender;
import com.github.qipioty.judobot.model.WeightCategory;
import com.github.qipioty.judobot.service.WeightService;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class WeightsCommand implements BotCommand {

    private final WeightService weightService;

    public WeightsCommand(WeightService weightService) {
        this.weightService = weightService;
    }

    @Override
    public String name() {
        return "/weights";
    }

    @Override
    public Reply reply(String args) {
        StringBuilder text = new StringBuilder("Весовые категории (взрослые):");
        for (Gender gender : Gender.values()) {
            String weights = weightService.getWeights(gender).stream()
                    .map(WeightCategory::fullName)
                    .collect(Collectors.joining(", "));
            text.append("\n\n").append(gender.title()).append(": ").append(weights);
        }
        return Reply.text(text.toString());
    }
}