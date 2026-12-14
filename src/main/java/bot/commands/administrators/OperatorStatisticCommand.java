package bot.commands.administrators;

import bot.Administrators;
import bot.PatternMessages;
import bot.commands.LongArgumentCommand;
import exceptions.OperatorException;
import operators.Operator;
import operators.OperatorHandler;

/**
 * Класс - команды для получения статистики оператора
 */
public class OperatorStatisticCommand extends LongArgumentCommand {
    /**
     * Хэндлер операторов
     */
    private final OperatorHandler operatorHandler;
    /**
     * Айди операторов
     */
    private final Administrators administratorsIds;

    public OperatorStatisticCommand(OperatorHandler operatorHandler,
                                 Administrators administratorsIds){
        this.administratorsIds = administratorsIds;
        this.operatorHandler = operatorHandler;
    }

    @Override
    public String name() {
        return "/operator_statistic";
    }

    @Override
    public boolean isAllowed(long chatId) {
        return administratorsIds.IsAdministrator(chatId);
    }

    @Override
    public String prompt() {
        return PatternMessages.STATISTIC;
    }

    @Override
    public String execute(long chatId, long operatorId) {
        Operator result;
        try{
            result = operatorHandler.getOperator(operatorId);
        }
        catch (OperatorException e){
            return PatternMessages.ALREADY_NOT_OPERATOR.formatted(operatorId);
        }
        return result.printStatistic();
    }
}