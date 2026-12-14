package bot.commands;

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
     * Проверка доступности комманды
     * @param chatId
     */
     boolean isAllowed(long chatId);

    /**
     * Вызывается, когда пользователь сам написал команду
     * @param chatId - чат пользователя
     * @param session - сессия с пользователем
     */
    String handleInput(long chatId, UserSession session, String text);
}
