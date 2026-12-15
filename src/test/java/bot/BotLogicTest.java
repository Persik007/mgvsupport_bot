package bot;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import storage.Ticket;
import storage.TicketStatus;
import storage.TicketStorage;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для BotLogic
 */
class BotLogicTest {
    /**
     * Логика бота
     * id 1 пользователя.
     */
    private static final long USER = 1;
    /**
     * id 2 пользователя.
     */
    private static final long OTHER_USER = 2;
    /**
     * id оператора
     */
    private static final long OPERATOR = 123;

    /**
     * Логика бота.
     */
    private BotLogic botLogic;

    /**
     * Хранилище билетов
     */
    private TicketStorage storage;

    @BeforeEach
    void setUp() {
        storage = new TicketStorage();
        botLogic = new BotLogic(storage, new Operators("123"));
    }

    /**
     * Создаёт обращение
     * /new -> номер темы -> описание.
     */
    private String createTicket(long userId, String description) {
        botLogic.getAnswer(userId, "/new");
        botLogic.getAnswer(userId, "1");
        return botLogic.getAnswer(userId, description);
    }

    /**
     * /help показывает список команд.
     */
    @Test
    void testHelpShowsCurrentUserCommands() {
        assertEquals("""
                Команды:
                /new — создать обращение
                /list — мои обращения
                /ticket — показать обращение с номером N
                /edit_description_ticket — изменить описание обращения с номером N
                /edit_topic_ticket — изменить тему обращения с номером N
                /delete — удалить обращение с номером N
                N — номер обращения (натуральное число)
                """, botLogic.getAnswer(USER, "/help"));
    }

    /**
     * /help показывает список команд оператора
     */
    @Test
    void testHelpShowsOperatorCommands() {
        assertEquals("""
                Команды:
                /open — видеть все созданные обращение
                /take — взять в работу обращение с номером N
                /reply — ответить пользователю с обращением с номером N
                /close — закрыть обращение с номером N
                /list_topics - список всех доступных тем
                /add_topic - создание новой темы
                /delete_topic - удаление темы
                /edit_topic - изменение темы
                /add_solutions - добавление нового решения
                N — номер обращения (натуральное число)
                """, botLogic.getAnswer(OPERATOR, "/help"));
    }

    /**
     * Сценарий создания обращения.
     */
    @Test
    void testNewTicketDialog() {
        String topicPrompt = botLogic.getAnswer(USER, "/new");
        assertTrue(topicPrompt.startsWith("Выберите тему"));
        assertEquals("Введите новое описание обращения №%d", botLogic.getAnswer(USER, "1"));
        assertEquals("Обращение №1 создано", botLogic.getAnswer(USER, "Описание проблемы"));
        assertEquals("Чтобы создать обращение, напишите /new. Список команд: /help",
                botLogic.getAnswer(USER, "лишний текст"));
    }

    /**
     * /list показывает обращения и чужие обращения не показывает
     */
    @Test
    void testListShowsOnlyCurrentUsersTickets() {
        createTicket(USER, "Первая проблема");
        createTicket(USER, "Вторая проблема");
        createTicket(OTHER_USER, "Чужая проблема");

        String answer = botLogic.getAnswer(USER, "/list");
        assertTrue(answer.startsWith("Ваши обращения:"));
        assertTrue(answer.contains("Первая проблема"));
        assertTrue(answer.contains("Вторая проблема"));
        assertFalse(answer.contains("Чужая проблема"));
    }

    /**
     * /list если он пустой
     */
    @Test
    void testListIsEmpty() {
        assertEquals("У вас пока нет обращений", botLogic.getAnswer(USER, "/list"));
    }

    /**
     * /ticket
     */
    @Test
    void testTicketCommandAsksForNumberThenShowsTicket() {
        createTicket(USER, "Не работает приложение");

        assertEquals("Введите номер обращения:", botLogic.getAnswer(USER, "/ticket"));
        String answer = botLogic.getAnswer(USER, "1");

        assertTrue(answer.contains("№1"));
        assertTrue(answer.contains("Тема: Другое"));
        assertTrue(answer.contains("Описание: Не работает приложение"));
        assertTrue(answer.contains("Статус:Открыто"));
    }

