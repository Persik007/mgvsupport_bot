package bot;

import java.util.List;
import java.util.Map;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import ai.AIClient;
import exceptions.TicketException;
import operators.OperatorHandler;
import storage.Ticket;
import storage.TicketStorage;
import storage.TicketStatus;
import topic.TopicHandler;

/**
 * Класс, реализующий логику работы бота.
 * Получает сообщение от пользователя и возвращает ответ.
 */
public class BotLogic {
    /**
     * Сообщение помощи.
     */
    private static final String HELP_MESSAGE = """
            Команды:
            /new — создать обращение
            /list — мои обращения
            /ticket — показать обращение с номером N
            /edit_description_ticket — изменить описание обращения с номером N
            /edit_topic_ticket — изменить тему обращения с номером N
            /delete — удалить обращение с номером N
            N — номер обращения (натуральное число)
            """;

    /**
     * Сообщение помощи оператору
     */
    private static final String HELP_OPERATORS_MESSAGE = """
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
            """;

    /**
     * Сообщение помощи оператору
     */
    private static final String HELP_ADMINISTRATORS_MESSAGE = """
            Команды:
            /appoint_new_operator — назначить нового оператора
            /delete_operator — убрать оператора
            /operator_statistic — просмотр статистики оператора
            /list_operators - выводит айди всех операторов
            /overall_statistic - просмотр общей статистики - сколько обращений было создано, сколько обращений было решено ИИ
            """;

    /**
     * Хранилище TicketStorage
     */
    private final TicketStorage storage;

    /**
     * Словарь сессий с пользователями
     */
    private final Map<Long, UserSession> sessions = new ConcurrentHashMap<>();

    /**
     * Список администраторов
     */
    private final Administrators administratorsIds;

    /**
     * Сообщения для других чатов (например, ответ оператора пользователю),
     * которые нужно отправить вместе с ответом бота
     */
    private final List<BotMessage> outgoingMessages = new ArrayList<>();

    /**
     * Класс, отвечающий за темы
     */
    private final TopicHandler topicHandler = new TopicHandler();


    /**
     * Класс, отвечающий за операторов
     */
    private final OperatorHandler operatorHandler = new OperatorHandler();

    /**
     * ИИ бот
     */
    private final AIClient aiClient;

    /**
     * Конструктор логики бота.
     * @param storage хранилище
     */
    public BotLogic(TicketStorage storage, Administrators administratorsIds, AIClient aiClient) {
        this.aiClient = aiClient;
        this.storage = storage;
        this.administratorsIds = administratorsIds;
    }

    /**
     * Метод, возвращающий ответ.
     * @param chatId айди чата
     * @param message сообщение от пользователя
     * @return ответ бота
     */
    public String getAnswer(long chatId, String message) {
        String text = message.trim();
        UserSession session = getSession(chatId);
        if (text.startsWith("/")) {
            return handleCommand(chatId, session, text);
        }
        return handleText(chatId, session, text);
    }



    /**
     * Метод, возвращающий сессию с пользователем (создаёт её, если сессии ещё нет).
     * @param chatId айди чата
     * @return сессия с пользователем
     */
    private UserSession getSession(long chatId) {
        UserSession session = sessions.get(chatId);
        if (session == null) {
            session = new UserSession();
            sessions.put(chatId, session);
        }
        return session;
    }

    /**
     * Метод, отправляющий команду на обработку.
     * @param chatId айди чата
     * @param session сессия с пользователем
     * @param text сообщение от пользователя
     * @return ответ бота
     */
    private String handleCommand(long chatId, UserSession session, String text) {
        String command = text.trim();
        session.reset();

        return switch (command) {
            case "/start", "/help" -> operatorHandler.isOperator(chatId) ? HELP_OPERATORS_MESSAGE : administratorsIds.IsAdministrator(chatId) ? HELP_ADMINISTRATORS_MESSAGE : HELP_MESSAGE;
            case "/new" -> handleStartNewTicket(session);
            case "/list" -> handleShowAllTickets(chatId);
            case "/ticket" -> handleShowTicket(chatId, command);
            case "/edit" -> handleEditCommand(chatId, session, command);
            case "/delete" -> deleteTicket(chatId, command);
            case "/open" -> openTickets(chatId);
            case "/take" -> startTakeTicket(chatId, session, command);
            case "/reply" -> replyTicket(chatId, session, command);
            case "/close" -> closeTicket(chatId, command);
            default -> "Неизвестная команда. Список команд: /help";
        };
    }

