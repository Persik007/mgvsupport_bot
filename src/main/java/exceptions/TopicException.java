package exceptions;

/**
 * Ошибка для темы
 */
public class TopicException extends Exception {

    /**
     * Конструктор темы
     * @param message
     */
    public TopicException(String message) {
        super(message);
    }
}