    /**
     * /edit меняет описание обращения
     */
    @Test
    void testEditDescriptionUsesThreeMessages() {
        createTicket(USER, "Старое описание");

        assertEquals("Введите номер обращения:",
                botLogic.getAnswer(USER, "/edit_description_ticket"));
        assertEquals("Введите новое описание обращения №1",
                botLogic.getAnswer(USER, "1"));
        assertEquals("Обращение №1 обновлено",
                botLogic.getAnswer(USER, "Новое описание"));

        assertEquals("Новое описание", storage.getUserTicket(USER, 1).orElseThrow().getDescription());
    }

    @Test
    void testDeleteTicketUsesSeparateNumberMessage() {
        createTicket(USER, "Первое");
        createTicket(USER, "Второе");

        assertEquals("Введите номер обращения:", botLogic.getAnswer(USER, "/delete_ticket"));
        assertEquals("Обращение №2 удалено", botLogic.getAnswer(USER, "2"));
        assertTrue(storage.getUserTicket(USER, 2).isEmpty());
        assertTrue(storage.getUserTicket(USER, 1).isPresent());
    }

    /**
     * тикет не найден
     */
    @Test
    void testTicketNotFound() {
        assertEquals("Введите номер обращения:", botLogic.getAnswer(USER, "/ticket"));
        assertEquals("Обращение №7 не найдено", botLogic.getAnswer(USER, "7"));
    }

    /**
     * Невалидный номер
     */
    @Test
    void testInvalidTicketNumber() {
        assertEquals("Введите номер обращения:", botLogic.getAnswer(USER, "/ticket"));
        assertEquals("Некорректный номер", botLogic.getAnswer(USER, "abc"));
        assertEquals("Чтобы создать обращение, напишите /new. Список команд: /help",
                botLogic.getAnswer(USER, "1"));
    }

    /**
     * Видит только открытые заявки
     */
    @Test
    void testOperatorCanSeeOpenTicketsFromAllUsers() {
        assertEquals("Открытых заявок нет", botLogic.getAnswer(OPERATOR, "/open"));
        createTicket(USER, "Первая заявка");
        createTicket(OTHER_USER, "Вторая заявка");

        String answer = botLogic.getAnswer(OPERATOR, "/open");
        assertTrue(answer.startsWith("Сейчас открыты заявки:"));
        assertTrue(answer.contains("Первая заявка"));
        assertTrue(answer.contains("Вторая заявка"));
        assertTrue(answer.contains("(пользователь 1)"));
        assertTrue(answer.contains("(пользователь 2)"));
    }

    /**
     * При take заявка становится не открытой
     */
    @Test
    void testOpenTicketsHidesTicketsTakenIntoWork() {
        createTicket(USER, "Первая заявка");
        createTicket(USER, "Вторая заявка");

        assertEquals("Введите номер обращения:", botLogic.getAnswer(OPERATOR, "/take"));
        assertEquals("Обращение №1 взято в работу", botLogic.getAnswer(OPERATOR, "1"));

        String answer = botLogic.getAnswer(OPERATOR, "/open");
        assertTrue(answer.contains("Вторая заявка"));
        assertFalse(answer.contains("Первая заявка"));
    }

    /**
     * Команда недоступна пользователям обычным
     */
    @Test
    void testUserCannotUseOperatorCommands() {
        assertEquals("Команда недоступна", botLogic.getAnswer(USER, "/open"));
        assertEquals("Команда недоступна", botLogic.getAnswer(USER, "/take"));
        assertEquals("Команда недоступна", botLogic.getAnswer(USER, "/reply"));
        assertEquals("Команда недоступна", botLogic.getAnswer(USER, "/close"));
        assertEquals("Команда недоступна", botLogic.getAnswer(USER, "/add_topic"));
    }

