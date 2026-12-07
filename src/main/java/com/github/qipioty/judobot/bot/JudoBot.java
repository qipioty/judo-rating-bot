package com.github.qipioty.judobot.bot;

import com.github.qipioty.judobot.command.CommandRouter;
import com.github.qipioty.judobot.command.MainMenu;
import com.github.qipioty.judobot.command.Reply;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Component
public class JudoBot extends TelegramLongPollingBot {

    private static final Logger log = LoggerFactory.getLogger(JudoBot.class);

    private final String botName;
    private final String token;
    private final CommandRouter router;
    private final MainMenu menu;

    public JudoBot(@Value("${telegram.botName}") String botName,
                   @Value("${telegram.token}") String token,
                   CommandRouter router,
                   MainMenu menu) {
        this.botName = botName;
        this.token = token;
        this.router = router;
        this.menu = menu;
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
        if (update.hasCallbackQuery()) {
            handleCallback(update.getCallbackQuery());
            return;
        }
        if (!update.hasMessage()) {
            return;
        }
        Message message = update.getMessage();
        Reply reply = message.hasText()
                ? router.handle(message.getText())
                : Reply.text("Я понимаю только текст");
        send(message.getChatId(), reply);
    }

    private void handleCallback(CallbackQuery query) {
        answerCallback(query.getId());
        Message message = query.getMessage();
        if (message == null) {
            return;
        }
        Reply reply = router.handleCallback(query.getData());
        edit(message.getChatId(), message.getMessageId(), reply);
    }

    private void send(long chatId, Reply reply) {
        SendMessage response = new SendMessage();
        response.setChatId(String.valueOf(chatId));
        response.setText(reply.text());
        if (reply.hasButtons()) {
            response.setReplyMarkup(keyboard(reply));
        } else {
            response.setReplyMarkup(menuKeyboard());
        }
        try {
            execute(response);
        } catch (TelegramApiException e) {
            throw new IllegalStateException("Не удалось отправить сообщение", e);
        }
    }

    private void edit(long chatId, int messageId, Reply reply) {
        EditMessageText edit = new EditMessageText();
        edit.setChatId(String.valueOf(chatId));
        edit.setMessageId(messageId);
        edit.setText(reply.text());
        if (reply.hasButtons()) {
            edit.setReplyMarkup(keyboard(reply));
        }
        try {
            execute(edit);
        } catch (TelegramApiException e) {
            log.warn("Не удалось изменить сообщение: {}", e.getMessage());
        }
    }

    private void answerCallback(String callbackId) {
        AnswerCallbackQuery answer = new AnswerCallbackQuery();
        answer.setCallbackQueryId(callbackId);
        try {
            execute(answer);
        } catch (TelegramApiException e) {
            log.warn("Не удалось ответить на нажатие: {}", e.getMessage());
        }
    }

    private InlineKeyboardMarkup keyboard(Reply reply) {
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        for (List<Reply.Button> row : reply.buttons()) {
            List<InlineKeyboardButton> line = new ArrayList<>();
            for (Reply.Button b : row) {
                InlineKeyboardButton button = new InlineKeyboardButton();
                button.setText(b.label());
                button.setCallbackData(b.data());
                line.add(button);
            }
            rows.add(line);
        }
        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        markup.setKeyboard(rows);
        return markup;
    }

    private ReplyKeyboardMarkup menuKeyboard() {
        List<KeyboardRow> rows = new ArrayList<>();
        for (List<String> labels : menu.rows()) {
            KeyboardRow row = new KeyboardRow();
            row.addAll(labels);
            rows.add(row);
        }
        ReplyKeyboardMarkup markup = new ReplyKeyboardMarkup();
        markup.setKeyboard(rows);
        markup.setResizeKeyboard(true);
        return markup;
    }
}