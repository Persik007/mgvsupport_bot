package bot.commands.administrators;

import bot.Administrators;
import bot.PatternMessages;
import bot.commands.LongArgumentCommand;
import operators.OperatorHandler;

/**
 * Класс - команды для назначения нового оператора
 */
public class DeleteOperatorCommand extends LongArgumentCommand {
    /**
     * Хэндлер операторов
     */
    private final OperatorHandler operatorHandler;
    /**
     * Айди операторов
     */
    private final Administrators administratorsIds;

    public DeleteOperatorCommand(OperatorHandler operatorHandler,
                          Administrators administratorsIds){
        this.administratorsIds = administratorsIds;
        this.operatorHandler = operatorHandler;
    }

    @Override
    public String name() {
        return "/delete_operator";
    }

    @Override
    public boolean isAllowed(long chatId) {
        return administratorsIds.IsAdministrator(chatId);
    }

    @Override
    public String prompt() {
        return PatternMessages.DELETE_OPERATOR;
    }

    @Override
    public String execute(long chatId, long operatorId) {
        boolean result = operatorHandler.removeOperator(operatorId);
        if (result)
            return PatternMessages.DELETED_OPERATOR.formatted(operatorId);
        return PatternMessages.ALREADY_NOT_OPERATOR.formatted(operatorId);
    }
}