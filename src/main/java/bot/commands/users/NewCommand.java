package bot.commands.users;

import ai.AIClient;
import bot.DialogState;
import bot.PatternMessages;
import bot.UserSession;
import bot.commands.Command;
import storage.TicketStorage;
import topic.TopicHandler;

import java.util.List;

public class NewCommand implements Command {
    private static final String DEFAULT_TOPIC = "Другое";
    private static final String CONTINUE = "/continue";
    private static final String STOP = "/stop";

    private final TicketStorage storage;
    private final TopicHandler topicHandler;
    private final AIClient aiClient;

    public NewTicketCommand(TicketStorage storage, TopicHandler topicHandler, AIClient aiClient) {
        this.storage = storage;
        this.topicHandler = topicHandler;
        this.aiClient = aiClient;
    }

    @Override
    public String name() {
        return "/new";
    }

    @Override
    public String start(long chatId, UserSession session) {
        session.setPendingCommand(name());
        session.setState(DialogState.WAITING_DESCRIPTION);
        return PatternMessages.START_TICKET;
    }

    @Override
    public boolean isAllowed(long chatId) {
        return true;
    }

    @Override
    public String handleInput(long chatId, UserSession session, String text) {
        return switch (session.getState()) {
            case WAITING_DESCRIPTION -> receiveDescription(chatId, session, text);
            case WAITING_CONFIRMATION -> receiveDecision(chatId, session, text);
            default -> {
                session.reset();
                yield PatternMessages.UNKNOWN_COMMAND;
            }
        };
    }

    private String receiveDescription(long chatId, UserSession session, String text) {
        String description = text.trim();
        if (description.isEmpty()) {
            return PatternMessages.EMPTY_TEXT;
        }

        String topic = detectTopic(description);
        List<String> solutions = topicHandler.getSolutions(topic);

        // готовых решений нет: сразу создаём обращение
        if (solutions.isEmpty()) {
            return createTicket(chatId, session, topic, description);
        }

        session.setFirstArgument(description);
        session.setDraftTopic(topic);
        session.setState(DialogState.WAITING_CONFIRMATION);
        return PatternMessages.SUGGEST_SOLUTIONS.formatted(topic, String.join("\n", solutions));
    }
}
