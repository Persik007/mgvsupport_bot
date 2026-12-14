package storage;

import bot.PatternMessages;
import exceptions.TicketException;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;


/**
 * Класс, реализующий хранение тикетов
 */
public class TicketStorage {

    /**
     * Хранение тикетов(слоаврь словарей)
     * chatId -> (номер тикета -> содержание тикета)
     */
    private final Map<Long, Map<Long, Ticket>> tickets;

    /**
     * Отвечает за просчитывание ID
     */
    private final AtomicLong counter = new AtomicLong(0);

    /**
     * Конструктор хранилища
     */
    public TicketStorage(){
        this.tickets = new HashMap<>();
    }

    /**
     * Метод, возвращающий все билеты пользователя
     * @param chatId айди чата пользователя
     * @return лист билетов
     */
    public Collection<Ticket> getAllUserTickets(Long chatId){
         return tickets.getOrDefault(chatId, Map.of()).values();
    }

    /**
     * Метод, возвращающий билет пользователя
     * @param chatId айди чата пользователя
     * @param ticketId айди билета
     * @return билет или null, если такого билета нет
     */
    public Optional<Ticket> getUserTicket(long chatId, long ticketId) {
        return Optional.ofNullable(tickets.getOrDefault(chatId, Map.of()).get(ticketId));
    }

    /**
     * Метод, удаляющий тикет по айди
     * @param chatId айди чата пользователя,
     * @param ticketId айди билета
     */
    public void deleteUserTicket(long chatId, long ticketId){
        Map<Long, Ticket> chatTickets = tickets.get(chatId);
        if (chatTickets != null)
            chatTickets.remove(ticketId);
    }

    /**
     * Метод, создающий новый тикет пользователя
     * @param chatId айди чата пользователя,
     * @param description описание тикета,
     * @return номер созданного тикета
     */
    public long addUserTicket(long chatId, String description){
        long ticketId = counter.addAndGet(1);
        Ticket ticket = new Ticket(ticketId, chatId, description);
        tickets.computeIfAbsent(chatId, k -> new HashMap<>()).put(ticketId, ticket);
        return ticketId;
    }

    /**
     * Метод, который ищет тикеты, которые еще не были взяты в работу
     * @return список таких тикетов
     */
    public List<Ticket> getOpenTickets(){
        List<Ticket> openTickets = new ArrayList<>();
        for(Long chatId : tickets.keySet()){
            for(Long ticketId : tickets.get(chatId).keySet()){
                Ticket ticket = tickets.get(chatId).get(ticketId);
                if (ticket.getStatus() == TicketStatus.OPEN){
                    openTickets.add(ticket);
                }
            }
        }
        return openTickets;
    }

    /**
     * Метод, который ищет тикет по его айди
     * @param id - айди тикета
     * @return список таких тикетов
     */
    public Optional<Ticket> getTicket(long id) {
        for (Map<Long, Ticket> userTickets : tickets.values()) {
            Ticket ticket = userTickets.get(id);
            if (ticket != null) {
                return Optional.of(ticket);
            }
        }
        return Optional.empty();
    }

    /**
     * Метод, который показывает последний созданный номер тикета
     * @return список таких тикетов
     */
    public long getLastCreatedNumber() {
        return counter.get();
    }

    /**
     * Метод для валидации тикета
     * @param command команда, которую выбрали
     * @throws TicketException если неправильно указан номер
     */
    public Integer validateTicketNumber(String argument, String command) throws TicketException {
        if (argument.isEmpty()){
            throw new TicketException(PatternMessages.USAGE_HINT.formatted(command));
        }
        Optional<Integer> result = parseId(argument);
        if (result.isEmpty()){
            throw new TicketException(PatternMessages.INVALID_NUMBER);
        }
        return result.get();
    }

    /**
     * Метод, превращающий текст в номер тикета.
     * @param argument текст после команды
     * @return номер тикета или null, если это не натуральное число
     */
    public Optional<Integer> parseId(String argument) {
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
