package storage;

import bot.PatternMessages;
import exceptions.TicketException;
import topic.Topic;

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
    public long addUserTicket(long chatId, String description, Topic topic){
        long ticketId = counter.addAndGet(1);
        Ticket ticket = new Ticket(ticketId, chatId, description, topic);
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
     * Метод, который заменяет тикеты, у которых удалили тему
     */
    public void change(String topicDescription){
        for(Long chatId : tickets.keySet()){
            for(Long ticketId : tickets.get(chatId).keySet()){
                Ticket ticket = tickets.get(chatId).get(ticketId);
                if (Objects.equals(ticket.getTopic().getTitle(), topicDescription)){
                    ticket.changeTopic(new Topic(1, "Другое"));
                }
            }
        }
    }
}
