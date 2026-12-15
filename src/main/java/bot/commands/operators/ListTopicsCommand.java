package bot.commands.operators;

import bot.Operators;
import bot.PatternMessages;
import bot.UserSession;
import bot.commands.NoArgumentCommand;
import topic.TopicHandler;

/**
 * Класс, показывающий список тикетов
 */
public class ListTopicsCommand extends NoArgumentCommand {

    /**
     * Хэнлдер операторов
     */
    private final Operators operators;

    /**
     * Хэнлдер тем
     */
    private final TopicHandler topicHandler;


    public ListTopicsCommand(Operators operators,
                             TopicHandler topicHandler){
        this.operators = operators;
        this.topicHandler = topicHandler;
    }
    @Override
    public String execute(long chatId) {
        if (topicHandler.getTitles().isEmpty()) {
            return "Список тем пуст";
        }
        StringBuilder result = new StringBuilder("Доступные темы:");
        for (String title : topicHandler.getTitles()) {
            result.append("\n").append(title);
        }
        return result.toString();
    }

    @Override
    public String name() {
        return "/list_topics";
    }

    @Override
    public boolean isAllowed(long chatId) {
        return operators.isOperator(chatId);
    }

    @Override
    public String handleInput(long chatId, UserSession session, String text) {
        session.reset();
        return PatternMessages.UNKNOWN_COMMAND;
    }
}
