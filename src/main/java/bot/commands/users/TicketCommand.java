package bot.commands.users;

import bot.PatternMessages;
import bot.commands.LongArgumentCommand;
import storage.Ticket;
import storage.TicketStorage;

import java.util.Optional;

/**
 * Класс для команды - показать тикеты
 */
public class TicketCommand extends LongArgumentCommand {
    private final TicketStorage ticketStorage;
    public TicketCommand(TicketStorage ticketStorage){
        this.ticketStorage = ticketStorage;
    }
    @Override
    public String prompt() {
        return PatternMessages.ASK_TICKET_NUMBER;
    }

    @Override
    public String execute(long chatId, long value) {
        Optional<Ticket> resultTicket = ticketStorage.getUserTicket(chatId, value);
        if (resultTicket.isEmpty())
            return PatternMessages.NOT_FOUND.formatted(value);
        Ticket ticket = resultTicket.get();
        return ticket.format();
    }

    @Override
    public String name() {
        return "/ticket";
    }
}
