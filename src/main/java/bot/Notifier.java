package bot;

import storage.Ticket;

import java.util.ArrayList;
import java.util.List;

/**
 * Класс, который занимается оповещением других пользователей
 */
public class Notifier {
    /**
     * Все сообщения, которые нужно потом разослать
     */
    private final List<BotMessage> outgoingMessages = new ArrayList<>();

    /**
     * Метод, отдающий сообщения для других чатов и очищающий их список.
     * Вызывается после getAnswer.
     * @return сообщения, которые нужно отправить другим пользователям
     */
    public List<BotMessage> takeAll() {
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
     * Метод, оповещающий пользователя о пришедшем уведомлении
     * @param operatorChatId список операторов айди
     * @param ticket билет пользователя
     * @param text текст сообщения
     */
    private void notifyOwner(long operatorChatId, Ticket ticket, String text) {
        if (ticket.getOwnerId() != operatorChatId) {
            sendTo(ticket.getOwnerId(), text);
        }
    }
}
