package topic;

import exceptions.TopicException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Класс для темы
 */
public class Topic {
    /**
     * Номер айди
     */
    private long id;
    /**
     * Название темы
     */
    private String title;

    /**
     * Конструктор класса Тема
     * @param id
     * @param title
     */
    public Topic(long id, String title){
        this.id = id;
        this.title = title;
    }

    /**
     * Строковое представление
     */
    public String format(){
        return id + ". " + title;
    }

    /**
     * Получить название темы
     */
    public String getTitle(){
        return this.title;
    }

    /**
     * Изменить название темы
     */
    public void setTitle(String newTitle){
        this.title = newTitle;
    }


    /**
     * Получить айди темы
     */
    public long getId(){
        return this.id;
    }

    /**
     * Класс для создания тем и хранения решений
     */
    public static class TopicHandler {
        /**
         * Счетчик, чтобы у каждой темы был свой уникальный номер
         */
        private final AtomicLong TopicCounter = new AtomicLong(1);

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
            solutions.putIfAbsent("Другое", new ArrayList<>());
        }

        /**
         * Метод для добавления нового решения
         * @param topicId - название темы
         * @param solution - решение темы
         * @throws TopicException
         */
        public void addSolution(String topicId, String solution) throws TopicException {
            if (!solutions.containsKey(topicId))
                throw new TopicException("Такой ключ отсутствует");
            solutions.get(topicId).add(solution);
        }

        /**
         * Метод для изменения темы
         * @param topicTitle - название темы
         * @param newTitle - новое название
         * @throws TopicException
         */
        public void changeTopic(String topicTitle, String newTitle) throws TopicException {
            if (!topics.containsKey(topicTitle))
                throw new TopicException("Такой ключ отсутствует");
            topics.get(topicTitle).setTitle(newTitle);
        }

        /**
         * Метод для создания темы
         * @param newTitle - новое название
         */
        public void createTopic(String newTitle) throws TopicException {
            if (topics.containsKey(newTitle)){
                throw new TopicException("Такая тема уже есть");
            }
            long id = TopicCounter.incrementAndGet();
            solutions.computeIfAbsent(newTitle, k -> new ArrayList<String>());
            topics.computeIfAbsent(newTitle, k -> new Topic(id, newTitle));
        }

        /**
         * Метод для удаления темы
         * @param deleteTitle - номер для удаления
         */
        public boolean deleteTopic(String deleteTitle) {
            solutions.remove(deleteTitle);
            return topics.remove(deleteTitle) != null;
        }

        /**
         * Метод для возвращения темы новой
         * @param topicId - название темы
         * @throws TopicException
         */
        public Topic getTopic(String topicId) throws TopicException {
            if (!topics.containsKey(topicId))
                throw new TopicException("Такой ключ отсутствует");
            return topics.get(topicId);
        }

        /**
         * Метод для возвращения решений
         * @param topicId - название темы
         * @throws TopicException
         */
        public List<String> getSolutions(String topicId) throws TopicException {
            if (!solutions.containsKey(topicId))
                throw new TopicException("Такой ключ отсутствует");
            return solutions.get(topicId);
        }

        /**
         * Метод для возвращения названий темы
         * @throws TopicException
         */
        public Set<String> getTitles() {
            return topics.keySet();
        }
    }
}
