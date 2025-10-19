package service;


import dao.UserDao;
import model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserDao userDao;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl(userDao);
    }


    @Test
    void shouldCreateUserSuccessfully() {

        String name = "John Doe";
        String email = "john@example.com";
        Integer age = 30;
        User expectedUser = new User(name, email, age);
        expectedUser.setId(1L);

        when(userDao.findByEmail(email)).thenReturn(Optional.empty());
        when(userDao.save(any(User.class))).thenReturn(expectedUser);


        User result = userService.createUser(name, email, age);


        assertNotNull(result);
        assertEquals(name, result.getName());
        assertEquals(email, result.getEmail());
        assertEquals(age, result.getAge());
        verify(userDao).findByEmail(email);
        verify(userDao).save(any(User.class));
    }

    @Test
    void shouldCreateUserWithNullAge() {
        String name = "John Doe";
        String email = "john@example.com";
        User expectedUser = new User(name, email, null);
        expectedUser.setId(1L);

        when(userDao.findByEmail(email)).thenReturn(Optional.empty());
        when(userDao.save(any(User.class))).thenReturn(expectedUser);


        User result = userService.createUser(name, email, null);


        assertNotNull(result);
        assertNull(result.getAge());
        verify(userDao).findByEmail(email);
        verify(userDao).save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenCreatingUserWithExistingEmail() {

        String name = "John Doe";
        String email = "existing@example.com";
        User existingUser = new User("Existing User", email, 25);

        when(userDao.findByEmail(email)).thenReturn(Optional.of(existingUser));


        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> userService.createUser(name, email, 30));

        assertEquals("User with this email already exists: " + email, exception.getMessage());
        verify(userDao).findByEmail(email);
        verify(userDao, never()).save(any(User.class));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void shouldThrowExceptionWhenCreatingUserWithInvalidName(String invalidName) {

        assertThrows(IllegalArgumentException.class, () -> userService.createUser(invalidName, "test@example.com", 30));

        verify(userDao, never()).save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenCreatingUserWithTooLongName() {

        String longName = "A".repeat(101);


        assertThrows(IllegalArgumentException.class, () -> userService.createUser(longName, "test@example.com", 30));

        verify(userDao, never()).save(any(User.class));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void shouldThrowExceptionWhenCreatingUserWithInvalidEmail(String invalidEmail) {

        assertThrows(IllegalArgumentException.class, () -> userService.createUser("John Doe", invalidEmail, 30));

        verify(userDao, never()).save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenCreatingUserWithTooLongEmail() {

        String longEmail = "a".repeat(151) + "@example.com";


        assertThrows(IllegalArgumentException.class, () -> userService.createUser("John Doe", longEmail, 30));

        verify(userDao, never()).save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenCreatingUserWithInvalidEmailFormat() {

        assertThrows(IllegalArgumentException.class, () -> userService.createUser("John Doe", "invalid-email", 30));

        verify(userDao, never()).save(any(User.class));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, -10, 151, 200})
    void shouldThrowExceptionWhenCreatingUserWithInvalidAge(int invalidAge) {

        assertThrows(IllegalArgumentException.class, () -> userService.createUser("John Doe", "test@example.com", invalidAge));

        verify(userDao, never()).save(any(User.class));
    }


    @Test
    void shouldReturnUserWhenFoundById() {

        Long userId = 1L;
        User expectedUser = new User("Test User", "test@example.com", 25);
        expectedUser.setId(userId);

        when(userDao.findById(userId)).thenReturn(Optional.of(expectedUser));


        Optional<User> result = userService.getUserById(userId);


        assertTrue(result.isPresent());
        assertEquals(expectedUser, result.get());
        verify(userDao).findById(userId);
    }

    @Test
    void shouldReturnEmptyWhenUserNotFoundById() {

        Long userId = 999L;
        when(userDao.findById(userId)).thenReturn(Optional.empty());


        Optional<User> result = userService.getUserById(userId);

        assertFalse(result.isPresent());
        verify(userDao).findById(userId);
    }

    @ParameterizedTest
    @ValueSource(longs = {0, -1})
    void shouldThrowExceptionWhenGettingUserWithInvalidId(Long invalidId) {

        assertThrows(IllegalArgumentException.class, () -> userService.getUserById(invalidId));

        verify(userDao, never()).findById(anyLong());
    }

    @Test
    void shouldThrowExceptionWhenGettingUserWithNullId() {

        assertThrows(IllegalArgumentException.class, () -> userService.getUserById(null));

        verify(userDao, never()).findById(anyLong());
    }


    @Test
    void shouldReturnAllUsers() {

        User user1 = new User("User1", "user1@example.com", 25);
        User user2 = new User("User2", "user2@example.com", 30);
        List<User> expectedUsers = Arrays.asList(user1, user2);

        when(userDao.findAll()).thenReturn(expectedUsers);


        List<User> result = userService.getAllUsers();


        assertEquals(2, result.size());
        assertEquals(expectedUsers, result);
        verify(userDao).findAll();
    }

    @Test
    void shouldReturnEmptyListWhenNoUsers() {

        when(userDao.findAll()).thenReturn(Arrays.asList());


        List<User> result = userService.getAllUsers();


        assertTrue(result.isEmpty());
        verify(userDao).findAll();
    }


    @Test
    void shouldUpdateUserSuccessfully() {

        Long userId = 1L;
        User existingUser = new User("Old Name", "old@example.com", 25);
        existingUser.setId(userId);

        when(userDao.findById(userId)).thenReturn(Optional.of(existingUser));
        when(userDao.isEmailExistsForOtherUser("new@example.com", userId)).thenReturn(false);
        when(userDao.update(existingUser)).thenReturn(existingUser);


        User result = userService.updateUser(userId, "New Name", "new@example.com", 30);


        assertEquals("New Name", result.getName());
        assertEquals("new@example.com", result.getEmail());
        assertEquals(30, result.getAge());
        verify(userDao).findById(userId);
        verify(userDao).isEmailExistsForOtherUser("new@example.com", userId);
        verify(userDao).update(existingUser);
    }

    @Test
    void shouldPerformPartialUpdateWithNameOnly() {

        Long userId = 1L;
        User existingUser = new User("Old Name", "old@example.com", 25);
        existingUser.setId(userId);

        when(userDao.findById(userId)).thenReturn(Optional.of(existingUser));
        when(userDao.update(existingUser)).thenReturn(existingUser);


        User result = userService.updateUser(userId, "New Name", "", null);


        assertEquals("New Name", result.getName());
        assertEquals("old@example.com", result.getEmail());
        assertEquals(25, result.getAge());
        verify(userDao).findById(userId);
        verify(userDao, never()).isEmailExistsForOtherUser(anyString(), any());
        verify(userDao).update(existingUser);
    }

    @Test
    void shouldPerformPartialUpdateWithEmailOnly() {

        Long userId = 1L;
        User existingUser = new User("Old Name", "old@example.com", 25);
        existingUser.setId(userId);

        when(userDao.findById(userId)).thenReturn(Optional.of(existingUser));
        when(userDao.isEmailExistsForOtherUser("new@example.com", userId)).thenReturn(false);
        when(userDao.update(existingUser)).thenReturn(existingUser);

        User result = userService.updateUser(userId, "", "new@example.com", null);

        assertEquals("Old Name", result.getName());
        assertEquals("new@example.com", result.getEmail());
        assertEquals(25, result.getAge());
        verify(userDao).findById(userId);
        verify(userDao).isEmailExistsForOtherUser("new@example.com", userId);
        verify(userDao).update(existingUser);
    }

    @Test
    void shouldPerformPartialUpdateWithAgeOnly() {

        Long userId = 1L;
        User existingUser = new User("Old Name", "old@example.com", 25);
        existingUser.setId(userId);

        when(userDao.findById(userId)).thenReturn(Optional.of(existingUser));
        when(userDao.update(existingUser)).thenReturn(existingUser);


        User result = userService.updateUser(userId, "", "", 30);


        assertEquals("Old Name", result.getName());
        assertEquals("old@example.com", result.getEmail());
        assertEquals(30, result.getAge());
        verify(userDao).findById(userId);
        verify(userDao, never()).isEmailExistsForOtherUser(anyString(), any());
        verify(userDao).update(existingUser);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingWithExistingEmail() {

        Long userId = 1L;
        User existingUser = new User("Old Name", "old@example.com", 25);
        existingUser.setId(userId);

        when(userDao.findById(userId)).thenReturn(Optional.of(existingUser));
        when(userDao.isEmailExistsForOtherUser("existing@example.com", userId)).thenReturn(true);


        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> userService.updateUser(userId, "New Name", "existing@example.com", 30));

        assertEquals("Another user with this email already exists: existing@example.com", exception.getMessage());
        verify(userDao).findById(userId);
        verify(userDao).isEmailExistsForOtherUser("existing@example.com", userId);
        verify(userDao, never()).update(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistingUser() {

        Long userId = 999L;
        when(userDao.findById(userId)).thenReturn(Optional.empty());


        assertThrows(IllegalArgumentException.class, () -> userService.updateUser(userId, "New Name", "new@example.com", 30));

        verify(userDao).findById(userId);
        verify(userDao, never()).update(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdatingWithInvalidId() {

        assertThrows(IllegalArgumentException.class, () -> userService.updateUser(-1L, "New Name", "new@example.com", 30));

        verify(userDao, never()).findById(anyLong());
        verify(userDao, never()).update(any(User.class));
    }

    @Test
    void shouldValidateEmailWhenUpdatingWithNewEmail() {

        Long userId = 1L;
        User existingUser = new User("Old Name", "old@example.com", 25);
        existingUser.setId(userId);

        when(userDao.findById(userId)).thenReturn(Optional.of(existingUser));


        assertThrows(IllegalArgumentException.class, () -> userService.updateUser(userId, "New Name", "invalid-email", 30));

        verify(userDao).findById(userId);
        verify(userDao, never()).isEmailExistsForOtherUser(anyString(), any());
        verify(userDao, never()).update(any(User.class));
    }


    @Test
    void shouldDeleteUserSuccessfully() {

        Long userId = 1L;
        User existingUser = new User("To Delete", "delete@example.com", 40);
        existingUser.setId(userId);

        when(userDao.findById(userId)).thenReturn(Optional.of(existingUser));


        userService.deleteUser(userId);


        verify(userDao).findById(userId);
        verify(userDao).delete(userId);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistingUser() {

        Long userId = 999L;
        when(userDao.findById(userId)).thenReturn(Optional.empty());


        assertThrows(IllegalArgumentException.class, () -> userService.deleteUser(userId));

        verify(userDao).findById(userId);
        verify(userDao, never()).delete(userId);
    }

    @Test
    void shouldThrowExceptionWhenDeletingWithInvalidId() {

        assertThrows(IllegalArgumentException.class, () -> userService.deleteUser(-1L));

        verify(userDao, never()).findById(anyLong());
        verify(userDao, never()).delete(anyLong());
    }


    @Test
    void shouldFindUserByEmail() {

        String email = "test@example.com";
        User expectedUser = new User("Test User", email, 25);

        when(userDao.findByEmail(email)).thenReturn(Optional.of(expectedUser));


        Optional<User> result = userService.getUserByEmail(email);


        assertTrue(result.isPresent());
        assertEquals(expectedUser, result.get());
        verify(userDao).findByEmail(email);
    }

    @Test
    void shouldReturnEmptyWhenUserNotFoundByEmail() {

        String email = "nonexistent@example.com";
        when(userDao.findByEmail(email)).thenReturn(Optional.empty());


        Optional<User> result = userService.getUserByEmail(email);


        assertFalse(result.isPresent());
        verify(userDao).findByEmail(email);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void shouldThrowExceptionWhenFindingUserWithInvalidEmail(String invalidEmail) {

        assertThrows(IllegalArgumentException.class, () -> userService.getUserByEmail(invalidEmail));

        verify(userDao, never()).findByEmail(anyString());
    }


    @Test
    void shouldCheckEmailUniquenessForUniqueEmail() {

        String uniqueEmail = "unique@example.com";
        when(userDao.findByEmail(uniqueEmail)).thenReturn(Optional.empty());


        boolean result = userService.isEmailUnique(uniqueEmail);


        assertTrue(result);
        verify(userDao).findByEmail(uniqueEmail);
    }

    @Test
    void shouldCheckEmailUniquenessForExistingEmail() {

        String existingEmail = "existing@example.com";
        when(userDao.findByEmail(existingEmail)).thenReturn(Optional.of(new User()));


        boolean result = userService.isEmailUnique(existingEmail);


        assertFalse(result);
        verify(userDao).findByEmail(existingEmail);
    }

    @Test
    void shouldHandleNullEmailInUniquenessCheck() {

        when(userDao.findByEmail(null)).thenReturn(Optional.empty());


        boolean result = userService.isEmailUnique(null);


        assertTrue(result);
        verify(userDao).findByEmail(null);
    }
}