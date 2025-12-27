package de.almairtech.deutschtestbot;

import de.almairtech.deutschtestbot.model.Exercise;
import de.almairtech.deutschtestbot.repository.ExerciseRepository;
import de.almairtech.deutschtestbot.service.TelegramBotService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

@SpringBootApplication
public class DeutschTestBotApplication {

	public static void main(String[] args) {
		SpringApplication.run(DeutschTestBotApplication.class, args);
	}


	@Bean
	public TelegramBotsApi telegramBotsApi(TelegramBotService telegramBotService) throws TelegramApiException {
		TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
		botsApi.registerBot(telegramBotService);
		System.out.println("✅ Telegram bot registered successfully.");
		return botsApi;
	}

//	@Bean
//	CommandLineRunner initData(ExerciseRepository repo) {
//		return args -> {
//			if (repo.count() == 0) {
//				Exercise ex1 = new Exercise();
//				ex1.setLevel("B1");
//				ex1.setSkill("LESEN");
//				ex1.setQuestion("Warum kaufen manche Menschen lieber im Laden?");
//				ex1.setOptionA("Weil es billiger ist");
//				ex1.setOptionB("Weil sie den Verkäufer sehen möchten");
//				ex1.setOptionC("Weil es schneller ist");
//				ex1.setCorrectAnswer("B");
//				ex1.setExplanation("Sie möchten persönlichen Kontakt im Geschäft.");
//				repo.save(ex1);
//
//				Exercise ex2 = new Exercise();
//				ex2.setLevel("B1");
//				ex2.setSkill("HOEREN");
//				ex2.setQuestion("Was möchte die Frau trinken?");
//				ex2.setOptionA("Wasser");
//				ex2.setOptionB("Kaffee");
//				ex2.setOptionC("Tee");
//				ex2.setCorrectAnswer("C");
//				ex2.setExplanation("Im Dialog sagt sie: 'Ich nehme einen Tee.'");
//				repo.save(ex2);
//
//				System.out.println("✅ Beispielübungen wurden erfolgreich hinzugefügt!");
//			}
//		};
//	}
}