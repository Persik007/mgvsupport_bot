package bot;

import topic.Topic;

/**
 * Состояние диалога с одним пользователем.
 * <p>Бот не может «дождаться» ответа, поэтому запоминает:</p>
 * <ul>
 *     <li>на каком шаге диалога пользователь;</li>
 *     <li>какое обращение он редактирует.</li>
 * </ul>
 */
public class UserSession {
    /**
     * текущее состояние диалога
     */
    private DialogState state = DialogState.WAITING_COMMAND;
    /**
     * id редактируемого тикета
     */
    private int editingTicketId;
    /**
     * Команда, для которой бот ждет аргумент
     */
    private String pendingCommand;

    /**
     * Первый ответ пользователя в двушаговых командах (/edit_topic, /add_solutions,
     * /reply, /edit_description_ticket и дургие) в long формате
     */
    private long firstArgument;

    /**
     * Первый ответ пользователя в двушаговых командах (/edit_topic, /add_solutions,
     * /reply, /edit_description_ticket и дургие) в string формате
     */
    private String firstArgumentString;

    /**
     * Выбор темы
     */
    private Topic draftTopic;

    /**
     * Возвращает первый ответ пользователя
     * @return первый ответ пользователя
     */
    public Topic getDraftTopic(){
        return draftTopic;
    }

    /**
     * Устанавливает тему
     * @param firstArgument
     */
    public void setDraftTopic(Topic firstArgument){
        this.draftTopic = firstArgument;
    }

    /**
     * Возвращает первый ответ пользователя
     * @return первый ответ пользователя
     */
    public long getFirstArgument(){
        return firstArgument;
    }

    /**
     * Устанавливает первый ответ пользователя
     * @param firstArgument
     */
    public void setFirstArgument(long firstArgument){
        this.firstArgument = firstArgument;
    }

    /**
     * Возвращает первый ответ пользователя строку
     * @return первый ответ пользователя
     */
    public String getFirstArgumentString(){
        return firstArgumentString;
    }

    /**
     * Устанавливает первый ответ пользователя строку
     * @param firstArgument
     */
    public void setFirstArgumentString(String firstArgument){
        this.firstArgumentString = firstArgument;
    }
    /**
     * Возвращает текущее состояние диалога
     * @return текущее состояние диалога
     */
    public DialogState getState() {
        return state;
    }
    /**
     * Устанавливает текущее состояние диалога
     * @param state новое состояние диалога
     */
    public void setState(DialogState state) {
        this.state = state;
    }
    /**
     * Возвращает id редактируемого тикета
     * @return id редактируемого тикета
     */
    public int getEditingTicketId() {
        return editingTicketId;
    }
    /**
     * Устанавливает id редактируемого тикета
     * @param editingTicketId id редактируемого тикета
     */
    public void setEditingTicketId(int editingTicketId) {
        this.editingTicketId = editingTicketId;
    }

    /**
     * Возвращает команду, для которой бот ждёт аргумент
     * @return команда, ожидающая аргумент, или null, если ничего не ждём
     */
    public String getPendingCommand() {
        return pendingCommand;
    }

    /**
     * Запоминает команду, для которой бот ждёт аргумент
     * @param pendingCommand команда
     */
    public void setPendingCommand(String pendingCommand) {
        this.pendingCommand = pendingCommand;
    }
    /**
     * Сбрасывает состояние диалога и id редактируемого тикета, бот снова ждет команду от пользователя
     */
    public void reset() {
        this.state = DialogState.WAITING_COMMAND;
        this.editingTicketId = 0;
        this.pendingCommand = null;
        this.firstArgument = 0;
        this.draftTopic = null;
        this.firstArgumentString = null;
    }
}