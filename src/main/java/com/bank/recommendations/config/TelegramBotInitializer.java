package com.bank.recommendations.config;

import com.bank.recommendations.service.TelegramBotService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

@Configuration
public class TelegramBotInitializer {

    @Bean
    public TelegramBotsApi telegramBotsApi(TelegramBotService botService) {
        try {
            TelegramBotsApi api = new TelegramBotsApi(DefaultBotSession.class);
            api.registerBot(botService);
            System.out.println("✅ Telegram Bot успешно зарегистрирован!");
            return api;
        } catch (TelegramApiException e) {
            System.err.println("❌ Ошибка регистрации Telegram Bot: " + e.getMessage());
            throw new RuntimeException("Failed to register Telegram bot", e);
        }
    }
}