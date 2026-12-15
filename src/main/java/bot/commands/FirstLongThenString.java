package bot.commands;

import bot.DialogState;
import bot.PatternMessages;
import bot.UserSession;

public abstract class FirstLongThenString implements Command{
    /**
     * Первый вопрос
     */
    public abstract String firstPrompt();

    /**
     * Второй вопрос вопрос
     */
    public abstract String secondPrompt(long first);

    /**
     * Итоговое действие
     * @param first число с первого шага
     * @param second строка со второго шага, не пустая, без пробелов по краям
     */
    public abstract String execute(long chatId, long first, String second);

    @Override
    public String start(long chatId, UserSession session) {
        session.setPendingCommand(name());
        session.setState(DialogState.WAITING_LONG_ARGUMENT);
        return firstPrompt();
    }

    @Override
    public String handleInput(long chatId, UserSession session, String text) {
        return switch (session.getState()) {
            case WAITING_LONG_ARGUMENT -> receiveFirst(chatId, session, text);
            case WAITING_STRING_ARGUMENT -> receiveSecond(chatId, session, text);
            default -> {
                session.reset();
                yield PatternMessages.UNKNOWN_COMMAND;
            }
        };
    }

    /**
     * Получаем первый аргумент
     */
    private String receiveFirst(long chatId, UserSession session, String text) {
        long first;
        try {
            first = Long.parseLong(text.trim());
        } catch (NumberFormatException e) {
            session.reset();
            return PatternMessages.INVALID_NUMBER;
        }

        session.setFirstArgument(first);
        session.setState(DialogState.WAITING_STRING_ARGUMENT);
        return secondPrompt(first);
    }

    /**
     * Получаем второй аргумент
     */
    private String receiveSecond(long chatId, UserSession session, String text) {
        String second = text.trim();
        if (second.isEmpty()) {
            return PatternMessages.INVALID_LINE;
        }
        long first = session.getFirstArgument();
        session.reset();
        return execute(chatId, first, second);
    }
}