    /**
     * Метод, определяющий, что делать с текстом в зависимости от стадии сессии.
     * @param chatId айди чата
     * @param session сессия с пользователем
     * @param text сообщение от пользователя
     * @return ответ бота
     */
    private String handleText(long chatId, UserSession session, String text) {
        return switch (session.getState()) {
            case WAITING_DESCRIPTION -> handleCreateTicket(chatId, session, text);
            case WAITING_NEW_DESCRIPTION -> handleUpdateTicket(chatId, session, text);
            case WAITING_NEW_REPLY -> sendReply(chatId, session, text);
            case WAITING_COMMAND -> "Чтобы создать обращение, напишите /new. Список команд: /help";
            case WAITING_LONG_ARGUMENT -> handleLongArgument(chatId, session, text);
        };
    }

    /**
     * Метод, определяющий, что делать с текстом в зависимости от команды
     * @param chatId айди чата
     * @param session сессия с пользователем
     * @param text сообщение от пользователя
     * @return ответ бота
     */
    private String handleLongArgument(long chatId, UserSession session, String text) {
        String command = session.getPendingCommand();
        session.reset();
        return switch (command) {
            case "/take" -> takeTicket(chatId, command, text);
            case "/delete" -> handleDelete(chatId, command, text);
            default -> operatorHandler.isOperator(chatId) ? HELP_OPERATORS_MESSAGE : administratorsIds.IsAdministrator(chatId) ? HELP_ADMINISTRATORS_MESSAGE : HELP_MESSAGE;
        };
    }

    /**
     * Метод создания тикета.
     * @param session сессия с пользователем
     */
    private String handleStartNewTicket(UserSession session) {
        session.setState(DialogState.WAITING_DESCRIPTION);
        return PatternMessages.START_TICKET;
    }

    /**
     * Метод, сохраняющий новый тикет.
     * @param chatId айди чата
     * @param session сессия с пользователем
     * @param description описание тикета
     * @return ответ бота
     */
    private String handleCreateTicket(long chatId, UserSession session, String description) {
        long id = storage.addUserTicket(chatId, description);
        session.reset();
        return PatternMessages.CREATE_TICKET.formatted(id);
    }

    /**
     * Метод для показа всех тикетов
     * @param chatId айди чата
     * @return ответ бота
     */
    private String handleShowAllTickets(long chatId) {
        Collection<Ticket> tickets = storage.getAllUserTickets(chatId);
        if (tickets.isEmpty()) {
            return PatternMessages.NO_TICKETS;
        }
        StringBuilder result = new StringBuilder("Ваши обращения:");
        for (Ticket ticket : tickets) {
            result.append("\n").append(ticket.format());
        }
        return result.toString();
    }

    /**
     * Метод, чтобы показать один тикет
     * @param chatId айди чата
     * @param command команда
     * @param argument номер тикета
     * @return ответ бота
     */
    private String handleShowTicket(long chatId, String command, String argument) {
        int id;
        try{
            id = validateTicketNumber(argument, command);
        }
        catch (TicketException e){
            return e.getMessage();
        }
        Optional<Ticket> resultTicket = storage.getUserTicket(chatId, id);
        if (resultTicket.isEmpty())
            return PatternMessages.NOT_FOUND.formatted(id);
        Ticket ticket = resultTicket.get();
        return ticket.format();
    }

    /**
     * Изменить тикет по его айдишнику.
     * @param chatId айди чата
     * @param session сессия с пользователем
     * @param command команда
     * @param argument номер тикета
     * @return id сообщения
     */
    private String handleEditCommand(long chatId, UserSession session, String command, String argument) {
        int id;
        try{
            id = validateTicketNumber(argument, command);
        }
        catch (TicketException e){
            return e.getMessage();
        }
        Optional<Ticket> ticket = storage.getUserTicket(chatId, id);
        if (ticket.isEmpty()){
            return PatternMessages.NOT_FOUND.formatted(id);
        }
        session.setEditingTicketId(id);
        session.setState(DialogState.WAITING_NEW_DESCRIPTION);
        return PatternMessages.START_NEW_DESCRIPTION.formatted(id);
    }

