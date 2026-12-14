package topic;

import exceptions.TopicException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Класс для создания тем и хранения решений
 */
public class TopicHandler {
    /**
     * Счетчик, чтобы у каждой темы был свой уникальный номер
     */
    private AtomicLong TopicCounter = new AtomicLong(1);

    /**
     * Хранение решений для каждой темы
     */
    public HashMap<String, List<String>> solutions;

    /**
     * Хранение темы
     */
    public HashMap<String, Topic> topics;

    /**
     * Конструктор класса
     */
    public TopicHandler(){
        this.solutions = new HashMap<>();
        this.topics = new HashMap<>();
        topics.putIfAbsent("Другое", new Topic(0, "Другое"));
    }

    /**
     * Метод для добавления нового решения
     * @param topicId - айди темы
     * @param solution - решение темы
     * @throws TopicException
     */
    public void addSolution(long topicId, String solution) throws TopicException {
        if (!solutions.containsKey(topicId))
            throw new TopicException("Такой ключ отсутствует");
        solutions.get(topicId).add(solution);
    }

    /**
     * Метод для изменения темы
     * @param topicId - айди темы
     * @param newTitle - новое название
     * @throws TopicException
     */
    public void changeTopic(long topicId, String newTitle) throws TopicException {
        if (!topics.containsKey(topicId))
            throw new TopicException("Такой ключ отсутствует");
        topics.get(topicId).setTitle(newTitle);
    }

    /**
     * Метод для создания темы
     * @param newTitle - новое название
     */
    public void createTopic(String newTitle) {
        long id = TopicCounter.addAndGet(1);
        solutions.computeIfAbsent(newTitle, k -> new ArrayList<String>());
        topics.computeIfAbsent(newTitle, k -> new Topic(id, newTitle));
    }

    /**
     * Метод для удаления темы
     * @param deleteTitle - номер для удаления
     */
    public void deleteTopic(String deleteTitle) {
        solutions.remove(deleteTitle);
        topics.remove(deleteTitle);
    }
}
