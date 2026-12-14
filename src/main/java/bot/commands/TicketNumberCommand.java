package bot.commands;

import bot.DialogState;
import bot.Notifier;
import bot.PatternMessages;
import bot.UserSession;
import storage.Ticket;
import storage.TicketStorage;

import java.util.Optional;

/**
 * Абстрактный класс для реализации комманд связанных с номером
 */
public abstract class TicketNumberCommand implements Command {
    /**
     * Хранилище
     */
    private final TicketStorage storage;

    /**
     * Оповещатель
     */
    private final Notifier notifier;

    /**
     * Конструктор класса
     * @param storage
     * @param notifier
     */
    private TicketNumberCommand(TicketStorage storage, Notifier notifier) {
        this.storage = storage;
        this.notifier = notifier;
    }

    /**
     * Проверка доступности комманды
     * @param chatId
     */
    private boolean isAllowed(long chatId) {
        return true;
    }

    /**
     * Поиск тикета
     * @param chatId
     * @param id
     */
    abstract Optional<Ticket> findTicket(long chatId, long id);

    /**
     * Выполнение действий с тикетом
     * @param chatId
     * @param ticket
     */
    abstract String execute(long chatId, Ticket ticket);

    private String notFoundMessage(int id) {
        return PatternMessages.NOT_FOUND.formatted(id);
    }

    @Override
    public String start(long chatId, UserSession session) {
        if (!isAllowed(chatId)) {
            return PatternMessages.COMMAND_UNAVAILABLE;
        }
        session.setPendingCommand(name());
        session.setState(DialogState.WAITING_LONG_ARGUMENT);
        return PatternMessages.ASK_TICKET_NUMBER;
    }

    @Override
    public String handleInput(long chatId, UserSession session, String text) {
        session.reset();
        Optional<Integer> id = parseId(text);
        if (id.isEmpty()) {
            return PatternMessages.INVALID_NUMBER;
        }
        Optional<Ticket> ticket = findTicket(chatId, id.get());
        if (ticket.isEmpty()) {
            return notFoundMessage(id.get());
        }
        return execute(chatId, ticket.get());
    }

    /**
     * Метод, превращающий текст в номер тикета.
     * @param argument текст после команды
     * @return номер тикета или null, если это не натуральное число
     */
    private Optional<Integer> parseId(String argument) {
        try {
            int id = Integer.parseInt(argument);
            if (id <= 0) {
                return Optional.empty();
            }
            return Optional.of(id);
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
}
