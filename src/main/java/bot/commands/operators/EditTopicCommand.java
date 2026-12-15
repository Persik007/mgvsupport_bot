package bot.commands.operators;

import bot.Operators;
import bot.commands.BothStringCommand;
import exceptions.TopicException;
import topic.TopicHandler;

public class EditTopicCommand extends BothStringCommand {
    private final TopicHandler topicHandler;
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
        return "Введите название темы";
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
            return "Такой темы нет";
        }
        return "Тема обновлена";
    }
}