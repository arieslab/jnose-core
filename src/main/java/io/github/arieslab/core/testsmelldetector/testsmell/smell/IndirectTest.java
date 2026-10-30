package io.github.arieslab.core.testsmelldetector.testsmell.smell;

import io.github.arieslab.core.testsmelldetector.testsmell.*;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.expr.NameExpr;
import com.github.javaparser.ast.expr.ObjectCreationExpr;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Detects the 'Indirect Test' test smell.
 * An Indirect Test occurs when a test method in a test class does not directly interact with or assert
 * on its primary System Under Test (SUT - the production class corresponding to the test class),
 * but instead tests other secondary objects or collaborators indirectly.
 */
public final class IndirectTest extends AbstractSmell {

    private String productionClassName;
    private final List<MethodUsage> smellyInstances;

    public IndirectTest() {
        super("Indirect Test");
        this.smellyInstances = new ArrayList<>();
    }

    @Override
    public void runAnalysis(CompilationUnit testFileCompilationUnit,
                            CompilationUnit productionFileCompilationUnit,
                            String testFileName,
                            String productionFileName) throws FileNotFoundException {
        if (productionFileCompilationUnit == null) {
            throw new FileNotFoundException("Production file compilation unit required for Indirect Test");
        }

        // Find primary production class name
        productionClassName = null;
        for (var type : productionFileCompilationUnit.getTypes()) {
            if (type instanceof ClassOrInterfaceDeclaration cid && cid.isPublic()) {
                productionClassName = cid.getNameAsString();
                break;
            }
        }
        if (productionClassName == null && !productionFileCompilationUnit.getTypes().isEmpty()) {
            productionClassName = productionFileCompilationUnit.getTypes().get(0).getNameAsString();
        }

        if (productionClassName == null || productionClassName.isEmpty()) {
            return;
        }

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
        private boolean interactsWithSUT = false;
        private boolean hasAssertionOrExecution = false;
        private final Set<String> sutVariables = new HashSet<>();

        @Override
        public void visit(MethodDeclaration n, Void arg) {
            if (Util.isValidTestMethod(n)) {
                currentMethod = n;
                interactsWithSUT = false;
                hasAssertionOrExecution = false;
                sutVariables.clear();

                super.visit(n, arg);

                // If test has assertions/calls but zero interaction with the production class SUT
                if (hasAssertionOrExecution && !interactsWithSUT) {
                    var rangeStr = n.getRange().map(r -> r.begin.line + "-" + r.end.line).orElse("");
                    smellyInstances.add(new MethodUsage(currentMethod.getNameAsString(), "", rangeStr));
                }

                currentMethod = null;
                sutVariables.clear();
            }
        }

        @Override
        public void visit(VariableDeclarator n, Void arg) {
            super.visit(n, arg);
            if (currentMethod != null) {
                if (productionClassName.equals(n.getType().asString())) {
                    sutVariables.add(n.getNameAsString());
                    interactsWithSUT = true;
                }
            }
        }

        @Override
        public void visit(ObjectCreationExpr n, Void arg) {
            super.visit(n, arg);
            if (currentMethod != null) {
                hasAssertionOrExecution = true;
                if (productionClassName.equals(n.getType().asString())) {
                    interactsWithSUT = true;
                }
            }
        }

        @Override
        public void visit(MethodCallExpr n, Void arg) {
            super.visit(n, arg);
            if (currentMethod != null) {
                String methodName = n.getNameAsString();
                if (methodName.startsWith("assert") || methodName.startsWith("fail") || methodName.startsWith("check")) {
                    hasAssertionOrExecution = true;
                } else {
                    hasAssertionOrExecution = true;
                }

                if (n.getScope().isPresent() && n.getScope().get() instanceof NameExpr nameExpr) {
                    String scope = nameExpr.getNameAsString();
                    if (productionClassName.equals(scope) || sutVariables.contains(scope)) {
                        interactsWithSUT = true;
                    }
                }
            }
        }
    }
}
