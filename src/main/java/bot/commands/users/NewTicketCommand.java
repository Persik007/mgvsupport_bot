package bot.commands.users;

import bot.DialogState;
import bot.PatternMessages;
import bot.UserSession;
import bot.commands.Command;
import exceptions.TopicException;
import storage.TicketStorage;
import topic.Topic;
import topic.TopicHandler;

import java.util.ArrayList;
import java.util.List;

/**
 * Класс для создания команды /new
 */
public class NewTicketCommand implements Command {
    /**
     * Дефолтная тема Другое
     */
    private static final String DEFAULT_TOPIC = "Другое";

    /**
     * Команда другое
     */
    private static final String CONTINUE = "continue";

    /**
     * Хранилище тикетов
     */
    private final TicketStorage storage;

    /**
     * Хэнлдер тем
     */
    private final TopicHandler topicHandler;

    public NewTicketCommand(TicketStorage storage, TopicHandler topicHandler) {
        this.storage = storage;
        this.topicHandler = topicHandler;
    }

    @Override
    public String name() {
        return "/new";
    }

    /** Шаг 0: показываем список тем */
    @Override
    public String start(long chatId, UserSession session) {
        session.setPendingCommand(name());
        session.setState(DialogState.WAITING_TOPIC);
        return PatternMessages.CHOOSE_TOPIC.formatted(numbered(orderedTopics()));
    }

    @Override
    public boolean isAllowed(long chatId) {
        return true;
    }

    /**
     * /continue принимаем как часть диалога только на шаге с решениями
     */
    public boolean acceptsCommand(UserSession session, String text) {
        return session.getState() == DialogState.WAITING_CONFIRMATION
                && CONTINUE.equals(text);
    }

    @Override
    public String handleInput(long chatId, UserSession session, String text) {
        return switch (session.getState()) {
            case WAITING_TOPIC -> receiveTopic(session, text);
            case WAITING_CONFIRMATION -> receiveContinue(session, text);
            case WAITING_DESCRIPTION -> receiveDescription(chatId, session, text);
            default -> {
                session.reset();
                yield PatternMessages.UNKNOWN_COMMAND;
            }
        };
    }

    /**
     * Шаг 1: пользователь выбрал номер темы
     */
    private String receiveTopic(UserSession session, String text) {
        List<String> topics = orderedTopics();

        int number;
        try {
            number = Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return PatternMessages.INVALID_NUMBER;
        }
        if (number < 1 || number > topics.size()) {
            return PatternMessages.INVALID_NUMBER;
        }
        String topic = topics.get(number - 1);

        List<String> solutions;
        try {
            solutions = topicHandler.getSolutions(topic);
            session.setDraftTopic(topicHandler.getTopic(topic));
        } catch (TopicException e) {
            session.reset();
            return PatternMessages.NOT_A_TOPIC;
        }
        if (solutions.isEmpty()) {
            session.setState(DialogState.WAITING_DESCRIPTION);
            return PatternMessages.START_NEW_DESCRIPTION;
        }
        session.setState(DialogState.WAITING_CONFIRMATION);
        return PatternMessages.SUGGEST_SOLUTIONS.formatted(numbered(solutions));
    }

    /**
     * Шаг 2: пользователь написал /continue
     */
    private String receiveContinue(UserSession session, String text) {
        if (CONTINUE.equals(text.trim())) {
            session.setState(DialogState.WAITING_DESCRIPTION);
            return PatternMessages.START_NEW_DESCRIPTION;
        }
        return PatternMessages.CONTINUE_REQUIRED;
    }

    /**
     * Шаг 3: пользователь описал проблему
     */
    private String receiveDescription(long chatId, UserSession session, String text) {
        String description = text.trim();
        if (description.isEmpty()) {
            return PatternMessages.INVALID_LINE;
        }
        return createTicket(chatId, session, session.getDraftTopic().getTitle(), description);
    }

    /**
     * Создание обращения и сброс диалога
     */
    private String createTicket(long chatId, UserSession session, String topicName, String description) {
        session.reset();
        Topic topic;
        try {
            topic = topicHandler.getTopic(topicName);
        } catch (TopicException e) {
            return PatternMessages.NOT_A_TOPIC;
        }
        long id = storage.addUserTicket(chatId, description, topic);
        return PatternMessages.CREATE_TICKET.formatted(id);
    }

    /**
     * Список тем, где «Другое» всегда последняя
     */
    private List<String> orderedTopics() {
        List<String> names = new ArrayList<>(topicHandler.getTitles());
        if (names.remove(DEFAULT_TOPIC)) {
            names.add(DEFAULT_TOPIC);
        }
        return names;
    }

    /**
     * Вывод в порядке
     * @param items
     * @return
     */
    private String numbered(List<String> items) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                sb.append("\n");
            }
            sb.append(i + 1).append(". ").append(items.get(i));
        }
        return sb.toString();
    }
}