    /**
     * , сохраняющий новое описание тикета.
     * @param chatId айди чата
     * @param session сессия с пользователем
     * @param description новое описание тикета
     * @return ответ бота
     */
    private String handleUpdateTicket(long chatId, UserSession session, String description) {
        int id = session.getEditingTicketId();
        session.reset();
        Optional<Ticket> result = storage.getUserTicket(chatId, id);
        if (result.isEmpty()) {
            return PatternMessages.NOT_FOUND.formatted(id);
        }
        Ticket ticket = result.get();
        ticket.setDescription(description);
        return PatternMessages.UPDATE_DESCRIPTION.formatted(id);
    }

    /**
     * Метод, чтобы удалить тикет
     * @param chatId айди чата
     * @param command команда
     * @param argument номер тикета
     * @return ответ бота
     */
    private String handleDelete(long chatId, String command, String argument) {
        int id;
        try{
            id = validateTicketNumber(argument, command);
        }
        catch (TicketException e){
            return e.getMessage();
        }
        Optional<Ticket> ticket = storage.getUserTicket(chatId, id);
        if (ticket.isEmpty()){
            return PatternMessages.NOT_FOUND.formatted(id);
        }
        storage.deleteUserTicket(chatId, id);
        return PatternMessages.DELETE_TICKET.formatted(id);
    }

    /**
     * Метод, чтобы удалить тикет
     * @param session сессия
     * @param command команда
     * @return ответ бота
     */
    private String deleteTicket(UserSession session, String command) {
        session.setPendingCommand(command);
        session.setState(DialogState.WAITING_LONG_ARGUMENT);
        return PatternMessages.ASK_TICKET_NUMBER;
    }

    /**
     * Получить открытые обращения всех пользователей.
     * @param chatId айди чата оператора
     * @return список открытых обращений по возрастанию номера
     */
    private String openTickets(long chatId) {
        if (!operatorHandler.isOperator(chatId)) {
            return PatternMessages.COMMAND_UNAVAILABLE;
        }
        List<Ticket> tickets = storage.getOpenTickets();
        if (tickets.isEmpty()) {
            return PatternMessages.OPEN_EMPTY;
        }
        StringBuilder sb = new StringBuilder("Сейчас открыты заявки:");
        for (Ticket ticket : tickets) {
            sb.append("\n").append(ticket.format())
                    .append(" (пользователь ").append(ticket.getOwnerId()).append(")");
        }
        return sb.toString();
    }

    /**
     * Взять обращение в работу.
     * @param chatId айди чата оператора
     * @param command команда
     * @return ответ бота
     */
    private String startTakeTicket(long chatId, UserSession session, String command) {
        if (!operatorHandler.isOperator(chatId)) {
            return PatternMessages.COMMAND_UNAVAILABLE;
        }
        session.setPendingCommand(command);
        session.setState(DialogState.WAITING_LONG_ARGUMENT);
        return PatternMessages.ASK_TICKET_NUMBER;
    }

    /**
     * Взять обращение в работу.
     * @param chatId айди чата оператора
     * @param command команда
     * @return ответ бота
     */
    private String takeTicket(long chatId, String command, String text) {
        int id;
        try{
            id = validateTicketNumber(text, command);
        }
        catch (TicketException e){
            return e.getMessage();
        }
        Optional<Ticket> resultTicket = storage.getTicket(id);
        if (resultTicket.isEmpty()){
            return PatternMessages.NO_AVAILABLE;
        }
        Ticket ticket = resultTicket.get();
        if (ticket.getStatus() != TicketStatus.OPEN)
            return PatternMessages.IN_PROGRESS.formatted(id);
        ticket.changeStatus(TicketStatus.IN_PROGRESS);
        notifyOwner(chatId, ticket, PatternMessages.TAKE_IN_WORK_FOR_USER.formatted(id));
        return PatternMessages.TAKE_IN_WORK.formatted(id);
    }

