package com.bank.recommendations.service;

import com.bank.recommendations.dto.ProductDto;
import com.bank.recommendations.dto.RecommendationResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class TelegramBotService extends TelegramLongPollingBot {

    private final String botUsername;
    private final String botToken;
    private final RecommendationService recommendationService;
    private final JdbcTemplate jdbcTemplate;

    public TelegramBotService(
            @Value("${telegram.bot.username}") String botUsername,
            @Value("${telegram.bot.token}") String botToken,
            RecommendationService recommendationService,
            JdbcTemplate jdbcTemplate) {
        this.botUsername = botUsername;
        this.botToken = botToken;
        this.recommendationService = recommendationService;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public String getBotUsername() {
        return botUsername;
    }

    @Override
    public String getBotToken() {
        return botToken;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String chatId = update.getMessage().getChatId().toString();
            String text = update.getMessage().getText();

            if (text.equals("/start")) {
                sendHelpMessage(chatId);
                return;
            }

            if (text.startsWith("/recommend")) {
                String username = text.replace("/recommend", "").trim();
                handleRecommendCommand(chatId, username);
                return;
            }

            sendHelpMessage(chatId);
        }
    }

    private void sendHelpMessage(String chatId) {
        String help = """
                🤖 *Банк «Стар» — Рекомендательная система*
                
                📋 *Доступные команды:*
                /start — показать это сообщение
                /recommend <имя> — получить рекомендации для пользователя
                
                📝 *Пример:*
                /recommend Иван Иванов
                """;
        sendMessage(chatId, help);
    }

    private void handleRecommendCommand(String chatId, String username) {
        if (username.isEmpty()) {
            sendMessage(chatId, "❌ Пожалуйста, укажите имя пользователя.\nПример: /recommend Иван Иванов");
            return;
        }

        // Ищем пользователя в H2 базе
        String sql = """
                SELECT id, first_name, last_name 
                FROM users 
                WHERE LOWER(first_name || ' ' || last_name) LIKE LOWER(?)
                """;
        String searchPattern = "%" + username + "%";

        List<Map<String, Object>> users = jdbcTemplate.queryForList(sql, searchPattern);

        if (users.isEmpty()) {
            sendMessage(chatId, "❌ Пользователь не найден");
            return;
        }

        if (users.size() > 1) {
            sendMessage(chatId, "❌ Пользователь не найден");
            return;
        }

        Map<String, Object> user = users.get(0);
        UUID userId = UUID.fromString(user.get("id").toString());
        String firstName = user.get("first_name").toString();
        String lastName = user.get("last_name").toString();

        // Получаем рекомендации
        RecommendationResponse response = recommendationService.getRecommendations(userId);

        // Формируем ответ
        StringBuilder message = new StringBuilder();
        message.append("👋 *Здравствуйте ").append(firstName).append(" ").append(lastName).append("!*\n\n");
        message.append("📌 *Новые продукты для вас:*\n\n");

        List<ProductDto> recommendations = response.getRecommendations();
        if (recommendations.isEmpty()) {
            message.append("К сожалению, для вас пока нет рекомендаций.😔");
        } else {
            for (int i = 0; i < recommendations.size(); i++) {
                ProductDto product = recommendations.get(i);
                message.append(i + 1).append(". *").append(product.getName()).append("*\n");
                message.append("   ").append(product.getText()).append("\n\n");
            }
        }

        sendMessage(chatId, message.toString());
    }

    private void sendMessage(String chatId, String text) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText(text);
        message.setParseMode("Markdown");
        try {
            execute(message);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }
}