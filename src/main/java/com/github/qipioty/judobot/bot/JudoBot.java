package com.github.qipioty.judobot.bot;

import com.github.qipioty.judobot.command.CommandRouter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Component
public class JudoBot extends TelegramLongPollingBot {

    private final String botName;
    private final String token;
    private final CommandRouter router;

    public JudoBot(@Value("${telegram.botName}") String botName,
                   @Value("${telegram.token}") String token,
                   CommandRouter router) {
        this.botName = botName;
        this.token = token;
        this.router = router;
    }

    @Override
    public String getBotUsername() {
        return botName;
    }

    @Override
    public String getBotToken() {
        return token;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (!update.hasMessage()) {
            return;
        }
        Message message = update.getMessage();
        String answer = message.hasText()
                ? router.handle(message.getText())
                : "Я понимаю только текст";
        send(message.getChatId(), answer);
    }

    private void send(long chatId, String text) {
        SendMessage response = new SendMessage();
        response.setChatId(String.valueOf(chatId));
        response.setText(text);
        try {
            execute(response);
        } catch (TelegramApiException e) {
            throw new IllegalStateException("Не удалось отправить сообщение", e);
        }
    }
}