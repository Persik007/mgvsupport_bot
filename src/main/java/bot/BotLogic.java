package bot;

import java.util.List;
import java.util.Map;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import bot.commands.Command;
import bot.commands.HelpCommand;
import bot.commands.operators.*;
import bot.commands.users.*;
import storage.TicketStorage;
import topic.TopicHandler;

/**
 * Класс, реализующий логику работы бота.
 * Получает сообщение от пользователя и возвращает ответ.
 */
public class BotLogic {
    /**
     * Хранилище TicketStorage
     */
    private final TicketStorage storage;

    /**
     * Словарь сессий с пользователями
     */
    private final Map<Long, UserSession> sessions = new ConcurrentHashMap<>();

    /**
     * Список администраторов
     */
    private final Operators administratorsIds;

    /**
     * Класс, отвечающий за темы
     */
    private final TopicHandler topicHandler = new TopicHandler();

    /**
     * Увещатель
     */
    private final Notifier notifier;

    /**
     * Список команд
     */
    private final Map<String, Command> commands = new HashMap<>();

    public BotLogic(TicketStorage storage, Operators administratorsIds) {
        this.storage = storage;
        this.administratorsIds = administratorsIds;
        this.notifier = new Notifier();

        registerCommands();
    }

    /**
     * Метод, возвращающий ответ.
     * @param chatId айди чата
     * @param message сообщение от пользователя
     * @return ответ бота
     */
    public String getAnswer(long chatId, String message) {
        String text = message.trim();
        UserSession session = getSession(chatId);
        if (text.startsWith("/")) {
            return handleCommand(chatId, session, text);
        }
        return handleText(chatId, session, text);
    }

    /**
     * Метод, возвращающий сессию с пользователем (создаёт её, если сессии ещё нет).
     * @param chatId айди чата
     * @return сессия с пользователем
     */
    private UserSession getSession(long chatId) {
        UserSession session = sessions.get(chatId);
        if (session == null) {
            session = new UserSession();
            sessions.put(chatId, session);
        }
        return session;
    }

    /**
     * Регистрирует все команды бота.
     */
    private void registerCommands() {
        register(new NewTicketCommand(storage, topicHandler));
        register(new ListCommand(storage));
        register(new TicketCommand(storage));
        register(new EditDescriptionCommand(storage));
        register(new EditTopicTicketCommand(storage, topicHandler));
        register(new DeleteTicket(storage));

        register(new OpenCommand(administratorsIds, storage));
        register(new TakeCommand(storage, notifier, administratorsIds));
        register(new ReplyCommand(administratorsIds, storage, notifier));
        register(new CloseCommand(storage, notifier, administratorsIds));
        register(new AddTopic(topicHandler, storage, administratorsIds));
        register(new DeleteTopic(topicHandler, storage, administratorsIds));
        register(new EditTopicCommand(topicHandler, administratorsIds));
        register(new AddSolutionsCommand(topicHandler, administratorsIds));
        register(new ListTopicsCommand(administratorsIds, topicHandler));
        register(new HelpCommand(administratorsIds));
    }

    /**
     * Регистрация комманд
     * @param command
     */
    private void register(Command command) {
        commands.put(command.name(), command);
    }

    /**
     * Метод, который решает порядок действий в зависимости от команды
     * @param chatId
     * @param session
     * @param text
     * @return
     */
    private String handleCommand(long chatId, UserSession session, String text) {
        session.reset();
        Command command = commands.get(text.trim());
        if (command == null) {
            return PatternMessages.UNKNOWN_COMMAND;
        }
        if (!command.isAllowed(chatId)) {
            return PatternMessages.COMMAND_UNAVAILABLE;
        }
        return command.start(chatId, session);
    }

    /**
     * Метод решающий, что делать с текстом
     */

    private String handleText(long chatId, UserSession session, String text) {
        String pending = session.getPendingCommand();
        if (pending == null) {
            return PatternMessages.START_BOT;
        }
        return commands.get(pending).handleInput(chatId, session, text);
    }

    /**
     * Метод, чтобы разобрать список исходящих сообщений
     * @return список сообщений
     */
    public List<BotMessage> takeOutgoingMessages() {
        return notifier.takeAll();
    }



}