package operators;

import storage.Ticket;
import storage.TicketStatus;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;

/**
 * Класс оператора
 */
public class Operator {
    /**
     * ID оператора
     */
    public long id;

    /**
     * Количество задач по определенной теме
     */
    public HashMap<Long, List<Ticket>> countTaskTheme;

    /**
     * Конструктор класса
     */
    public Operator(long chatId){
        this.id = chatId;
        this.countTaskTheme = new HashMap<>();
    }

    /**
     * Вывод общей статистики
     */
    public String printStatistic(){
        var result = new StringBuilder();
        result.append("Оператор закрыл");
        return result.toString();
    }

    /**
     * Просчет среднего времени оператора
     */
    public Duration calculateAverageTime(){
        int count = 0;
        Duration allTime = Duration.ZERO;
        for(List<Ticket> ticketList: countTaskTheme.values()){
            for(Ticket ticket: ticketList){
                if (ticket.getStatus() == TicketStatus.CLOSED) {
                    allTime = allTime.plus(ticket.takeTime());
                    count++;
                }
            }
        }
        return count == 0 ? Duration.ZERO : allTime.dividedBy(count);
    }
}
