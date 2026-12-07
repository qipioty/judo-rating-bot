package com.github.qipioty.judobot.command;

import com.github.qipioty.judobot.ijf.IjfApiException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class CommandRouter {

    private static final Logger log = LoggerFactory.getLogger(CommandRouter.class);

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
        try {
            return command.execute(args);
        } catch (IjfApiException e) {
            log.error("Ошибка при работе с IJF API", e);
            return "Данные IJF временно недоступны, попробуйте позже.";
        }
    }
}