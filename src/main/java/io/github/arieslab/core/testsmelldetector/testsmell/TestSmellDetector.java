package io.github.arieslab.core.testsmelldetector.testsmell;

import io.github.arieslab.core.Config;
import io.github.arieslab.core.testsmelldetector.testsmell.smell.*;
import com.github.javaparser.JavaParser;
import com.github.javaparser.ast.CompilationUnit;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class TestSmellDetector {

    private List<AbstractSmell> testSmells;

    private Config config;

    /**
     * Instantiates the various test smell analyzer classes and loads the objects into an List
     */
    public TestSmellDetector(Config config) {
        this.config = config;
    }

    private void initializeSmells(){
        testSmells = new ArrayList<>();
        if(config.unknownTest()) testSmells.add(new UnknownTest());
        if(config.ignoredTest()) testSmells.add(new IgnoredTest());
        if(config.resourceOptimism()) testSmells.add(new ResourceOptimism());
        if(config.magicNumberTest()) testSmells.add(new MagicNumberTest());
        if(config.redundantAssertion()) testSmells.add(new RedundantAssertion());
        if(config.sensitiveEquality()) testSmells.add(new SensitiveEquality());
        if(config.verboseTest()) testSmells.add(new VerboseTest());
        if(config.sleepyTest()) testSmells.add(new SleepyTest());
        if(config.lazyTest()) testSmells.add(new LazyTest());
        if(config.duplicateAssert()) testSmells.add(new DuplicateAssert());
        if(config.eagerTest()) testSmells.add(new EagerTest());
        if(config.assertionRoulette()) testSmells.add(new AssertionRoulette());
        if(config.conditionalTestLogic()) testSmells.add(new ConditionalTestLogic());
        if(config.constructorInitialization()) testSmells.add(new ConstructorInitialization());
        if(config.defaultTest()) testSmells.add(new DefaultTest());
        if(config.emptyTest()) testSmells.add(new EmptyTest());
        if(config.exceptionCatchingThrowing()) testSmells.add(new ExceptionCatchingThrowing());
        if(config.generalFixture()) testSmells.add(new GeneralFixture());
        if(config.mysteryGuest()) testSmells.add(new MysteryGuest());
        if(config.printStatement()) testSmells.add(new PrintStatement());
        if(config.dependentTest()) testSmells.add(new DependentTest());
        if(config.testRunWar()) testSmells.add(new TestRunWar());
        if(config.indirectTest()) testSmells.add(new IndirectTest());
        if(config.forTestOnly()) testSmells.add(new ForTestOnly());
        if(config.testCodeDuplication()) testSmells.add(new TestCodeDuplication());
    }

    /**
     * Factory method that provides a new instance of the TestSmellDetector
     *
     * @return new TestSmellDetector instance
     */
    public static TestSmellDetector createTestSmellDetector(Config config) {
        return new TestSmellDetector(config);
    }

    /**
     * Provides the names of the smells that are being checked for in the code
     *
     * @return list of smell names
     */
    public List<String> getTestSmellNames() {
        return testSmells.stream().map(AbstractSmell::getSmellName).toList();
    }

    public static List<String> getAllTestSmellNames() {
        return List.of(
                "Assertion Roulette", "Conditional Test Logic", "Constructor Initialization",
                "Default Test", "Dependent Test", "Duplicate Assert", "Eager Test",
                "EmptyTest", "Exception Catching Throwing", "For Test Only", "General Fixture",
                "IgnoredTest", "Indirect Test", "Lazy Test", "Magic Number Test", "Mystery Guest",
                "Print Statement", "Redundant Assertion", "Resource Optimism",
                "Sensitive Equality", "Sleepy Test", "Test Code Duplication", "Test Run War",
                "Unknown Test", "Verbose Test"
        );
    }

    /**
     * Loads the java source code file into an AST and then analyzes it for the existence of the different types of test smells
     */
    public TestFile detectSmells(TestFile testFile) throws IOException {
        CompilationUnit testFileCompilationUnit=null, productionFileCompilationUnit=null;

        if(!testFile.getTestFilePath().isEmpty()) {
            try (var testFileInputStream = Files.newInputStream(Path.of(testFile.getTestFilePath()))) {
                testFileCompilationUnit = JavaParser.parse(testFileInputStream);
            }
        }

        if(!testFile.getProductionFilePath().isEmpty()){
            try (var productionFileInputStream = Files.newInputStream(Path.of(testFile.getProductionFilePath()))) {
                productionFileCompilationUnit = JavaParser.parse(productionFileInputStream);
            }
        }

        initializeSmells();

        for (var smell : testSmells) {
            try {
                smell.runAnalysis(testFileCompilationUnit, productionFileCompilationUnit,testFile.getTestFileNameWithoutExtension(),testFile.getProductionFileNameWithoutExtension());
            } catch (FileNotFoundException _) {
                continue;
            }
            testFile.addSmell(smell);
        }

        return testFile;
    }

}
