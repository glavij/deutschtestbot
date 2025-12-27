package de.almairtech.deutschtestbot.service;


import de.almairtech.deutschtestbot.config.BotConfig;
import de.almairtech.deutschtestbot.model.Exercise;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.ArrayList;
import java.util.List;

@Service
public class TelegramBotService extends TelegramLongPollingBot {

    private final BotConfig botConfig;
    private final ExerciseService exerciseService;

    public TelegramBotService(BotConfig botConfig, ExerciseService exerciseService) {
        super(botConfig.getBotToken());
        this.botConfig = botConfig;
        this.exerciseService = exerciseService;
    }

    @Override
    public String getBotUsername() {
        return botConfig.getBotUsername();
    }

    @Override
    public void onUpdateReceived(Update update) {
        try {
            if (update.hasMessage() && update.getMessage().hasText()) {
                String text = update.getMessage().getText();
                Long chatId = update.getMessage().getChatId();

                if ("/start".equalsIgnoreCase(text)) {
                    sendLevelSelection(chatId);
                } else {
                    sendText(chatId, "Bitte senden Sie /start, um zu beginnen. 😊");
                }

            } else if (update.hasCallbackQuery()) {
                String callbackData = update.getCallbackQuery().getData();
                Long chatId = update.getCallbackQuery().getMessage().getChatId();

                switch (callbackData) {
                    case "LEVEL_B1" -> {
                        sendText(chatId, "✅ Niveau *B1* ausgewählt.\nBitte wählen Sie eine Fertigkeit aus:");
                        sendSkillMenu(chatId, "B1");
                    }
                    case "LEVEL_B2" -> {
                        sendText(chatId, "✅ Niveau *B2* ausgewählt.\nBitte wählen Sie eine Fertigkeit aus:");
                        sendSkillMenu(chatId, "B2");
                    }
                    case "LESEN" -> sendExercises(chatId, "B1", "LESEN");
                    case "HOEREN" -> sendExercises(chatId, "B1", "HOEREN");
                    case "SCHREIBEN" -> sendExercises(chatId, "B1", "SCHREIBEN");
                    case "SPRECHEN" -> sendExercises(chatId, "B1", "SPRECHEN");
                    default -> {
                        if (callbackData.startsWith("ANSWER_")) {
                            handleAnswer(callbackData, chatId);
                        } else {
                            sendText(chatId, "Unbekannte Auswahl!");
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // --- سطح انتخاب ---
    private void sendLevelSelection(Long chatId) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId.toString());
        message.setText("👋 Willkommen beim *DeutschTestBot!*\n\nBitte wählen Sie Ihr Niveau aus:");
        message.setParseMode("Markdown");

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        rows.add(List.of(
                InlineKeyboardButton.builder().text("🇩🇪 Niveau B1").callbackData("LEVEL_B1").build(),
                InlineKeyboardButton.builder().text("🇩🇪 Niveau B2").callbackData("LEVEL_B2").build()
        ));

        markup.setKeyboard(rows);
        message.setReplyMarkup(markup);

        try {
            execute(message);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // --- انتخاب مهارت ---
    private void sendSkillMenu(Long chatId, String level) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId.toString());
        message.setText("📚 Niveau *" + level + "*\nWählen Sie eine Fertigkeit:");
        message.setParseMode("Markdown");

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        List<InlineKeyboardButton> row1 = List.of(
                InlineKeyboardButton.builder().text("📖 Lesen").callbackData("LESEN").build(),
                InlineKeyboardButton.builder().text("👂 Hören").callbackData("HOEREN").build()
        );

        List<InlineKeyboardButton> row2 = List.of(
                InlineKeyboardButton.builder().text("✍️ Schreiben").callbackData("SCHREIBEN").build(),
                InlineKeyboardButton.builder().text("🗣️ Sprechen").callbackData("SPRECHEN").build()
        );

        rows.add(row1);
        rows.add(row2);
        markup.setKeyboard(rows);
        message.setReplyMarkup(markup);

        try {
            execute(message);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // --- نمایش تمرین‌ها از دیتابیس ---
    private void sendExercises(Long chatId, String level, String skill) {
        var exercises = exerciseService.getExercises(level, skill);

        if (exercises.isEmpty()) {
            sendText(chatId, "❌ Keine Übungen gefunden für " + skill + " (" + level + ")");
            return;
        }

        for (Exercise ex : exercises) {
            String text = """
                    *%s – %s*

                    %s
                    A) %s
                    B) %s
                    C) %s
                    """.formatted(skill, level, ex.getQuestion(), ex.getOptionA(), ex.getOptionB(), ex.getOptionC());

            SendMessage message = new SendMessage(chatId.toString(), text);
            message.setParseMode("Markdown");

            // دکمه‌ها برای انتخاب پاسخ
            InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
            List<List<InlineKeyboardButton>> rows = new ArrayList<>();

            rows.add(List.of(
                    InlineKeyboardButton.builder().text("A").callbackData("ANSWER_" + ex.getId() + "_A").build(),
                    InlineKeyboardButton.builder().text("B").callbackData("ANSWER_" + ex.getId() + "_B").build(),
                    InlineKeyboardButton.builder().text("C").callbackData("ANSWER_" + ex.getId() + "_C").build()
            ));

            markup.setKeyboard(rows);
            message.setReplyMarkup(markup);

            try {
                execute(message);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // --- بررسی پاسخ ---
    private void handleAnswer(String callbackData, Long chatId) {
        try {
            // شکل داده: ANSWER_1_A
            String[] parts = callbackData.split("_");
            Long exerciseId = Long.parseLong(parts[1]);
            String selected = parts[2];

            // تمرین رو پیدا می‌کنیم
            var exerciseOpt = exerciseService.getExercises("B1", "LESEN").stream()
                    .filter(ex -> ex.getId().equals(exerciseId))
                    .findFirst();

            if (exerciseOpt.isEmpty()) {
                sendText(chatId, "❌ Übung nicht gefunden!");
                return;
            }

            var ex = exerciseOpt.get();
            if (selected.equalsIgnoreCase(ex.getCorrectAnswer())) {
                sendText(chatId, "✅ *Richtig!* \n\n_" + ex.getExplanation() + "_");
            } else {
                sendText(chatId, "❌ *Falsch!* \n\nRichtige Antwort: *" + ex.getCorrectAnswer() + "*\n_" + ex.getExplanation() + "_");
            }

        } catch (Exception e) {
            e.printStackTrace();
            sendText(chatId, "⚠️ Fehler bei der Auswertung!");
        }
    }

    // --- متد کمکی ارسال متن ---
    private void sendText(Long chatId, String text) {
        try {
            execute(SendMessage.builder()
                    .chatId(chatId.toString())
                    .text(text)
                    .parseMode("Markdown")
                    .build());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}