package bot.commands.operators;

import bot.Operators;
import bot.PatternMessages;
import bot.commands.BothStringCommand;
import exceptions.TopicException;
import topic.TopicHandler;

/**
 * Класс для изменения тем
 */
public class EditTopicCommand extends BothStringCommand {
    /**
     * Хэнлдер топиков
     */
    private final TopicHandler topicHandler;
    /**
     * Хэнлдер операторов
     */
    private final Operators operatorHandler;

    public EditTopicCommand(TopicHandler topicHandler, Operators operatorHandler) {
        this.topicHandler = topicHandler;
        this.operatorHandler = operatorHandler;
    }

    @Override
    public String name() {
        return "/edit_topic";
    }

    @Override
    public boolean isAllowed(long chatId) {
        return operatorHandler.isOperator(chatId);
    }

    @Override
    public String firstPrompt() {
        return PatternMessages.ASK_TOPIC;
    }

    @Override
    public String secondPrompt(String first) {
        return "Введите новое название для темы";
    }

    @Override
    public String execute(long chatId, String oldName, String newName) {
        try{
            topicHandler.changeTopic(oldName, newName);
        } catch (TopicException e) {
            return PatternMessages.NOT_A_TOPIC;
        }
        return PatternMessages.UPDATE_TOPIC;
    }
}