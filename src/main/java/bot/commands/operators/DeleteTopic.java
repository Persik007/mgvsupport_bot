package bot.commands.operators;

import bot.Operators;
import bot.PatternMessages;
import bot.commands.StringArgumentCommand;
import storage.TicketStorage;
import topic.TopicHandler;

import java.util.Objects;

/**
 * Класс для команды удаления
 */
public class DeleteTopic extends StringArgumentCommand {

    private final TopicHandler topicHandler;

    private final TicketStorage ticketStorage;

    private final Operators operatorHandler;


    public DeleteTopic(TopicHandler topicHandler,
                       TicketStorage ticketStorage,
                       Operators operatorHandler){
        this.topicHandler = topicHandler;
        this.ticketStorage = ticketStorage;
        this.operatorHandler = operatorHandler;
    }

    @Override
    public String prompt() {
        return PatternMessages.DELETE_TOPIC;
    }

    @Override
    public String execute(long chatId, String value) {
        if (Objects.equals(value, "Другое")){
            return PatternMessages.FORBIDDEN_TOPIC;
        }
        boolean result = topicHandler.deleteTopic(value);
        ticketStorage.change(value);
        if (result){
            return PatternMessages.DELETETTED_TOPIC;
        }
        return PatternMessages.NOT_A_TOPIC;
    }

    @Override
    public boolean isAllowed(long chatId){
        return operatorHandler.isOperator(chatId);
    }
    @Override
    public String name() {
        return "/delete_topic";
    }
}
