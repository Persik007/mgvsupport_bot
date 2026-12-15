package bot.commands.operators;

import bot.Operators;
import bot.PatternMessages;
import bot.commands.StringArgumentCommand;
import exceptions.TopicException;
import storage.TicketStorage;
import topic.TopicHandler;

/**
 * Класс для команды добавления темы
 */
public class AddTopic extends StringArgumentCommand {
    /**
     * Хэнлдер топиков
     */
    private final TopicHandler topicHandler;
    /**
     * Хранилище тикетов
     */
    private final TicketStorage ticketStorage;

    /**
     * Хэнлдер операторов
     */
    private final Operators operatorHandler;


    public AddTopic(TopicHandler topicHandler,
                       TicketStorage ticketStorage,
                    Operators operatorHandler){
        this.topicHandler = topicHandler;
        this.ticketStorage = ticketStorage;
        this.operatorHandler = operatorHandler;
    }

    @Override
    public String prompt() {
        return PatternMessages.ADD_TOPIC;
    }

    @Override
    public String execute(long chatId, String value) {
        try{
            topicHandler.createTopic(value);
            ticketStorage.change(value);
            return PatternMessages.ADDED_TOPIC;
        } catch (TopicException e){
            return PatternMessages.ALREADY_TOPIC;
        }
    }

    @Override
    public boolean isAllowed(long chatId){
        return operatorHandler.isOperator(chatId);
    }

    @Override
    public String name() {
        return "/add_topic";
    }
}
