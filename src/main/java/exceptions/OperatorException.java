package exceptions;

/**
 * Ошибка для оператора
 */
public class OperatorException extends Exception {
    /**
     * Конструктор ошибки
     */
    public OperatorException(String message) {
        super(message);
    }
}
