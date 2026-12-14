package bot;

import ai.AIClient;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

import io.github.cdimascio.dotenv.Dotenv;
import storage.TicketStorage;

/**
 * Читает имя и токен бота из файла .env и запускает телеграм-бота.
 */
public class Main {

    /**
     * Метод, создающий нового бота и получающий ник бота и его токен.
     * @param args аргументы командной строки (не используются)
     * @throws TelegramApiException если не удалось подключиться к Telegram
     */
    public static void main(String[] args) throws TelegramApiException {
        Dotenv dotenv = Dotenv.load();
        String botUsername = dotenv.get("BOT_NAME");
        String botToken = dotenv.get("BOT_TOKEN");
        Administrators administratorsIds = new Administrators(dotenv.get("OPERATOR_IDS"));
        TicketStorage storage = new TicketStorage();
        AIClient aiClient = new AIClient(dotenv.get("AI_API_KEY"));
        BotLogic botLogic = new BotLogic(storage, administratorsIds, aiClient);

        TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
        botsApi.registerBot(new TelegramBot(botUsername, botToken, botLogic));
    }
}