package com.github.qipioty.judobot.command;

public interface BotCommand {

    String name();

    String execute(String args);

    default Reply reply(String args) {
        return Reply.text(execute(args));
    }
}