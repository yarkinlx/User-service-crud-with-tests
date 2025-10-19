package service;

import dao.UserDao;
import model.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplEdgeCasesTest {

    @Mock
    private UserDao userDao;

    @Test
    void shouldHandleNullParametersInCreateUser() {
        UserService userService = new UserServiceImpl(userDao);

        assertThrows(IllegalArgumentException.class,
                () -> userService.createUser(null, "test@example.com", 30));

        assertThrows(IllegalArgumentException.class,
                () -> userService.createUser("John", null, 30));

        verify(userDao, never()).save(any(User.class));
    }

    @Test
    void shouldHandleBoundaryAges() {
        UserService userService = new UserServiceImpl(userDao);
        User expectedUser = new User("Test", "test@example.com", 0);
        expectedUser.setId(1L);

        when(userDao.findByEmail("test@example.com")).thenReturn(Optional.empty());
        when(userDao.save(any(User.class))).thenReturn(expectedUser);


        User result = userService.createUser("Test", "test@example.com", 0);
        assertEquals(0, result.getAge());


        expectedUser.setAge(150);
        when(userDao.save(any(User.class))).thenReturn(expectedUser);
        result = userService.createUser("Test", "test2@example.com", 150);
        assertEquals(150, result.getAge());
    }

    @Test
    void shouldHandleDatabaseExceptions() {
        UserService userService = new UserServiceImpl(userDao);

        when(userDao.findByEmail("test@example.com")).thenReturn(Optional.empty());
        when(userDao.save(any(User.class))).thenThrow(new RuntimeException("Database error"));

        assertThrows(RuntimeException.class,
                () -> userService.createUser("John", "test@example.com", 30));
    }
}

