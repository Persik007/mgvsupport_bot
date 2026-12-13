package storage;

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
     * Описание тикета
     */
    private String description;

    /**
     * Конструктор тикета
     * @param id айди билет
     * @param description описание проблемы билета
     */
    public Ticket(long id, String description){
        this.id = id;
        this.description = description;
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
        return "№" + this.id + " " + this.description;
    }

    /**
     * Возвращает айди билета
     * @return айди
     */
    public long getId(){
        return this.id;
    }

    /**
     * Возвращает айди билета
     * @return айди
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
}
