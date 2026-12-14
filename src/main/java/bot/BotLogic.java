package bot;

import java.util.List;
import java.util.Map;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import ai.AIClient;
import bot.commands.Command;
import exceptions.TicketException;
import operators.OperatorHandler;
import storage.Ticket;
import storage.TicketStorage;
import storage.TicketStatus;
import topic.TopicHandler;

/**
 * Класс, реализующий логику работы бота.
 * Получает сообщение от пользователя и возвращает ответ.
 */
public class BotLogic {
    /**
     * Сообщение помощи.
     */
    private static final String HELP_MESSAGE = """
            Команды:
            /new — создать обращение
            /list — мои обращения
            /ticket — показать обращение с номером N
            /edit_description_ticket — изменить описание обращения с номером N
            /edit_topic_ticket — изменить тему обращения с номером N
            /delete — удалить обращение с номером N
            N — номер обращения (натуральное число)
            """;

    /**
     * Сообщение помощи оператору
     */
    private static final String HELP_OPERATORS_MESSAGE = """
            Команды:
            /open — видеть все созданные обращение
            /take — взять в работу обращение с номером N
            /reply — ответить пользователю с обращением с номером N
            /close — закрыть обращение с номером N
            /list_topics - список всех доступных тем
            /add_topic - создание новой темы
            /delete_topic - удаление темы
            /edit_topic - изменение темы
            /add_solutions - добавление нового решения
            N — номер обращения (натуральное число)
            """;

    /**
     * Сообщение помощи оператору
     */
    private static final String HELP_ADMINISTRATORS_MESSAGE = """
            Команды:
            /appoint_new_operator — назначить нового оператора
            /delete_operator — убрать оператора
            /operator_statistic — просмотр статистики оператора
            /list_operators - выводит айди всех операторов
            /overall_statistic - просмотр общей статистики - сколько обращений было создано, сколько обращений было решено ИИ
            """;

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
    private final Administrators administratorsIds;

    /**
     * Класс, отвечающий за темы
     */
    private final TopicHandler topicHandler = new TopicHandler();

    /**
     * Класс, отвечающий за операторов
     */
    private final OperatorHandler operatorHandler = new OperatorHandler();

    /**
     * ИИ бот
     */
    private final AIClient aiClient;

    /**
     * Увещатель
     */
    private final Notifier notifier;

    /**
     * Список команд
     */
    private final Map<String, Command> commands = new HashMap<>();

    public BotLogic(TicketStorage storage, Administrators administratorsIds, AIClient aiClient) {
        this.aiClient = aiClient;
        this.storage = storage;
        this.administratorsIds = administratorsIds;
        this.notifier = new Notifier();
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