package io.github.arieslab.core.testsmelldetector.testsmell;

import io.github.arieslab.core.testsmelldetector.testsmell.smell.*;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;

public abstract sealed class AbstractSmell permits
    AssertionRoulette, ConditionalTestLogic, ConstructorInitialization,
    DefaultTest, DependentTest, DuplicateAssert, EagerTest, EmptyTest,
    ExceptionCatchingThrowing, ForTestOnly, GeneralFixture, IgnoredTest,
    IndirectTest, LazyTest, MagicNumberTest, MysteryGuest, PrintStatement,
    RedundantAssertion, ResourceOptimism, SensitiveEquality, SleepyTest,
    TestCodeDuplication, TestRunWar, UnknownTest, VerboseTest {
    private final String smellName;
    protected final List<SmellyElement> smellyElementList;
    protected VoidVisitorAdapter<Void> classVisitor;

    public AbstractSmell(String smellName) {
        this.smellName = smellName;
        this.smellyElementList = new ArrayList<>();
    }

    /**
     * Returns the set of analyzed elements (i.e. test methods)
     */
    public List<SmellyElement> getSmellyElements(){return smellyElementList;}

    /**
     * Returns true if any of the elements has a smell
     */
    public boolean getHasSmell() {return smellyElementList.stream().anyMatch(SmellyElement::getHasSmell);}

    /**
     * Returns number of smell
     */
    public long getHasSmellCount() { return smellyElementList.stream().filter(SmellyElement::getHasSmell).count();}

    /**
     * Test Smell Name
     */
    public String getSmellName(){return smellName;}

    public abstract void runAnalysis(CompilationUnit testFileCompilationUnit,CompilationUnit productionFileCompilationUnit, String testFileName, String productionFileName) throws FileNotFoundException;

    @SuppressWarnings("unchecked")
    public ArrayList<SmellyElement> list() {
        return (ArrayList<SmellyElement>) smellyElementList;
    }
}
