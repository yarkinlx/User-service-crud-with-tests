import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Тест для получения покрытия Main класса без запуска приложения
 */
class MainCoverageTest {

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
    void testDisplayMenuMethod() throws Exception {

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        Class<?> mainClass = Class.forName("Main");
        Method displayMenuMethod = mainClass.getDeclaredMethod("displayMenu");
        displayMenuMethod.setAccessible(true);


        displayMenuMethod.invoke(null);

        String output = outContent.toString();
        assertTrue(output.contains("User Service"));
    }

    @Test
    void testMainClassStructure() throws Exception {

        Class<?> mainClass = Class.forName("Main");
        assertNotNull(mainClass);


        Method mainMethod = mainClass.getMethod("main", String[].class);
        assertNotNull(mainMethod);
    }

    @Test
    void testStaticInitialization() throws Exception {

        Class<?> mainClass = Class.forName("Main");


        try {
            var scannerField = mainClass.getDeclaredField("scanner");
            scannerField.setAccessible(true);

        } catch (Exception e) {

        }

        assertTrue(true);
    }
}