package storage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import topic.Topic;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для TicketStorage.
 */
class StorageTest {
    private TicketStorage storage;
    private Topic defaultTopic;

    /**
     * Метод, который создает каждый раз хранилище и тикет в нем
     */
    @BeforeEach
    void setUp() {
        storage = new TicketStorage();
        defaultTopic = new Topic(0, "Другое");
    }

    /**
     * Проверка получения тикета его владельцем со всеми корректными данными
     */
    @Test
    void testGetUserTicketReturnsTicketForOwner() {
        long id = storage.addUserTicket(10, "Описание", defaultTopic);

        Ticket ticket = storage.getUserTicket(10, id).orElseThrow();

        assertEquals(id, ticket.getId());
        assertEquals(10, ticket.getOwnerId());
        assertEquals("Описание", ticket.getDescription());
        assertEquals("Другое", ticket.getTopic().getTitle());
        assertEquals(TicketStatus.OPEN, ticket.getStatus());
    }

    /**
     * Проверка невозможности получения чужого тикета или несуществующего
     */
    @Test
    void testUserCannotGetAnotherUsersTicketOrUnkown() {
        long id = storage.addUserTicket(10, "Чужой тикет", defaultTopic);

        assertTrue(storage.getUserTicket(20, id).isEmpty());
        assertTrue(storage.getUserTicket(1, 999).isEmpty());

    }

    /**
     * Проверка удаления тикета
     */
    @Test
    void testDeleteTicketRemovesOnlySelectedTicket() {
        storage.addUserTicket(1, "Первый", defaultTopic);
        storage.addUserTicket(1, "Второй", defaultTopic);

        storage.deleteUserTicket(1, 1);

        assertTrue(storage.getUserTicket(1, 1).isEmpty());
        assertEquals("Второй", storage.getUserTicket(1, 2).orElseThrow().getDescription());
        assertEquals(2, storage.getLastCreatedNumber());
    }

    /**
     * Проверка нахождения тикета без chatId
     */
    @Test
    void testGetTicketFindsTicketRegardlessOfOwner() {
        storage.addUserTicket(1, "Первый", defaultTopic);
        storage.addUserTicket(2, "Второй", defaultTopic);

        Ticket ticket = storage.getTicket(2).orElseThrow();

        assertEquals(2, ticket.getOwnerId());
        assertEquals("Второй", ticket.getDescription());
        assertTrue(storage.getTicket(99).isEmpty());

    }

    /**
     * Тикеты только открытыне
     */
    @Test
    void testGetOpenTicketsReturnsOnlyOpenTicketsFromAllUsers() {
        storage.addUserTicket(1, "Открытый 1", defaultTopic);
        storage.addUserTicket(2, "В работе", defaultTopic);
        storage.addUserTicket(3, "Открытый 2", defaultTopic);

        storage.getTicket(2).orElseThrow().changeStatus(TicketStatus.IN_PROGRESS);
        storage.getTicket(3).orElseThrow().changeStatus(TicketStatus.CLOSED);

        List<Ticket> openTickets = storage.getOpenTickets();

        assertEquals(1, openTickets.size());
        assertEquals(1, openTickets.get(0).getId());
        assertEquals("Открытый 1", openTickets.get(0).getDescription());
    }

    /**
     * У тикета когда у него удаляется тема, меняется на Другое
     */
    @Test
    void testChangeMovesTicketsFromDeletedTopicToOther() {
        Topic payment = new Topic(1, "Оплата");
        storage.addUserTicket(1, "Проблема с оплатой", payment);
        storage.addUserTicket(2, "Другая проблема", defaultTopic);

        storage.change("Оплата");

        assertEquals("Другое", storage.getUserTicket(1, 1).orElseThrow().getTopic().getTitle());
        assertEquals("Другое", storage.getUserTicket(2, 2).orElseThrow().getTopic().getTitle());
    }
}
