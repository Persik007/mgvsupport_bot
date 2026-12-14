package bot.commands.users;

import bot.PatternMessages;
import bot.UserSession;
import bot.commands.NoArgumentCommand;
import storage.Ticket;
import storage.TicketStorage;

import java.util.Collection;
import java.util.List;

/**
 * Класс для команды перечисления тикетов
 */
public class ListCommand extends NoArgumentCommand {
    /**
     * Хранилище тикетов
     */
    private final TicketStorage ticketStorage;

    public ListCommand(TicketStorage ticketStorage){
        this.ticketStorage = ticketStorage;
    }

    @Override
    public String execute(long chatId) {
        Collection<Ticket> tickets = ticketStorage.getAllUserTickets(chatId);
        if (tickets.isEmpty()) {
            return PatternMessages.NO_TICKETS;
        }
        StringBuilder result = new StringBuilder("Ваши обращения:");
        for (Ticket ticket : tickets) {
            result.append("\n").append(ticket.format());
        }
        return result.toString();
    }

    @Override
    public String name() {
        return "/list";
    }

    @Override
    public boolean isAllowed(long chatId) {
        return true;
    }

    @Override
    public String handleInput(long chatId, UserSession session, String text) {
        session.reset();
        return PatternMessages.UNKNOWN_COMMAND;
    }
}
