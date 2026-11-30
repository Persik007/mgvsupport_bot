package storage;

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
     * Метод, возвращающий билет любого пользователя (нужен оператору)
     * @param ticketId айди билета
     * @return билет или null, если такого билета нет
     */
    public Ticket getTicket(long ticketId) {
        for (Map<Long, Ticket> userTickets : tickets.values()) {
            Ticket ticket = userTickets.get(ticketId);
            if (ticket != null) {
                return ticket;
            }
        }
        return null;
    }

    /**
     * Метод, возвращающий открытые билеты всех пользователей
     * @return лист открытых билетов по возрастанию номера
     */
    public List<Ticket> getOpenTickets() {
        List<Ticket> result = new ArrayList<>();
        for (Map<Long, Ticket> userTickets : tickets.values()) {
            for (Ticket ticket : userTickets.values()) {
                if (ticket.getStatus() == TicketStatus.OPEN) {
                    result.add(ticket);
                }
            }
        }
        result.sort((first, second) -> Long.compare(first.getId(), second.getId()));
        return result;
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
}
