package io.github.arieslab.test.fixtures;

import org.junit.Test;
import java.io.FileWriter;
import java.io.IOException;

import static org.junit.Assert.assertEquals;

public class TestRunWarFixture {

    public static int sharedCounter = 0;

    @Test
    public void should_be_test_run_war_system_prop() {
        System.setProperty("test.key", "value");
        assertEquals("value", System.getProperty("test.key"));
    }

    @Test
    public void should_be_test_run_war_file_writer() throws IOException {
        FileWriter writer = new FileWriter("shared.log");
        writer.write("hello");
        writer.close();
    }

    @Test
    public void should_be_test_run_war_static_field() {
        TestRunWarFixture.sharedCounter = 42;
        assertEquals(42, TestRunWarFixture.sharedCounter);
    }

    @Test
    public void should_not_be_test_run_war() {
        int local = 1 + 1;
        assertEquals(2, local);
    }
}
