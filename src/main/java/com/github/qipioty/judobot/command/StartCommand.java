package com.github.qipioty.judobot.command;

import org.springframework.stereotype.Component;

@Component
public class StartCommand implements BotCommand {

    @Override
    public String name() {
        return "/start";
    }

    @Override
    public Reply reply(String args) {
        return Reply.text("Добро пожаловать! Я бот с мировым рейтингом дзюдо.\n"
                + "Напишите /help, чтобы увидеть список команд.");
    }
}