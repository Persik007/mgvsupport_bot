package bot.commands.operators;

import bot.PatternMessages;
import bot.commands.StringArgumentCommand;
import bot.commands.users.DeleteTicket;
import storage.TicketStorage;
import topic.TopicHandler;

public class DeleteTopic extends StringArgumentCommand {

    private final TopicHandler topicHandler;

    private final TicketStorage ticketStorage;

    public DeleteTopic(TopicHandler topicHandler,
                       TicketStorage ticketStorage){
        this.topicHandler = topicHandler;
        this.ticketStorage = ticketStorage;
    }

    @Override
    public String prompt() {
        return PatternMessages.DELETE_TOPIC;
    }

    @Override
    public String execute(long chatId, String value) {

        return "";
    }

    @Override
    public String name() {
        return "";
    }
}
