package com.github.qipioty.judobot.command;

import org.springframework.stereotype.Component;

@Component
public class HelpCommand implements BotCommand {

    @Override
    public String name() {
        return "/help";
    }

    @Override
    public Reply reply(String args) {
        return Reply.text("Доступные команды:\n"
                + "/start: приветствие\n"
                + "/help: список команд\n"
                + "/weights: весовые категории\n"
                + "/rank: мировой рейтинг (кнопками или /rank m -73)\n"
                + "/judoka фамилия: найти спортсмена, например /judoka Arbuzov");
    }
}