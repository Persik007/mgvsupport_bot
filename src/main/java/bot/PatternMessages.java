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

    /**
     * Команда недоступна
     */
    public static final String COMMAND_UNAVAILABLE = "Команда недоступна";

    /**
     * Откытых заявок нет
     */
    public static final String OPEN_EMPTY = "Открытых заявок нет";

    /**
     * Такой заявки нет
     */
    public static final String NO_AVAILABLE = "Такой заявки нет";

    /**
     * Заявка в работе или закрыта
     */
    public static final String IN_PROGRESS = "Обращение №%d уже в работе или закрыто";

    /**
     * Обращение взято в работу
     */
    public static final String TAKE_IN_WORK = "Обращение №%d взято в работу";

    /**
     * Обращение взято в работу для пользователя
     */
    public static final String TAKE_IN_WORK_FOR_USER = "Ваше обращение №%d взято в работу";

    /**
     * Обращение НЕ взято в работу
     */
    public static final String NOT_IN_WORK = "Обращение №%d не в работе";

    /**
     * Ждем обращения
     */
    public static final String WAIT_REPLY = "Введите ответ на обращение №%d";

    /**
     * Ответ оператора отправлен
     */
    public static final String REPLY_OPERATOR = "Ответ на обращение №%d отправлен";

    /**
     * Ответ оператора отправлен для пользователя
     */
    public static final String REPLY_OPERATOR_FOR_USER = "Ответ оператора по обращению №%d: %s";


    /**
     * Обращение закрыто для пользователя
     */
    public static final String CLOSE_FOR_USER = "Ваше обращение №%d закрыто";

    /**
     * Обращение закрыто для оператора
     */
    public static final String CLOSE = "Обращение №%d закрыто";

    /**
     * Введите номер
     */
    public static final String ASK_TICKET_NUMBER = "Введите номер обращения:";

    /**
     * Введите номер
     */
    public static final String UNKNOWN_COMMAND = "Неизвестная команда. Список команд: /help";

    /**
     * Введите номер
     */
    public static final String START_BOT = "Чтобы создать обращение, напишите /new. Список команд: /help";

    /**
     * Пользователь уже оператор
     */
    public static final String ALREADY_OPERATOR = "Пользователь %d уже оператор";

    /**
     * Пользователь назначили оператором
     */
    public static final String APPOINTED_OPERATOR = "Пользователь %d назначен оператором";

    /**
     * Назначьте оператора
     */
    public static final String APPOINT_OPERATOR = "Введите Id нового оператора";

    /**
     * Удалите оператора
     */
    public static final String DELETE_OPERATOR = "Введите id оператора";

    /**
     * Удалите оператора
     */
    public static final String DELETED_OPERATOR = "Оператор %d был удален";

    /**
     * Удалите оператора
     */
    public static final String ALREADY_NOT_OPERATOR = "Пользователь %d не был оператором";

    /**
     * Статистика оператора
     */
    public static final String STATISTIC = "Введите id оператора";

    /**
     * Нет операторов
     */
    public static final String NO_OPERATORS = "Операторов сейчас нет";

    /**
     * Нет операторов
     */
    public static final String DELETE_TOPIC = "Какую тему удалим?";
}
