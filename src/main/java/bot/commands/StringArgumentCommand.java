package bot.commands;

import bot.DialogState;
import bot.UserSession;

/**
 * Абстрактный класс, где будет потом использоваться String
 */
public abstract class StringArgumentCommand implements Command{
    /**
     * Вопрос, который бот задаёт после команды
     * */
    public abstract String prompt();

    /**
     * Что делать с введённым числом
     */
    public abstract String execute(long chatId, String value);

    @Override
    public String start(long chatId, UserSession session) {
        session.setPendingCommand(name());
        session.setState(DialogState.WAITING_STRING_ARGUMENT);
        return prompt();
    }

    @Override
    public boolean isAllowed(long chatId) {
        return true;
    }

    @Override
    public String handleInput(long chatId, UserSession session, String text) {
        session.reset();
        return execute(chatId, text);
    }
}
