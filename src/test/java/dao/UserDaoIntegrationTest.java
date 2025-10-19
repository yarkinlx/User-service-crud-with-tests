package dao;

import model.User;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import util.HibernateUtil;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Testcontainers
class UserDaoIntegrationTest {

    @Container
    private static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:13")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    private UserDao userDao;

    @BeforeAll
    static void beforeAll() {
        System.setProperty("hibernate.connection.url", postgres.getJdbcUrl());
        System.setProperty("hibernate.connection.username", postgres.getUsername());
        System.setProperty("hibernate.connection.password", postgres.getPassword());
        System.setProperty("hibernate.hbm2ddl.auto", "create-drop");
    }

    @BeforeEach
    void setUp() {
        userDao = new UserDaoImpl();
    }

    @AfterEach
    void tearDown() {
        clearDatabase();
    }

    @AfterAll
    static void afterAll() {
        HibernateUtil.shutdown();
    }

    private void clearDatabase() {
        List<User> users = userDao.findAll();
        for (User user : users) {
            userDao.delete(user.getId());
        }
    }

    @Test
    void shouldSaveAndFindUserById() {
        User user = new User("John Doe", "john@example.com", 30);

        User savedUser = userDao.save(user);
        Optional<User> foundUser = userDao.findById(savedUser.getId());

        assertTrue(foundUser.isPresent());
        assertEquals("John Doe", foundUser.get().getName());
        assertEquals("john@example.com", foundUser.get().getEmail());
        assertEquals(30, foundUser.get().getAge());
        assertNotNull(foundUser.get().getCreatedAt());
    }

    @Test
    void shouldReturnAllUsers() {
        User user1 = new User("User1", "user1@example.com", 25);
        User user2 = new User("User2", "user2@example.com", 30);
        userDao.save(user1);
        userDao.save(user2);

        List<User> users = userDao.findAll();

        assertEquals(2, users.size());
    }

    @Test
    void shouldUpdateUser() {
        User user = new User("Old Name", "old@example.com", 25);
        User savedUser = userDao.save(user);

        savedUser.setName("New Name");
        savedUser.setEmail("new@example.com");
        savedUser.setAge(30);
        User updatedUser = userDao.update(savedUser);

        assertEquals("New Name", updatedUser.getName());
        assertEquals("new@example.com", updatedUser.getEmail());
        assertEquals(30, updatedUser.getAge());
    }

    @Test
    void shouldDeleteUser() {
        User user = new User("To Delete", "delete@example.com", 40);
        User savedUser = userDao.save(user);

        userDao.delete(savedUser.getId());
        Optional<User> foundUser = userDao.findById(savedUser.getId());

        assertFalse(foundUser.isPresent());
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistingUser() {
        assertThrows(IllegalArgumentException.class, () -> userDao.delete(999L));
    }

    @Test
    void shouldFindUserByEmail() {
        User user = new User("Test User", "test@example.com", 35);
        userDao.save(user);

        Optional<User> foundUser = userDao.findByEmail("test@example.com");

        assertTrue(foundUser.isPresent());
        assertEquals("Test User", foundUser.get().getName());
    }

    @Test
    void shouldReturnEmptyWhenFindingByNonExistingEmail() {
        Optional<User> foundUser = userDao.findByEmail("nonexistent@example.com");

        assertFalse(foundUser.isPresent());
    }

    @Test
    void shouldCheckEmailExistsForOtherUser() {
        User user1 = new User("User1", "user1@example.com", 25);
        User user2 = new User("User2", "user2@example.com", 30);
        User savedUser1 = userDao.save(user1);
        userDao.save(user2);

        assertTrue(userDao.isEmailExistsForOtherUser("user2@example.com", savedUser1.getId()));
        assertFalse(userDao.isEmailExistsForOtherUser("user1@example.com", savedUser1.getId()));
        assertFalse(userDao.isEmailExistsForOtherUser("nonexistent@example.com", savedUser1.getId()));
    }

    @Test
    void shouldEnforceEmailUniqueness() {
        User user1 = new User("User1", "same@example.com", 25);
        userDao.save(user1);

        User user2 = new User("User2", "same@example.com", 30);
        assertThrows(Exception.class, () -> userDao.save(user2));
    }

    @Test
    void shouldReturnEmptyWhenFindingNonExistingUserById() {
        Optional<User> foundUser = userDao.findById(999L);

        assertFalse(foundUser.isPresent());
    }
}