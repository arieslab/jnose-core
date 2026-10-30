package io.github.arieslab.core.testsmelldetector.testsmell.smell;

import io.github.arieslab.core.testsmelldetector.testsmell.*;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Detects the 'For Test Only' test smell.
 * This smell occurs when production code exposes hooks, relaxed visibility, or special methods/constructors
 * specifically for testing purposes (e.g. annotated with @VisibleForTesting, @TestOnly, or named *ForTest),
 * violating encapsulation.
 */
public final class ForTestOnly extends AbstractSmell {

    private static final Set<String> TEST_ONLY_ANNOTATIONS = Set.of(
            "VisibleForTesting", "TestOnly", "ForTesting", "VisibleForTests"
    );

    private final Set<String> testOnlyProductionMethods = new HashSet<>();
    private final List<MethodUsage> smellyInstances = new ArrayList<>();

    public ForTestOnly() {
        super("For Test Only");
    }

    @Override
    public void runAnalysis(CompilationUnit testFileCompilationUnit,
                            CompilationUnit productionFileCompilationUnit,
                            String testFileName,
                            String productionFileName) throws FileNotFoundException {
        testOnlyProductionMethods.clear();
        smellyInstances.clear();

        // 1. Scan production file for test-only declarations
        if (productionFileCompilationUnit != null) {
            productionFileCompilationUnit.accept(new VoidVisitorAdapter<Void>() {
                @Override
                public void visit(MethodDeclaration md, Void arg) {
                    super.visit(md, arg);
                    boolean isTestOnly = false;
                    for (var ann : md.getAnnotations()) {
                        String name = ann.getNameAsString();
                        if (TEST_ONLY_ANNOTATIONS.stream().anyMatch(name::contains)) {
                            isTestOnly = true;
                            break;
                        }
                    }
                    String methodName = md.getNameAsString();
                    if (methodName.endsWith("ForTest") || methodName.endsWith("ForTesting") ||
                            methodName.startsWith("forTest") || methodName.startsWith("forTesting")) {
                        isTestOnly = true;
                    }
                    if (isTestOnly) {
                        testOnlyProductionMethods.add(methodName);
                    }
                }
            }, null);
        }

        // 2. Scan test methods to see if they invoke test-only methods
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
                String methodName = n.getNameAsString();
                boolean matches = testOnlyProductionMethods.contains(methodName) ||
                        methodName.endsWith("ForTest") ||
                        methodName.endsWith("ForTesting") ||
                        methodName.startsWith("forTest") ||
                        methodName.startsWith("forTesting");

                if (matches) {
                    n.getRange().ifPresent(r -> flaggedRanges.add(r.begin.line + "-" + r.end.line));
                }
            }
        }
    }
}
