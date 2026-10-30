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
import io.github.arieslab.core.testsmelldetector.testsmell.smell.IndirectTest;

public class IndirectTestTest {

    private IndirectTest indirectTest;
    private FileInputStream testIn;
    private FileInputStream prodIn;

    @BeforeEach
    public void setUp() throws Exception {
        indirectTest = new IndirectTest();
        testIn = new FileInputStream(new File("src/test/java/io/github/arieslab/test/fixtures/IndirectTestFixture.java"));
        prodIn = new FileInputStream(new File("src/test/java/io/github/arieslab/test/fixtures/IndirectTestClassFixture.java"));
    }

    @Test
    public void should_detect_indirect_test() throws Exception {
        CompilationUnit testCu = JavaParser.parse(testIn);
        CompilationUnit prodCu = JavaParser.parse(prodIn);
        indirectTest.runAnalysis(testCu, prodCu, "IndirectTestFixture", "IndirectTestClassFixture");
        ArrayList<SmellyElement> results = indirectTest.list();

        assertEquals(1, results.size());
        assertEquals("should_be_indirect_test", results.get(0).getElementName());
    }
}
