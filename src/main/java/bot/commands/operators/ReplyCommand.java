package bot.commands.operators;

import bot.DialogState;
import bot.Notifier;
import bot.PatternMessages;
import bot.commands.LongArgumentCommand;
import operators.OperatorHandler;
import storage.Ticket;
import storage.TicketStatus;
import storage.TicketStorage;

import java.util.Optional;

public class ReplyCommand extends LongArgumentCommand {

    /**
     * Хранилище
     */
    private final TicketStorage ticketStorage;

    /**
     * Оповещатель
     */
    private final Notifier notifier;

    /**
     * Хэндлер операторов
     */
    private final OperatorHandler operatorHandler;

    public ReplyCommand(OperatorHandler operatorHandler,
                        TicketStorage ticketStorage,
                        Notifier notifier){
        this.notifier = notifier;
        this.ticketStorage = ticketStorage;
        this.operatorHandler = operatorHandler;
    }
    @Override
    public String prompt() {
        return "";
    }

    @Override
    public String execute(long chatId, long value) {
        if (value <= 0 || value > Integer.MAX_VALUE) {
            return PatternMessages.INVALID_NUMBER;
        }
        int id = (int) value;
        Optional<Ticket> resultTicket = ticketStorage.getTicket(id);
        if (resultTicket.isEmpty()){
            return PatternMessages.NO_AVAILABLE;
        }
        Ticket ticket = resultTicket.get();
        if (ticket.getStatus() != TicketStatus.IN_PROGRESS){
            return PatternMessages.NOT_IN_WORK.formatted(id);
        }
        notifier.notifyOwner(chatId, ticket, PatternMessages.REPLY_OPERATOR_FOR_USER.formatted(id, text));
        return PatternMessages.REPLY_OPERATOR.formatted(id);
    }

    @Override
    public String name() {
        return "/reply";
    }

    @Override
    public boolean isAllowed(long chatId) {
        return operatorHandler.isOperator(chatId);
    }
}
