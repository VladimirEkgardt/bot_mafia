package com.example.mafia_bot.service;

import com.example.mafia_bot.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.reactions.SetMessageReaction;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.reactions.ReactionType;
import org.telegram.telegrambots.meta.api.objects.reactions.ReactionTypeEmoji;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Slf4j
public class BotService extends TelegramLongPollingBot {

    @Value("${bot.username}")
    private String username;

    private final UserRepository userRepository;
    private final TextsService textsService;

    @Value("${bot.id.id_reds}")
    private Long chatRedsId;

    @Value("${bot.id.id_bot}")
    private Long botId;

    public BotService(@Value("${bot.token}") String token, UserRepository userRepository, TextsService textsService) {
        super(token);
        this.userRepository = userRepository;
        this.textsService = textsService;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            Message message = update.getMessage();

            if (Objects.equals(message.getChatId(), botId)) {
                String messageText = message.getText();

                if (validationMessage(messageText)) {
                    String[] user = messageText.split(" ");
                    Integer messageId = message.getMessageId();
                    String name = user[1];
                    String time = user[2];
                    userRepository.addNewUserToList(name, time);

                    try {
                        setReaction(botId, messageId);
                    } catch (TelegramApiException e){
                        throw new RuntimeException(e);
                    }
                }
            }

            if (Objects.equals(message.getChatId(), chatRedsId)) {
//                String messageText = message.getText();
//                message.
//                if (validationMessage(messageText)) {
//                    String[] user = messageText.split(" ");
//                    Integer messageId = message.getMessageId();
//                    String name = user[1];
//                    String time = user[2];
//                    userRepository.addNewUserToList(name, time);
//
//                }
            }
        }
    }

    @Override
    public String getBotUsername() {
        return username;
    }

    private void sendMessage(Long chatId, String message) {
        SendMessage sendMessage = new SendMessage();
        sendMessage.setChatId(chatId);
        sendMessage.setText(message);

        try {
            execute(sendMessage);
        } catch (TelegramApiException e) {
            log.error(e.getMessage());
        }
    }

    private void setReaction(Long chatId, Integer messageId) throws TelegramApiException {
        SetMessageReaction reaction = new SetMessageReaction();

        reaction.setChatId(chatId);
        reaction.setMessageId(messageId);

        ReactionTypeEmoji emoji = new ReactionTypeEmoji();
        emoji.setEmoji("👍");

        reaction.setReactionTypes(List.of(emoji));
        reaction.setIsBig(false);

        execute(reaction);
    }

    private boolean validationMessage(String message) {
        Pattern pattern = Pattern.compile("^[+] [a-zA-Z0-9а-яА-Я]* [0-9]{2}:[03]{2}$");
        Matcher matcher = pattern.matcher(message);

        return matcher.matches();
    }

    @Scheduled(cron = "${bot.cron.player_list}")
    public void listPlayers() {
        StringBuilder listPlayers = textsService.listPlayers();

        for (int i = 0; i < userRepository.countTimes(); i++) {
            String time = userRepository.getTimeN(i);
            listPlayers.append(time).append(":\n");
            for (int j = 0; j < userRepository.getCountUsersOnTime(time); j++) {
                listPlayers.append(j + 1).append(". ").append(userRepository.getUserN(time, j)).append("\n");
            }
            listPlayers.append("\n");
        }

//        sendMessage(chatRedsId, listPlayers.toString());
        sendMessage(botId, listPlayers.toString());
    }

    @Scheduled(cron = "${bot.cron.monday}")
    public void signUpForGameTuesday() {
        String signUp = textsService.signUp();

        userRepository.openAnEntry();
//        sendMessage(chatRedsId, signUp);
        sendMessage(botId, signUp);
//        "0 0 0 * * 1"
    }

    /*public void sendMenu(){
        SendMessage message = new SendMessage();
        message.setChatId(botId);
        message.setText("Hello");

        ReplyKeyboardMarkup keyboardMarkup = new ReplyKeyboardMarkup();
        List<KeyboardRow> keyboards = new ArrayList<>();

        KeyboardRow row1 = new KeyboardRow();
        row1.add("Кнопка 1");
        row1.add("Кнопка 2");

        keyboards.add(row1);
        keyboardMarkup.setKeyboard(keyboards);

        message.setReplyMarkup(keyboardMarkup);

        try{
            execute(message);
        } catch (TelegramApiException ex){
            log.error(ex.getMessage());
        }
    }*/
}

