package app;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AppTest {
    @Test
    void greetsByName() {
        assertEquals("Привет, Анна!", App.greet("Анна"));
    }

    @Test
    void greetsWithEmptyName() {
        assertEquals("Привет, !", App.greet(""));
    }

    @Test
    void rejectsNullName() {
        assertThrows(NullPointerException.class, () -> App.greet(null));
    }
}
