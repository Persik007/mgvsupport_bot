package bot.commands.users;

import bot.PatternMessages;
import bot.commands.LongArgumentCommand;
import storage.Ticket;
import storage.TicketStorage;

import java.util.Optional;

/**
 * Класс для команды - удаления обращенпия
 */
public class DeleteTicket extends LongArgumentCommand {
    /**
     * Хранилище
     */
    private final TicketStorage ticketStorage;

    public DeleteTicket(TicketStorage ticketStorage){
        this.ticketStorage = ticketStorage;
    }

    @Override
    public String prompt() {
        return PatternMessages.ASK_TICKET_NUMBER;
    }

    @Override
    public String execute(long chatId, long value) {
        Optional<Ticket> ticket = ticketStorage.getUserTicket(chatId, value);
        if (ticket.isEmpty()){
            return PatternMessages.NOT_FOUND.formatted(value);
        }
        ticketStorage.deleteUserTicket(chatId, value);
        return PatternMessages.DELETE_TICKET.formatted(value);;
    }

    @Override
    public String name() {
        return "/delete_ticket";
    }
}
