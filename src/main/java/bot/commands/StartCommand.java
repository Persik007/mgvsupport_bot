package bot.commands;

import bot.Operators;
import bot.PatternMessages;
import bot.UserSession;

/**
 * Команда для начала
 */
public class StartCommand extends NoArgumentCommand{
    private final Operators operators;
    /**
     * Сообщение помощи.
     */
    private static final String HELP_MESSAGE = """
            Команды:
            /new — создать обращение
            /list — мои обращения
            /ticket — показать обращение с номером N
            /edit_description_ticket — изменить описание обращения с номером N
            /edit_topic_ticket — изменить тему обращения с номером N
            /delete — удалить обращение с номером N
            N — номер обращения (натуральное число)
            """;

    /**
     * Сообщение помощи оператору
     */
    private static final String HELP_OPERATORS_MESSAGE = """
            Команды:
            /open — видеть все созданные обращение
            /take — взять в работу обращение с номером N
            /reply — ответить пользователю с обращением с номером N
            /close — закрыть обращение с номером N
            /list_topics - список всех доступных тем
            /add_topic - создание новой темы
            /delete_topic - удаление темы
            /edit_topic - изменение темы
            /add_solutions - добавление нового решения
            N — номер обращения (натуральное число)
            """;

    public StartCommand(Operators operators){
        this.operators = operators;
    }

    @Override
    public String execute(long chatId) {
        return operators.isOperator(chatId) ? HELP_OPERATORS_MESSAGE : HELP_MESSAGE;
    }

    @Override
    public String name() {
        return "/start";
    }

    @Override
    public boolean isAllowed(long chatId) {
        return true;
    }

    @Override
    public String handleInput(long chatId, UserSession session, String text) {
        return PatternMessages.UNKNOWN_COMMAND;
    }
}
