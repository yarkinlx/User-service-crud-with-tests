import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MainMethodsTest {

    private PrintStream originalOut;

    @BeforeEach
    void setUp() {
        originalOut = System.out;
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    @Test
    void testAllSafeMethods() throws Exception {
        Class<?> mainClass = Class.forName("Main");
        Method[] methods = mainClass.getDeclaredMethods();

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        int safeMethodsTested = 0;

        for (Method method : methods) {
            String methodName = method.getName();


            if (methodName.equals("displayMenu") && method.getParameterCount() == 0) {
                method.setAccessible(true);
                method.invoke(null);
                safeMethodsTested++;
            }
        }

        System.out.println("Безопасно протестировано методов: " + safeMethodsTested);
        assertTrue(safeMethodsTested > 0);
    }
}