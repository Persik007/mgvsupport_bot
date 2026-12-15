package bot;

/**
 * Класс для хранения шаблонов сообщений
 */
public class PatternMessages {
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
     * Шаблон для ввода новой темы
     */
    public static final String START_NEW_TOPIC = "Введите новое описание обращения №%d";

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
     * Введите тему
     */
    public static final String ASK_TOPIC = "Введите тему:";

    /**
     * Введите номер
     */
    public static final String UNKNOWN_COMMAND = "Неизвестная команда. Список команд: /help";

    /**
     * Введите номер
     */
    public static final String START_BOT = "Чтобы создать обращение, напишите /new. Список команд: /help";

    /**
     * Удаление темы
     */
    public static final String DELETE_TOPIC = "Какую тему удалим?";

    /**
     * Удалена
     */
    public static final String DELETETTED_TOPIC = "Тема удалена";

    /**
     * Такой темы нет
     */
    public static final String NOT_A_TOPIC = "Такой темы нет";


    /**
     * Такой темы нет
     */
    public static final String ALREADY_TOPIC = "Такая тема уже есть";

    /**
     * Тему нельзя удалять
     */
    public static final String FORBIDDEN_TOPIC = "Тему нельзя удалять";

    /**
     * Удаление темы
     */
    public static final String ADD_TOPIC = "Какую тему добавим?";

    /**
     * Удалена
     */
    public static final String ADDED_TOPIC = "Тема добавлена";

    /**
     * Неправильная строка
     */
    public static final String INVALID_LINE = "Неправильная строка";

    /**
     * Удаление темы
     */
    public static final String CHOOSE_TOPIC = "Выберите тему %s";

    /**
     * Обновление темы
     */
    public static final String UPDATE_TOPIC = "Тема обновлена";

    /**
     * Список решений выбранной темы
     */
    public static final String SUGGEST_SOLUTIONS = """
        Возможные решения данной проблемы:

        %s

        Если не помогло, введите /continue""";

    /**
     * Пользователь на шаге с решениями написал что-то кроме /continue
     */
    public static final String CONTINUE_REQUIRED =
            "Чтобы создать обращение, введите /continue. Чтобы начать заново, введите /new";

}
