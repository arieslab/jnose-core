package io.github.arieslab.test.fixtures;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class TestCodeDuplicationFixture {

    @Test
    public void testA() {
        int x = 10;
        int y = 20;
        int sum = x + y;
        assertEquals(30, sum);
    }

    @Test
    public void testB() {
        int x = 10;
        int y = 20;
        int sum = x + y;
        assertEquals(30, sum);
    }

    @Test
    public void testUnique() {
        String s = "distinct";
        assertEquals("distinct", s);
    }
}
