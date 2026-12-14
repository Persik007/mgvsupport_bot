package topic;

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
}
