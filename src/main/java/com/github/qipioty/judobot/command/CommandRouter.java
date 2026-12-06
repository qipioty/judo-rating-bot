package com.github.qipioty.judobot.command;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class CommandRouter {

    private final Map<String, BotCommand> commands;

    public CommandRouter(List<BotCommand> commandList) {
        this.commands = commandList.stream()
                .collect(Collectors.toMap(BotCommand::name, Function.identity()));
    }

    public String handle(String text) {
        String trimmed = text.trim();
        if (!trimmed.startsWith("/")) {
            return "Не понял. Напишите /help, чтобы увидеть список команд.";
        }
        String[] parts = trimmed.split("\\s+", 2);
        String name = parts[0].toLowerCase();
        int at = name.indexOf('@');
        if (at > 0) {
            name = name.substring(0, at);
        }
        String args = parts.length > 1 ? parts[1] : "";

        BotCommand command = commands.get(name);
        if (command == null) {
            return "Неизвестная команда. Напишите /help.";
        }
        return command.execute(args);
    }
}