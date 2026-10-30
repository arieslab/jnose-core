package io.github.arieslab.test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ast.CompilationUnit;

import io.github.arieslab.core.testsmelldetector.testsmell.SmellyElement;
import io.github.arieslab.core.testsmelldetector.testsmell.smell.TestCodeDuplication;

public class TestCodeDuplicationTest {

    private TestCodeDuplication testCodeDuplication;
    private FileInputStream testIn;

    @BeforeEach
    public void setUp() throws Exception {
        testCodeDuplication = new TestCodeDuplication();
        testIn = new FileInputStream(new File("src/test/java/io/github/arieslab/test/fixtures/TestCodeDuplicationFixture.java"));
    }

    @Test
    public void should_detect_test_code_duplication() throws Exception {
        CompilationUnit testCu = JavaParser.parse(testIn);
        testCodeDuplication.runAnalysis(testCu, new CompilationUnit(), "TestCodeDuplicationFixture", "");
        ArrayList<SmellyElement> results = testCodeDuplication.list();

        assertEquals(2, results.size());
        assertTrue(results.stream().anyMatch(e -> e.getElementName().equals("testA")));
        assertTrue(results.stream().anyMatch(e -> e.getElementName().equals("testB")));
        assertFalse(results.stream().anyMatch(e -> e.getElementName().equals("testUnique")));
    }
}
