package com.example.mafia_bot.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class TextsService {

    public String signUp(){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        LocalDateTime dateTime = LocalDateTime.now().plusDays(1);

        return "Открываю запись на игры во вторник " + dateTime.format(formatter) +
                " , начало в 18:00 \n" +
                "Для записи на игры напиши сообщение в формате:\n" +
                "\"+ {твой ник} {время во сколько планируешь прийти(интервал 30 минут: чч:00, чч:30)}\"\n" +
                "Пример:     \"+ капибара 18:30\"" +
                "\nЕсли ты записался, обратного пути нет, придется идти тащить красные игры, " +
                "сдаваться лицом на доне, " +
                "гореть на шерифе, но зато в дружеской атмосфере))";
    }

    public StringBuilder listPlayers(){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        LocalDateTime dateTime = LocalDateTime.now().plusDays(1);

        return new StringBuilder("Спортивная мафия во вторник \n " + dateTime.format(formatter) +
                "/Начало в 18.00 \n " +
                "Кафе \"Клуб Путешественников\" Фрунзе 2а \n\n Тренер: Левша \n");
    }

}
