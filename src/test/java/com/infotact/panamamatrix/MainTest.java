package com.infotact.panamamatrix;

import org.junit.jupiter.api.Test;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {

    @Test
    void applicationShouldStartSuccessfully() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream original = System.out;

        try {
            System.setOut(new PrintStream(output));
            Main.main(new String[]{});

            String result = output.toString();

            assertTrue(result.contains("PanamaMatrix"));
            assertTrue(result.contains("initialized successfully"));
        } finally {
            System.setOut(original);
        }
    }

    @Test
    void shouldCreateMainInstance() {
        Main main = new Main();

        assertNotNull(main);
    }
}
