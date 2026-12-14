package exceptions;

/**
 * Свой тип ошибки TicketException
 */
public class TicketException extends Exception{

    /**
     * Конструктор TicketException
     * @param message - сообщение
     */
    public TicketException(String message){
        super(message);
    }
}
