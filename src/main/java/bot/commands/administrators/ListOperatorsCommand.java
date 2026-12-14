package bot.commands.administrators;

import bot.Administrators;
import bot.PatternMessages;
import bot.UserSession;
import bot.commands.Command;
import bot.commands.LongArgumentCommand;
import bot.commands.NoArgumentCommand;
import exceptions.OperatorException;
import operators.Operator;
import operators.OperatorHandler;

import java.util.Set;

/**
 * Класс - команды для получения списка операторов
 */
public class ListOperatorsCommand extends NoArgumentCommand {
    /**
     * Хэндлер операторов
     */
    private final OperatorHandler operatorHandler;
    /**
     * Айди операторов
     */
    private final Administrators administratorsIds;

    public ListOperatorsCommand(OperatorHandler operatorHandler,
                                    Administrators administratorsIds){
        this.administratorsIds = administratorsIds;
        this.operatorHandler = operatorHandler;
    }

    @Override
    public String name() {
        return "/list_operators";
    }

    @Override
    public String execute(long chatId) {
        Set<Long> ids = operatorHandler.getIds();
        if (ids.isEmpty()) {
            return PatternMessages.NO_OPERATORS;
        }
        StringBuilder result = new StringBuilder();
        for (long id : ids) {
            result.append("\n").append(id);
        }
        return result.toString();
    }


    @Override
    public boolean isAllowed(long chatId) {
        return administratorsIds.IsAdministrator(chatId);
    }

    @Override
    public String handleInput(long chatId, UserSession session, String text) {
        session.reset();
        return PatternMessages.UNKNOWN_COMMAND;
    }
}