package bot.commands.operators;

import bot.Operators;
import bot.commands.BothStringCommand;
import exceptions.TopicException;
import topic.TopicHandler;

/**
 * Команда для доба
 */
public class AddSolutionsCommand extends BothStringCommand {
    /**
     * Хэнлдер топиков
     */
    private final TopicHandler topicHandler;

    /**
     * Хэнлдер операторов
     */
    private final Operators operatorHandler;

    public AddSolutionsCommand(TopicHandler topicHandler, Operators operatorHandler) {
        this.topicHandler = topicHandler;
        this.operatorHandler = operatorHandler;
    }

    @Override
    public String name() {
        return "/add_solutions";
    }

    @Override
    public boolean isAllowed(long chatId) {
        return operatorHandler.isOperator(chatId);
    }

    @Override
    public String firstPrompt() {
        return "Введите название темы";
    }

    @Override
    public String secondPrompt(String first) {
        return "Введите решение темы";
    }

    @Override
    public String execute(long chatId, String title, String solution) {
        try{
            topicHandler.addSolution(title, solution);
        }
        catch (TopicException e){
            return "Такой темы нет";
        }
        return "Решение добавлено";
    }
}