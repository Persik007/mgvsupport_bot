package bot.commands.operators;

import bot.Notifier;
import bot.Operators;
import bot.PatternMessages;
import bot.commands.FirstLongThenString;
import storage.Ticket;
import storage.TicketStatus;
import storage.TicketStorage;

import java.util.Optional;

/**
 * Класс для команды ответить
 */
public class ReplyCommand extends FirstLongThenString {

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

    public ReplyCommand(Operators operatorHandler,
                        TicketStorage ticketStorage,
                        Notifier notifier){
        this.notifier = notifier;
        this.ticketStorage = ticketStorage;
        this.operatorHandler = operatorHandler;
    }


    @Override
    public String name() {
        return "/reply";
    }

    @Override
    public boolean isAllowed(long chatId) {
        return operatorHandler.isOperator(chatId);
    }

    @Override
    public String firstPrompt() {
        return PatternMessages.ASK_TICKET_NUMBER;
    }

    @Override
    public String secondPrompt(long first) {
        Optional<Ticket> resultTicket = ticketStorage.getTicket(first);
        if (resultTicket.isEmpty()){
            return PatternMessages.NO_AVAILABLE;
        }
        Ticket ticket = resultTicket.get();
        if (ticket.getStatus() != TicketStatus.IN_PROGRESS)
            return PatternMessages.NOT_IN_WORK.formatted(first);
        return "Введите решение";
    }

    @Override
    public String execute(long chatId, long first, String second) {
        Optional<Ticket> resultTicket = ticketStorage.getTicket(first);
        if (resultTicket.isEmpty()){
            return PatternMessages.NO_AVAILABLE;
        }
        Ticket ticket = resultTicket.get();
        if (ticket.getStatus() != TicketStatus.IN_PROGRESS){
            return PatternMessages.NOT_IN_WORK.formatted(first);
        }
        notifier.notifyOwner(chatId, ticket, PatternMessages.REPLY_OPERATOR_FOR_USER.formatted(first, second));
        return PatternMessages.REPLY_OPERATOR.formatted(first);
    }
}
