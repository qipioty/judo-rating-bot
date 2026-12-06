package com.github.qipioty.judobot.command;

import org.springframework.stereotype.Component;

@Component
public class StartCommand implements BotCommand {

    @Override
    public String name() {
        return "/start";
    }

    @Override
    public String execute(String args) {
        return "Добро пожаловать! Я бот с мировым рейтингом дзюдо.\n"
                + "Напишите /help, чтобы увидеть список команд.";
    }
}