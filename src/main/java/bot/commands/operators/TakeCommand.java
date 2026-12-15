package bot.commands.operators;

import bot.Notifier;
import bot.Operators;
import bot.PatternMessages;
import bot.commands.LongArgumentCommand;
import storage.Ticket;
import storage.TicketStatus;
import storage.TicketStorage;

import java.util.Optional;

/**
 * Класс для команды - взять тикет
 */
public class TakeCommand extends LongArgumentCommand {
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
    private final Operators operatorHandler;


    public TakeCommand(TicketStorage ticketStorage,
                       Notifier notifier,
                       Operators operatorHandler){
        this.notifier = notifier;
        this.ticketStorage = ticketStorage;
        this.operatorHandler = operatorHandler;
    }

    @Override
    public String prompt() {
        return PatternMessages.ASK_TICKET_NUMBER;
    }

    @Override
    public boolean isAllowed(long chatId) {
        return operatorHandler.isOperator(chatId);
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
        if (ticket.getStatus() != TicketStatus.OPEN)
            return PatternMessages.IN_PROGRESS.formatted(id);
        ticket.changeStatus(TicketStatus.IN_PROGRESS);
        ticket.startTicket();
        notifier.notifyOwner(chatId, ticket, PatternMessages.TAKE_IN_WORK_FOR_USER.formatted(id));
        return PatternMessages.TAKE_IN_WORK.formatted(id);
    }

    @Override
    public String name() {
        return "/take";
    }
}
