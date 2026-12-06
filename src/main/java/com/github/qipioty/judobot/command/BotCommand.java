package com.github.qipioty.judobot.command;

public interface BotCommand {

    String name();

    String execute(String args);
}