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
import io.github.arieslab.core.testsmelldetector.testsmell.smell.ForTestOnly;

public class ForTestOnlyTest {

    private ForTestOnly forTestOnly;
    private FileInputStream testIn;
    private FileInputStream prodIn;

    @BeforeEach
    public void setUp() throws Exception {
        forTestOnly = new ForTestOnly();
        testIn = new FileInputStream(new File("src/test/java/io/github/arieslab/test/fixtures/ForTestOnlyFixture.java"));
        prodIn = new FileInputStream(new File("src/test/java/io/github/arieslab/test/fixtures/ForTestOnlyClassFixture.java"));
    }

    @Test
    public void should_detect_for_test_only() throws Exception {
        CompilationUnit testCu = JavaParser.parse(testIn);
        CompilationUnit prodCu = JavaParser.parse(prodIn);
        forTestOnly.runAnalysis(testCu, prodCu, "ForTestOnlyFixture", "ForTestOnlyClassFixture");
        ArrayList<SmellyElement> results = forTestOnly.list();

        assertEquals(1, results.size());
        assertEquals("should_be_for_test_only", results.get(0).getElementName());
    }
}
