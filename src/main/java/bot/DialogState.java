package bot;
/**
 * Перечисление, хранящее состояния диалога с пользователем
 */
public enum DialogState {
    /**
     * Бот ничего не ждет, пользователь может вводить команды
     */
    WAITING_COMMAND,
    /**
     * Бот ждет темы для нового обращения
     */
    WAITING_TOPIC,
    /**
     * Бот ждет описание проблемы для нового обращения
     */
    WAITING_DESCRIPTION,
    /**
     * Бот ждет от пользователя номер в виде long
     */
    WAITING_LONG_ARGUMENT,
    /**
     * Бот ждет от пользователя номер в виде String
     */
    WAITING_STRING_ARGUMENT,

    /**
     * Бот ждет от пользователя номер в виде String во второй раз
     */
    WAITING_SECOND_STRING_ARGUMENT,

    /**
     * Бот ждет от пользователя подтверждение
     */
    WAITING_CONFIRMATION
}