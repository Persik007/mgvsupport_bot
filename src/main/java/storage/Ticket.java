package storage;

import exceptions.TicketException;
import topic.Topic;

import java.sql.Time;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/**
 * Класс, реализующий тикеты для пользователя
 */
public class Ticket {
    /**
     * ID тикета
     */
    private final long id;

    /**
     * Айди чата пользователя, который создал тикет
     */
    private final long ownerId;

    /**
     * Описание тикета
     */
    private String description;

    /**
     * Тема тикета
     */
    private Topic topic;

    /**
     * Статус тикета
     */
    private TicketStatus status = TicketStatus.OPEN;

    /**
     * Время открытия тикета
     */
    private Instant startingTime;

    /**
     * Время закрытия тикета
     */
    private Instant closingTime;

    /**
     * Конструктор тикета
     * @param id айди билета
     * @param ownerId айди чата автора билета
     * @param description описание проблемы билета
     */
    public Ticket(long id, long ownerId, String description, Topic topic){
        this.id = id;
        this.ownerId = ownerId;
        this.description = description;
        this.topic = topic;
    }

    @Override
    public boolean equals(Object obj){
        if (this == obj){
            return true;
        }
        if (obj == null || obj.getClass() != this.getClass()){
            return false;
        }
        Ticket ticket = (Ticket) obj;
        return ticket.getId() == this.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /**
     * Строковое представление класса Ticket
     * @return строковое представление
     */
    public String format(){
        return "№" + id + "\n"
                + "Тема: " + topic.getTitle() + "\n"
                + "Описание: " + description + "\n"
                + "Статус:" + status.getStatus();
    }

    /**
     * Возвращает айди билета
     * @return айди
     */
    public long getId(){
        return this.id;
    }

    /**
     * Возвращает айди чата автора билета
     * @return айди чата автора
     */
    public long getOwnerId(){
        return this.ownerId;
    }

    /**
     * Возвращает описание билета
     * @return описание
     */
    public String getDescription(){
        return this.description;
    }

    /**
     * меняет описание
     * @param description описание тикета
     */
    public void setDescription(String description){
        this.description = description;
    }

    /**
     * Возвращает статус билета
     * @return статус
     */
    public TicketStatus getStatus(){
        return this.status;
    }

    /**
     * меняет статус
     * @param status новый статус тикета
     */
    public void changeStatus(TicketStatus status){
        this.status = status;
    }

    /**
     * Возвращает тему тикета
     * @return тема
     */
    public Topic getTopic(){
        return this.topic;
    }

    /**
     * меняет тему тикета
     */
    public void changeTopic(Topic topic){
        this.topic = topic;
    }

    /**
     * Время взятия тикета
     */
    public void startTicket(){
        this.startingTime = Instant.now();
    }

    /**
     * Время закрытия тикета
     */
    public void closeTicket(){
        this.closingTime = Instant.now();
    }

    /**
     * Возвращает, какое время было потрачено на закрытие
     */
    public Duration takeTime() {
        if (this.closingTime == null || this.startingTime == null){
            return Duration.ZERO;
        }
        return Duration.between(closingTime, startingTime);
    }
}
