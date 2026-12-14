package bot.commands.administrators;

import bot.Administrators;
import bot.PatternMessages;
import bot.commands.LongArgumentCommand;
import operators.OperatorHandler;

/**
 * Класс - команды для назначения нового оператора
 */
public class AppointCommand extends LongArgumentCommand {
    /**
     * Хэндлер операторов
     */
    private final OperatorHandler operatorHandler;
    /**
     * Айди операторов
     */
    private final Administrators administratorsIds;

    public AppointCommand(OperatorHandler operatorHandler,
                          Administrators administratorsIds){
        this.administratorsIds = administratorsIds;
        this.operatorHandler = operatorHandler;
    }

    @Override
    public String name() {
        return "/appoint_new_operator";
    }

    @Override
    public boolean isAllowed(long chatId) {
        return administratorsIds.IsAdministrator(chatId);
    }

    @Override
    public String prompt() {
        return PatternMessages.APPOINT_OPERATOR;
    }

    @Override
    public String execute(long chatId, long operatorId) {
        if (operatorHandler.isOperator(operatorId)) {
            return PatternMessages.ALREADY_OPERATOR.formatted(operatorId);
        }
        operatorHandler.addOperator(operatorId);
        return PatternMessages.APPOINTED_OPERATOR.formatted(operatorId);
    }
}
