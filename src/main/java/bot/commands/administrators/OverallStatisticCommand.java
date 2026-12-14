package bot.commands.administrators;

import ai.AIClient;
import bot.Administrators;
import bot.PatternMessages;
import bot.UserSession;
import bot.commands.NoArgumentCommand;
import storage.TicketStorage;

/**
 * Класс для команды для получения общей статистики
 */
public class OverallStatisticCommand extends NoArgumentCommand {
    /**
     * Хранилище
     */
    private final TicketStorage ticketStorage;

    /**
     * Айди операторов
     */
    private final Administrators administratorsIds;

    /**
     * ИИ
     */
    private final AIClient aiClient;


    public OverallStatisticCommand(TicketStorage ticketStorage,
                                    Administrators administratorsIds,
                                   AIClient aiClient){
        this.administratorsIds = administratorsIds;
        this.ticketStorage = ticketStorage;
        this.aiClient = aiClient;
    }

    @Override
    public String name() {
        return "/operator_statistic";
    }

    @Override
    public boolean isAllowed(long chatId) {
        return administratorsIds.IsAdministrator(chatId);
    }

    @Override
    public String handleInput(long chatId, UserSession session, String text) {
        session.reset();
        return PatternMessages.UNKNOWN_COMMAND;
    }

    @Override
    public String execute(long chatId) {
        StringBuilder result = new StringBuilder();
        result.append("Было создано %d обращение".formatted(ticketStorage.getLastCreatedNumber()));
        result.append("ИИ решил %d обращение".formatted(aiClient.getCountSolved()));
        return result.toString();
    }
}
