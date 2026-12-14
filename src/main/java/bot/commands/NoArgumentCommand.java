package bot.commands;

import bot.UserSession;

/**
 * Абстрактный класс для реализации методов, где не требуется аргумент
 */
public abstract class NoArgumentCommand implements Command{
    /**
     * Что делать при вызове команды
     */
    public abstract String execute(long chatId);

    @Override
    public String start(long chatId, UserSession session) {
        return execute(chatId);
    }
}
