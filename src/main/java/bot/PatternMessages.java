package bot;

/**
 * Класс для хранения шаблонов сообщений
 */
public class PatternMessages {
    /**
     * Шаблон для начала создания тикетов
     */
    public static final String START_TICKET = "Опишите проблему";

    /**
     * Шаблон для создания тикетов
     */
    public static final String CREATE_TICKET = "Обращение №%d создано";

    /**
     * Шаблон для отсутствия тикетов
     */
    public static final String NO_TICKETS = "У вас пока нет обращений";

    /**
     * Шаблон для ввода нового описания
     */
    public static final String START_NEW_DESCRIPTION = "Введите новое описание обращения №%d";

    /**
     * Шаблон для удаления обращения
     */
    public static final String DELETE_TICKET = "Обращение №%d удалено";

    /**
     * Шаблон для ненахождения тикетов
     */
    public static final String NOT_FOUND = "Обращение №%d не найдено";

    /**
     * Шаблон для подсказки
     */
    public static final String USAGE_HINT = "Укажите номер обращения, например: %s 1";

    /**
     * Шаблон для обновления тикета
     */
    public static final String UPDATE_DESCRIPTION = "Обращение №%d обновлено";

    /**
     * Некорректный номер
     */
    public static final String INVALID_NUMBER = "Некорректный номер";

}
