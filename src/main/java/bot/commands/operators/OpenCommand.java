package bot.commands.operators;

import bot.Operators;
import bot.PatternMessages;
import bot.UserSession;
import bot.commands.NoArgumentCommand;
import storage.Ticket;
import storage.TicketStorage;
import topic.TopicHandler;

import java.util.List;

public class OpenCommand extends NoArgumentCommand {
    /**
     * Хэндлер операторов
     */
    private final Operators operatorHandler;

    /**
     * Хранилище билетов
     */
    private final TicketStorage ticketStorage;

    public OpenCommand(Operators operatorHandler,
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
