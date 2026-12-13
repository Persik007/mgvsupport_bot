package bot;

import java.util.*;

import exceptions.TicketException;
import storage.Ticket;
import storage.TicketStorage;
import storage.TicketStatus;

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
            /ticket N — показать обращение с номером N
            /edit N — изменить описание обращения с номером N
            /delete N — удалить обращение с номером N
            N — номер обращения (натуральное число)
            """;

    /**
     * Сообщение помощи оператору
     */
    private static final String HELP_OPERATORS_MESSAGE =
            """
            Команды:\n"
            "/open — видеть все созданные обращение\n"
            "/take N — взять в работу обращение с номером N\n"
            "/reply N — ответить пользователю с обращением с номером N\n"
            "/close N — закрыть обращение с номером N\n"
            "N — номер обращения (натуральное число)
            """;

    /**
     * Хранилище
     * Хранилище TicketStorage
     */
    private final TicketStorage storage;

    /**
     * Словарь сессий с пользователями
     */
    private final Map<Long, UserSession> sessions = new ConcurrentHashMap<>();

    /**
     * Список операторов
     */
    private final Operators operatorIds;

    /**
     * Сообщения для других чатов (например, ответ оператора пользователю),
     * которые нужно отправить вместе с ответом бота
     */
    private final List<BotMessage> outgoingMessages = new ArrayList<>();

    /**
     * Конструктор логики бота.
     * @param storage хранилище
     */
    public BotLogic(TicketStorage storage, Operators operatorIds) {

        this.storage = storage;
        this.operatorIds = operatorIds;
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
     * Метод, отдающий сообщения для других чатов и очищающий их список.
     * Вызывается после getAnswer.
     * @return сообщения, которые нужно отправить другим пользователям
     */
    public List<BotMessage> takeOutgoingMessages() {
        List<BotMessage> messages = List.copyOf(outgoingMessages);
        outgoingMessages.clear();
        return messages;
    }

    /**
     * Метод, добавляющий сообщение для другого чата.
     * @param chatId айди чата получателя
     * @param text текст сообщения
     */
    private void sendTo(long chatId, String text) {
        outgoingMessages.add(new BotMessage(chatId, text));
    }

    /**
     * Метод, оповещающий другого пользователя.
     * @param text текст сообщения
     */
    private void notifyOwner(long operatorChatId, Ticket ticket, String text) {
        if (ticket.getOwnerId() != operatorChatId) {
            sendTo(ticket.getOwnerId(), text);
        }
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
        String[] parts = text.split(" ", 2);
        String command = parts[0];
        String argument = parts.length > 1 ? parts[1].trim() : "";
        session.reset();

        return switch (command) {
            case "/start", "/help" -> operatorIds.isOperator(chatId) ? HELP_OPERATORS_MESSAGE : HELP_MESSAGE;
            case "/new" -> handleStartNewTicket(session);
            case "/list" -> handleShowAllTickets(chatId);
            case "/ticket" -> handleShowTicket(chatId, command, argument);
            case "/edit" -> handleEditCommand(chatId, session, command, argument);
            case "/delete" -> handleDelete(chatId, command, argument);
            case "/open" -> openTickets(chatId);
            case "/take" -> takeTicket(chatId, command, argument);
            case "/reply" -> replyTicket(chatId, session, command, argument);
            case "/close" -> closeTicket(chatId, command, argument);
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
     * Получить открытые обращения всех пользователей.
     * @param chatId айди чата оператора
     * @return список открытых обращений по возрастанию номера
     */
    private String openTickets(long chatId) {
        if (!operatorIds.isOperator(chatId)) return "Команда недоступна";
        List<Ticket> tickets = storage.getOpenTickets();
        if (tickets.isEmpty()) {
            return "Открытых заявок нет";
        }
        StringBuilder sb = new StringBuilder("Сейчас открыты заявки:");
        for (Ticket ticket : tickets) {
            sb.append("\n").append(format(ticket))
                    .append(" (пользователь ").append(ticket.getOwnerId()).append(")");
        }
        return sb.toString();
    }

    /**
     * Взять обращение в работу.
     * @param chatId айди чата оператора
     * @param command команда
     * @param argument номер тикета
     * @return ответ бота
     */
    private String takeTicket(long chatId, String command, String argument) {
        if (!operatorIds.isOperator(chatId)) return "Команда недоступна";
        Integer id = parseId(argument);
        String error = operatorTicketCheck(id, command);
        if (error != null)
            return error;
        Ticket ticket = storage.getTicket(id);
        if (ticket.getStatus() != TicketStatus.OPEN)
            return "Обращение №" + id + " уже в работе или закрыто";
        ticket.changeStatus(TicketStatus.IN_PROGRESS);
        notifyOwner(chatId, ticket, "Ваше обращение №" + id + " взято в работу");
        return "Обращение №" + id + " взято в работу";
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
        if (!operatorIds.isOperator(chatId)) return "Команда недоступна";
        Integer id = parseId(argument);
        String error = operatorTicketCheck(id, command);
        if (error != null)
            return error;
        Ticket ticket = storage.getTicket(id);
        if (ticket.getStatus() != TicketStatus.IN_PROGRESS)
            return "Обращение №" + id + " не в работе";
        session.setEditingTicketId(id);
        session.setState(DialogState.WAITING_NEW_REPLY);
        return "Введите ответ на обращение №" + id;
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
        Ticket ticket = storage.getTicket(id);
        if (ticket == null) {
            return notFound(id);
        }
        if (ticket.getStatus() != TicketStatus.IN_PROGRESS) {
            return "Обращение №" + id + " не в работе";
        }
        notifyOwner(chatId, ticket, "Ответ оператора по обращению №" + id + ": " + text);
        return "Ответ на обращение №" + id + " отправлен";
    }

    /**
     * закрыть обращение
     * @param chatId айди чата оператора
     * @param command команда
     * @param argument номер тикета
     * @return ответ бота
     */
    private String closeTicket(long chatId, String command, String argument) {
        if (!operatorIds.isOperator(chatId)) return "Команда недоступна";
        Integer id = parseId(argument);
        String error = operatorTicketCheck(id, command);
        if (error != null)
            return error;
        Ticket ticket = storage.getTicket(id);
        if (ticket.getStatus() != TicketStatus.IN_PROGRESS)
            return "Обращение №" + id + " еще не было взято в работу";
        ticket.changeStatus(TicketStatus.CLOSED);
        notifyOwner(chatId, ticket, "Ваше обращение №" + id + " закрыто");
        return "Обращение №" + id + " закрыто";
    }

    /**
     * Сообщение о том, что тикет не найден.
     * @param id айди тикета
     * @return ответ бота
     */
    private String notFound(long id) {
        return PatternMessages.DELETE_TICKET.formatted(id);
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