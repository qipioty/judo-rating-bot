package com.github.qipioty.judobot.command;

import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class MainMenu {

    private static final List<List<String>> ROWS = List.of(
            List.of("Рейтинг", "Весовые категории"),
            List.of("Найти спортсмена", "Помощь"));

    private static final Map<String, String> COMMANDS = Map.of(
            "Рейтинг", "/rank",
            "Весовые категории", "/weights",
            "Найти спортсмена", "/judoka",
            "Помощь", "/help");

    public List<List<String>> rows() {
        return ROWS;
    }

    public String toCommand(String text) {
        return COMMANDS.getOrDefault(text.trim(), text);
    }
}