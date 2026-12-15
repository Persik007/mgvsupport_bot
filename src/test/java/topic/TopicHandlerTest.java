package topic;

import exceptions.TopicException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для TopicHandler.
 */
class TopicHandlerTest {
    private TopicHandler topicHandler;

    @BeforeEach
    void setUp() {
        topicHandler = new TopicHandler();
    }

    /**
     * Проверка создания новой темы и пустого списка её решений.
     */
    @Test
    void testCreateTopicAddsTopicAndEmptySolutionsList() throws TopicException {
        topicHandler.createTopic("Оплата");

        assertEquals("Оплата", topicHandler.getTopic("Оплата").getTitle());
        assertTrue(topicHandler.getSolutions("Оплата").isEmpty());
        assertTrue(topicHandler.getTitles().contains("Оплата"));
    }

    /**
     * Проверка запрета на создание темы с уже существующим названием.
     */
    @Test
    void testCreateTopicRejectsDuplicateTitle() throws TopicException {
        topicHandler.createTopic("Оплата");

        TopicException exception = assertThrows(
                TopicException.class,
                () -> topicHandler.createTopic("Оплата")
        );

        assertEquals("Такая тема уже есть", exception.getMessage());
    }

    /**
     * Проверка возникновения исключения при поиске несуществующей темы.
     */
    @Test
    void testGetUnknownTopicThrowsException() {
        TopicException exception = assertThrows(
                TopicException.class,
                () -> topicHandler.getTopic("Несуществующая")
        );

        assertEquals("Такой ключ отсутствует", exception.getMessage());
    }

    /**
     * Проверка возникновения исключения при добавлении решения к несуществующей теме.
     */
    @Test
    void testAddSolutionToUnknownTopicThrowsException() {
        TopicException exception = assertThrows(
                TopicException.class,
                () -> topicHandler.addSolution("Несуществующая", "Решение")
        );

        assertEquals("Такой ключ отсутствует", exception.getMessage());
    }

    /**
     * Проверка возникновения исключения при получении решений несуществующей темы.
     */
    @Test
    void testGetSolutionsForUnknownTopicThrowsException() {
        assertThrows(TopicException.class,
                () -> topicHandler.getSolutions("Несуществующая"));
    }

    /**
     * Проверка изменения названия темы без изменения ключа в HashMap.
     */
    @Test
    void testChangeTopicChangesItsTitle() throws TopicException {
        topicHandler.createTopic("Оплата");

        topicHandler.changeTopic("Оплата", "Платежи");

        assertEquals("Платежи", topicHandler.getTopic("Платежи").getTitle());
        assertTrue(topicHandler.getTitles().contains("Платежи"));
        assertFalse(topicHandler.getTitles().contains("Оплата"));
    }

    /**
     * Проверка изменения названия темы без изменения ключа в HashMap.
     */
    @Test
    void testChangeUnknownTopicThrowsException() {
        TopicException exception = assertThrows(
                TopicException.class,
                () -> topicHandler.changeTopic("Нет такой темы", "Новое имя")
        );

        assertEquals("Такой ключ отсутствует", exception.getMessage());
    }

    /**
     * Проверка возникновения исключения при переименовании несуществующей темы.
     */
    @Test
    void testDeleteTopicRemovesTopicAndItsSolutions() throws TopicException {
        topicHandler.createTopic("Оплата");
        topicHandler.addSolution("Оплата", "Проверьте карту");

        assertTrue(topicHandler.deleteTopic("Оплата"));
        assertFalse(topicHandler.getTitles().contains("Оплата"));
        assertThrows(TopicException.class, () -> topicHandler.getTopic("Оплата"));
        assertThrows(TopicException.class, () -> topicHandler.getSolutions("Оплата"));
    }

    /**
     * Проверка результата удаления несуществующей темы.
     */
    @Test
    void testDeleteUnknownTopicReturnsFalse() {
        assertFalse(topicHandler.deleteTopic("Несуществующая"));
    }
}
