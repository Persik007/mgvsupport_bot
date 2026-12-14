package bot.commands;

import bot.PatternMessages;
import bot.UserSession;

/**
 * Интерфейс для реализации команды
 */
public interface Command {
    /**
     * Имя команды
     * @return название команды
     */
    String name();

    /**
     * Вызывается, когда пользователь сам написал команду
     * @param chatId - чат пользователя
     * @param session - сессия с пользователем
     */
    String start(long chatId, UserSession session);

    /**
     * Вызывается, когда пользователь сам написал команду
     * @param chatId - чат пользователя
     * @param session - сессия с пользователем
     */
    default String handleInput(long chatId, UserSession session){
        session.reset();
        return PatternMessages.UNKNOWN_COMMAND;
    }
}
