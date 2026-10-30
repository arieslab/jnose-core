package io.github.arieslab.core.testsmelldetector.testsmell.smell;

import io.github.arieslab.core.testsmelldetector.testsmell.*;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.*;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Detects the 'Test Run War' test smell.
 * A Test Run War occurs when test methods access or modify shared global state,
 * system properties, or external resources (e.g. hardcoded files) without isolation,
 * causing test race conditions or transient failures when run concurrently.
 */
public final class TestRunWar extends AbstractSmell {

    private static final Set<String> SYSTEM_MUTATING_METHODS = Set.of(
            "setProperty", "setProperties", "clearProperty",
            "setIn", "setOut", "setErr"
    );

    private static final Set<String> SHARED_FILE_WRITERS = Set.of(
            "FileWriter", "FileOutputStream", "RandomAccessFile"
    );

    private final List<MethodUsage> smellyInstances;

    public TestRunWar() {
        super("Test Run War");
        this.smellyInstances = new ArrayList<>();
    }

    @Override
    public void runAnalysis(CompilationUnit testFileCompilationUnit,
                            CompilationUnit productionFileCompilationUnit,
                            String testFileName,
                            String productionFileName) throws FileNotFoundException {
        classVisitor = new ClassVisitor();
        classVisitor.visit(testFileCompilationUnit, null);

        for (var method : smellyInstances) {
            TestMethod testMethod = new TestMethod(method.getTestMethodName());
            testMethod.setRange(method.getRange());
            testMethod.setHasSmell(true);
            smellyElementList.add(testMethod);
        }
    }

    public ArrayList<SmellyElement> list() {
        return (ArrayList<SmellyElement>) smellyElementList;
    }

    private class ClassVisitor extends VoidVisitorAdapter<Void> {
        private MethodDeclaration currentMethod = null;
        private final List<String> flaggedRanges = new ArrayList<>();

        @Override
        public void visit(MethodDeclaration n, Void arg) {
            if (Util.isValidTestMethod(n)) {
                currentMethod = n;
                flaggedRanges.clear();
                super.visit(n, arg);

                if (!flaggedRanges.isEmpty()) {
                    var rangeStr = String.join(",", flaggedRanges);
                    smellyInstances.add(new MethodUsage(currentMethod.getNameAsString(), "", rangeStr));
                }

                currentMethod = null;
                flaggedRanges.clear();
            }
        }

        @Override
        public void visit(MethodCallExpr n, Void arg) {
            super.visit(n, arg);
            if (currentMethod != null) {
                // Check System property or stream mutation (e.g. System.setProperty)
                if (SYSTEM_MUTATING_METHODS.contains(n.getNameAsString())) {
                    if (n.getScope().isPresent() && n.getScope().get() instanceof NameExpr nameExpr) {
                        if ("System".equals(nameExpr.getNameAsString())) {
                            n.getRange().ifPresent(r -> flaggedRanges.add(r.begin.line + "-" + r.end.line));
                        }
                    }
                }
            }
        }

        @Override
        public void visit(ObjectCreationExpr n, Void arg) {
            super.visit(n, arg);
            if (currentMethod != null) {
                String typeName = n.getType().asString();
                if (SHARED_FILE_WRITERS.contains(typeName)) {
                    n.getRange().ifPresent(r -> flaggedRanges.add(r.begin.line + "-" + r.end.line));
                }
            }
        }

        @Override
        public void visit(AssignExpr n, Void arg) {
            super.visit(n, arg);
            if (currentMethod != null) {
                // Check mutation of static fields: e.g. SomeClass.staticField = ...
                if (n.getTarget() instanceof FieldAccessExpr fieldAccess) {
                    if (fieldAccess.getScope() instanceof NameExpr nameExpr) {
                        String scopeName = nameExpr.getNameAsString();
                        // If scope starts with uppercase, it is typically a class name (static field mutation)
                        if (!scopeName.isEmpty() && Character.isUpperCase(scopeName.charAt(0)) && !"this".equals(scopeName)) {
                            n.getRange().ifPresent(r -> flaggedRanges.add(r.begin.line + "-" + r.end.line));
                        }
                    }
                }
            }
        }
    }
}
