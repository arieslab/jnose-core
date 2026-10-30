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
import io.github.arieslab.core.testsmelldetector.testsmell.smell.TestRunWar;

public class TestRunWarTest {

    private TestRunWar testRunWar;
    private FileInputStream fileInputStream;

    @BeforeEach
    public void setUp() throws Exception {
        testRunWar = new TestRunWar();
        fileInputStream = new FileInputStream(new File("src/test/java/io/github/arieslab/test/fixtures/TestRunWarFixture.java"));
    }

    @Test
    public void should_detect_test_run_war() throws Exception {
        CompilationUnit cu = JavaParser.parse(fileInputStream);
        testRunWar.runAnalysis(cu, new CompilationUnit(), "TestRunWarFixture", "");
        ArrayList<SmellyElement> results = testRunWar.list();

        assertEquals(3, results.size());
        assertTrue(results.stream().anyMatch(e -> e.getElementName().equals("should_be_test_run_war_system_prop")));
        assertTrue(results.stream().anyMatch(e -> e.getElementName().equals("should_be_test_run_war_file_writer")));
        assertTrue(results.stream().anyMatch(e -> e.getElementName().equals("should_be_test_run_war_static_field")));
    }
}
