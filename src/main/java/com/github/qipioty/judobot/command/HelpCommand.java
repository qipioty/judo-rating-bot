package com.github.qipioty.judobot.command;

import org.springframework.stereotype.Component;

@Component
public class HelpCommand implements BotCommand {

    @Override
    public String name() {
        return "/help";
    }

    @Override
    public String execute(String args) {
        return "Доступные команды:\n"
                + "/start: приветствие\n"
                + "/help: список команд\n"
                + "/weights: весовые категории\n"
                + "/rank пол вес: топ мирового рейтинга, например /rank m -73\n"
                + "Скоро появится /judoka.";
    }
}