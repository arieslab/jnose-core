package io.github.arieslab.test.fixtures;

import org.junit.Test;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class IndirectTestFixture {

    @Test
    public void should_be_indirect_test() {
        // Interacts with ArrayList and secondary collaborator, not IndirectTestClassFixture
        List<String> list = new ArrayList<>();
        list.add("test");
        assertEquals(1, list.size());
    }

    @Test
    public void should_not_be_indirect_test() {
        IndirectTestClassFixture sut = new IndirectTestClassFixture();
        assertEquals("result", sut.calculate());
    }
}
