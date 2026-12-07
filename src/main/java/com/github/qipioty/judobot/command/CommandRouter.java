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
    private static final String API_ERROR = "Данные IJF временно недоступны, попробуйте позже.";

    private final Map<String, BotCommand> commands;
    private final List<CallbackHandler> callbackHandlers;
    private final MainMenu menu;

    public CommandRouter(List<BotCommand> commandList,
                         List<CallbackHandler> callbackHandlers,
                         MainMenu menu) {
        this.commands = commandList.stream()
                .collect(Collectors.toMap(BotCommand::name, Function.identity()));
        this.callbackHandlers = callbackHandlers;
        this.menu = menu;
    }

    public Reply handle(String text) {
        String trimmed = menu.toCommand(text).trim();
        if (!trimmed.startsWith("/")) {
            return Reply.text("Не понял. Напишите /help, чтобы увидеть список команд.");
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
            return Reply.text("Неизвестная команда. Напишите /help.");
        }
        try {
            return command.reply(args);
        } catch (IjfApiException e) {
            log.error("Ошибка при работе с IJF API", e);
            return Reply.text(API_ERROR);
        }
    }

    public Reply handleCallback(String data) {
        for (CallbackHandler handler : callbackHandlers) {
            if (data.startsWith(handler.prefix())) {
                try {
                    return handler.handle(data);
                } catch (IjfApiException e) {
                    log.error("Ошибка при работе с IJF API", e);
                    return Reply.text(API_ERROR);
                }
            }
        }
        return Reply.text("Эта кнопка устарела. Напишите /help.");
    }
}