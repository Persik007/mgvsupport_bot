package bot.commands.operators;

import bot.PatternMessages;
import bot.UserSession;
import bot.commands.NoArgumentCommand;
import operators.Operator;
import operators.OperatorHandler;
import storage.Ticket;
import storage.TicketStorage;

import java.util.List;

public class OpenCommand extends NoArgumentCommand {
    /**
     * Хэндлер операторов
     */
    private final OperatorHandler operatorHandler;

    /**
     * Хранилище билетов
     */
    private final TicketStorage ticketStorage;

    public OpenCommand(OperatorHandler operatorHandler,
                       TicketStorage ticketStorage){
        this.operatorHandler = operatorHandler;
        this.ticketStorage = ticketStorage;
    }

    @Override
    public String execute(long chatId) {
        List<Ticket> tickets = ticketStorage.getOpenTickets();
        if (tickets.isEmpty()) {
            return PatternMessages.OPEN_EMPTY;
        }
        StringBuilder sb = new StringBuilder("Сейчас открыты заявки:");
        for (Ticket ticket : tickets) {
            sb.append("\n").append(ticket.format())
                    .append(" (пользователь ").append(ticket.getOwnerId()).append(")");
        }
        return sb.toString();
    }

    @Override
    public String name() {
        return "/open";
    }

    @Override
    public boolean isAllowed(long chatId) {
        return operatorHandler.isOperator(chatId);
    }

    @Override
    public String handleInput(long chatId, UserSession session, String text) {
        session.reset();
        return PatternMessages.UNKNOWN_COMMAND;
    }
}
