package bot;

import java.util.ArrayList;
import java.util.List;

/**
 * Список администраторов
 */
public class Administrators {
    /**
     * Список айди администраторов
     */
    private final List<Long> ids = new ArrayList<>();

    /**
     * Конструктор списка администраторов
     * Пустые и неправильные айди игнорируются
     * @param operatorChatIds айди администраторов, разделенных запятыми
     */
    public Administrators(String operatorChatIds) {
        for (String part : operatorChatIds.split(",")) {
            if (part.isBlank()) {
                continue;
            }
            try {
                long id = Long.parseLong(part.trim());
                ids.add(id);
            } catch (NumberFormatException e) {
                System.out.println("Неправильный id администратора в .env: " + part.trim());
            }
        }
    }
    /**
     * Метод, проверяющий, является ли пользователь администратором
     * @param chatId айди чата пользователя
     * @return true, если администратор
     */
    public boolean IsAdministrator(long chatId) {
        return ids.contains(chatId);
    }

}