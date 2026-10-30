package io.github.arieslab.test.fixtures;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class ForTestOnlyFixture {

    @Test
    public void should_be_for_test_only() {
        ForTestOnlyClassFixture target = new ForTestOnlyClassFixture();
        target.resetInternalStateForTesting();
        assertEquals("regular", target.regularMethod());
    }

    @Test
    public void should_not_be_for_test_only() {
        ForTestOnlyClassFixture target = new ForTestOnlyClassFixture();
        assertEquals("regular", target.regularMethod());
    }
}