    /**
     * Ответить на обращение: запоминает номер и просит оператора ввести текст.
     * @param chatId айди чата оператора
     * @param session сессия оператора
     * @param command команда
     * @param argument номер тикета
     * @return ответ бота
     */
    private String replyTicket(long chatId, UserSession session, String command, String argument) {
        if (!operatorIds.isOperator(chatId)) {
            return PatternMessages.COMMAND_UNAVAILABLE;
        }
        int id;
        try{
            id = validateTicketNumber(argument, command);
        }
        catch (TicketException e){
            return e.getMessage();
        }
        Optional<Ticket> resultTicket = storage.getTicket(id);
        if (resultTicket.isEmpty()){
            return PatternMessages.NO_AVAILABLE;
        }
        Ticket ticket = resultTicket.get();
        if (ticket.getStatus() != TicketStatus.IN_PROGRESS)
            return PatternMessages.NOT_IN_WORK.formatted(id);
        session.setEditingTicketId(id);
        session.setState(DialogState.WAITING_NEW_REPLY);
        return PatternMessages.WAIT_REPLY.formatted(id);
    }

    /**
     * Отправить текст оператора автору обращения.
     * @param chatId айди чата оператора
     * @param session сессия оператора
     * @param text текст ответа
     * @return ответ бота оператору
     */
    private String sendReply(long chatId, UserSession session, String text) {
        int id = session.getEditingTicketId();
        session.reset();
        Optional<Ticket> resultTicket = storage.getTicket(id);
        if (resultTicket.isEmpty()){
            return PatternMessages.NO_AVAILABLE;
        }
        Ticket ticket = resultTicket.get();
        if (ticket.getStatus() != TicketStatus.IN_PROGRESS){
            return PatternMessages.NOT_IN_WORK.formatted(id);
        }
        notifyOwner(chatId, ticket, PatternMessages.REPLY_OPERATOR_FOR_USER.formatted(id, text));
        return PatternMessages.REPLY_OPERATOR.formatted(id);
    }

    /**
     * закрыть обращение
     * @param chatId айди чата оператора
     * @param command команда
     * @param argument номер тикета
     * @return ответ бота
     */
    private String closeTicket(long chatId, String command, String argument) {
        if (!operatorIds.isOperator(chatId)) {
            return PatternMessages.COMMAND_UNAVAILABLE;
        }
        int id;
        try{
            id = validateTicketNumber(argument, command);
        }
        catch (TicketException e){
            return e.getMessage();
        }
        Optional<Ticket> resultTicket = storage.getTicket(id);
        if (resultTicket.isEmpty()){
            return PatternMessages.NO_AVAILABLE;
        }
        Ticket ticket = resultTicket.get();
        if (ticket.getStatus() != TicketStatus.IN_PROGRESS)
            return PatternMessages.NOT_IN_WORK.formatted(id);
        ticket.changeStatus(TicketStatus.CLOSED);
        notifyOwner(chatId, ticket, PatternMessages.CLOSE_FOR_USER.formatted(id));
        return PatternMessages.CLOSE.formatted(id);
    }

    /**
     * Метод, превращающий текст в номер тикета.
     * @param argument текст после команды
     * @return номер тикета или null, если это не натуральное число
     */
    private Optional<Integer> parseId(String argument) {
        try {
            int id = Integer.parseInt(argument);
            if (id <= 0) {
                return Optional.empty();
            }
            return Optional.of(id);
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    /**
     * Метод для валидации тикета
     * @param command команда, которую выбрали
     * @throws TicketException если неправильно указан номер
     */
    private Integer validateTicketNumber(String argument, String command) throws TicketException {
        if (argument.isEmpty()){
            throw new TicketException(PatternMessages.USAGE_HINT.formatted(command));
        }
        Optional<Integer> result = parseId(argument);
        if (result.isEmpty()){
            throw new TicketException(PatternMessages.INVALID_NUMBER);
        }
        return result.get();
    }
}