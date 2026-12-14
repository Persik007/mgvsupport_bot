package bot.commands;

import bot.DialogState;
import bot.PatternMessages;
import bot.UserSession;

/**
 * Абстрактный класс, где будет потом использоваться Long
 */
public abstract class LongArgumentCommand implements Command{

    /**
     * Вопрос, который бот задаёт после команды
     * */
    public abstract String prompt();

    /**
     * Что делать с введённым числом
     */
    public abstract String execute(long chatId, long value);

    @Override
    public String start(long chatId, UserSession session) {
        session.setPendingCommand(name());
        session.setState(DialogState.WAITING_LONG_ARGUMENT);
        return prompt();
    }

    @Override
    public boolean isAllowed(long chatId) {
        return true;
    }

    @Override
    public String handleInput(long chatId, UserSession session, String text) {
        session.reset();
        long value;
        try {
            value = Long.parseLong(text.trim());
        } catch (NumberFormatException e) {
            return PatternMessages.INVALID_NUMBER;
        }
        return execute(chatId, value);
    }
}