    /**
     * Тикет нельзя взять повторно
     */
    @Test
    void testTakeTicketAndPreventTakingTwice() {
        createTicket(USER, "Проблема");

        assertEquals("Введите номер обращения:", botLogic.getAnswer(OPERATOR, "/take"));
        assertEquals("Обращение №1 взято в работу", botLogic.getAnswer(OPERATOR, "1"));
        assertEquals(TicketStatus.IN_PROGRESS, storage.getTicket(1).orElseThrow().getStatus());

        botLogic.getAnswer(OPERATOR, "/take");
        assertEquals("Обращение №1 уже в работе или закрыто", botLogic.getAnswer(OPERATOR, "1"));
    }

    /**
     * Reply
     */
    @Test
    void testReplyTicketUsesNumberThenReplyText() {
        createTicket(USER, "Списали деньги");

        assertEquals("Введите номер обращения:", botLogic.getAnswer(OPERATOR, "/reply"));
        assertEquals("Обращение №1 не в работе", botLogic.getAnswer(OPERATOR, "1"));
        assertTrue(botLogic.takeOutgoingMessages().isEmpty());

        botLogic.getAnswer(OPERATOR, "/take");
        botLogic.getAnswer(OPERATOR, "1");
        botLogic.takeOutgoingMessages();

        assertEquals("Введите номер обращения:", botLogic.getAnswer(OPERATOR, "/reply"));
        assertEquals("Введите решение", botLogic.getAnswer(OPERATOR, "1"));
        assertEquals("Ответ на обращение №1 отправлен",
                botLogic.getAnswer(OPERATOR, "Деньги вернутся в течение 3 дней"));

        List<BotMessage> messages = botLogic.takeOutgoingMessages();
        assertEquals(1, messages.size());
        assertEquals(USER, messages.get(0).getChatId());
        assertEquals("Ответ оператора по обращению №1: Деньги вернутся в течение 3 дней",
                messages.get(0).getText());
    }

    /**
     * Close
     */
    @Test
    void testCloseTicketAfterTakingIntoWork() {
        createTicket(USER, "Проблема");
        botLogic.getAnswer(OPERATOR, "/close");
        assertEquals("Обращение №1 не в работе", botLogic.getAnswer(OPERATOR, "1"));
        assertEquals(TicketStatus.OPEN, storage.getTicket(1).orElseThrow().getStatus());
        botLogic.getAnswer(OPERATOR, "/take");
        botLogic.getAnswer(OPERATOR, "1");

        assertEquals("Введите номер обращения:", botLogic.getAnswer(OPERATOR, "/close"));
        assertEquals("Обращение №1 закрыто", botLogic.getAnswer(OPERATOR, "1"));
        assertEquals(TicketStatus.CLOSED, storage.getTicket(1).orElseThrow().getStatus());
    }

    /**
     * add_topic
     */
    @Test
    void testAddAndListTopics() {
        assertEquals("Какую тему добавим?", botLogic.getAnswer(OPERATOR, "/add_topic"));
        assertEquals("Тема добавлена", botLogic.getAnswer(OPERATOR, "Оплата"));

        assertTrue(botLogic.getAnswer(OPERATOR, "/list_topics").contains("Оплата"));
        botLogic.getAnswer(OPERATOR, "/add_topic");
        assertEquals("Такая тема уже есть", botLogic.getAnswer(OPERATOR, "Оплата"));
    }

    /**
     * delete_topic
     */
    @Test
    void testDeleteTopicAndMoveExistingTicketsToOther() {
        botLogic.getAnswer(OPERATOR, "/add_topic");
        botLogic.getAnswer(OPERATOR, "Оплата");

        botLogic.getAnswer(USER, "/new");
        botLogic.getAnswer(USER, "1");
        botLogic.getAnswer(USER, "Не проходит платёж");

        assertEquals("Какую тему удалим?", botLogic.getAnswer(OPERATOR, "/delete_topic"));
        assertEquals("Тема удалена", botLogic.getAnswer(OPERATOR, "Оплата"));

        Ticket ticket = storage.getUserTicket(USER, 1).orElseThrow();
        assertEquals("Другое", ticket.getTopic().getTitle());
    }
}
