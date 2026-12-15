package bot.commands.users;

import bot.PatternMessages;
import bot.commands.FirstLongThenString;
import exceptions.TopicException;
import storage.Ticket;
import storage.TicketStorage;
import topic.Topic;
import topic.TopicHandler;

import java.util.Optional;

/**
 * Класс для изменения темы тикета
 */
public class EditTopicTicketCommand extends FirstLongThenString {
    /**
     * Хранилище
     */
    private final TicketStorage storage;

    /**
     * Хэнлдер тем
     */
    private final TopicHandler topicHandler;

    public EditTopicTicketCommand(TicketStorage storage,
                                  TopicHandler topicHandler) {
        this.storage = storage;
        this.topicHandler = topicHandler;
    }

    @Override
    public String name() {
        return "/edit_topic_ticket";
    }

    @Override
    public boolean isAllowed(long chatId) {
        return true;
    }

    @Override
    public String firstPrompt() {
        return PatternMessages.ASK_TICKET_NUMBER;
    }

    @Override
    public String secondPrompt(long first) {
        return PatternMessages.START_NEW_TOPIC.formatted(first);
    }

    @Override
    public String execute(long chatId, long first, String second) {
        int id = (int) first;
        Optional<Ticket> ticket = storage.getUserTicket(chatId, id);
        if (ticket.isEmpty()) {
            return PatternMessages.NOT_FOUND.formatted(id);
        }
        Topic topic;
        try{
            topic = topicHandler.getTopic(second);
        } catch (TopicException e) {
            return PatternMessages.NOT_A_TOPIC;
        }
        ticket.get().changeTopic(topic);
        return PatternMessages.UPDATE_DESCRIPTION;
    }
}