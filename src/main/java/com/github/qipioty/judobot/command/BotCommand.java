package com.github.qipioty.judobot.command;

public interface BotCommand {

    String name();

    Reply reply(String args);
}