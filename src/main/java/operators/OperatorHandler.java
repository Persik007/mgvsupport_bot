package operators;

import exceptions.OperatorException;

import java.util.HashMap;
import java.util.List;
import java.util.Set;

/**
 * Класс, который отвечает за управление операторами
 */
public class OperatorHandler {

    /**
     * Лист для хранения айдишников операторов
     */
    private final HashMap<Long, Operator> ids;

    /**
     * Конструктор класса OperatorHandler
     */
    public OperatorHandler(){
        this.ids = new HashMap<>();
    }

    /**
     * Метод добавления оператора в список операторов
     * @param operatorId - айди оператора
     */
    public void addOperator(long operatorId){
        ids.computeIfAbsent(operatorId, k -> new Operator(operatorId));
    }

    /**
     * Метод удаления оператора в список операторов
     * @param operatorId - айди оператора
     */
    public boolean removeOperator(long operatorId){
        return ids.remove(operatorId) != null;
    }

    /**
     * Метод получения оператора из список операторов
     * @param operatorId - айди оператора
     */
    public Operator getOperator(long operatorId) throws OperatorException {
        if (!ids.containsKey(operatorId)){
            throw new OperatorException("Неккоректный айди");
        }
        return ids.get(operatorId);
    }

    /**
     * Метод получения айдишников операторов
     */
    public Set<Long> getIds(){
        return ids.keySet();
    }

    /**
     * Метод, проверяющий, является ли пользователь администратором
     * @param chatId айди чата пользователя
     * @return true, если администратор
     */
    public boolean isOperator(long chatId) {
        return ids.containsKey(chatId);
    }
}
