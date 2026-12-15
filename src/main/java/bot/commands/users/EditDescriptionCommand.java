package bot.commands.users;

import bot.PatternMessages;
import bot.commands.FirstLongThenString;
import storage.Ticket;
import storage.TicketStorage;

import java.util.Optional;

/**
 * Класс для изменения описания
 */
public class EditDescriptionCommand extends FirstLongThenString {
    /**
     * Хранилище
     */
    private final TicketStorage storage;

    public EditDescriptionCommand(TicketStorage storage) {
        this.storage = storage;
    }

    @Override
    public String name() {
        return "/edit_description_ticket";
    }

    @Override
    public boolean isAllowed(long chatId) {
        return true;
    }

    @Override
    public String firstPrompt() {
        return PatternMessages.ASK_TICKET_NUMBER;
    }

    @Override
    public String secondPrompt(long first) {
        return PatternMessages.START_NEW_DESCRIPTION.formatted(first);
    }

    @Override
    public String execute(long chatId, long first, String description) {
        int id = (int) first;
        Optional<Ticket> ticket = storage.getUserTicket(chatId, id);
        if (ticket.isEmpty()) {
            return PatternMessages.NOT_FOUND.formatted(id);
        }
        ticket.get().setDescription(description);
        return PatternMessages.UPDATE_DESCRIPTION.formatted(id);
    }
}