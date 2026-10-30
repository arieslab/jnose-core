package io.github.arieslab.core.testsmelldetector.testsmell.smell;

import io.github.arieslab.core.testsmelldetector.testsmell.*;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.stmt.Statement;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;

import java.io.FileNotFoundException;
import java.util.*;

/**
 * Detects the 'Test Code Duplication' test smell.
 * This smell occurs when multiple test methods within a test class contain duplicated
 * sequences of statements (e.g. cloned test setup, boilerplate arrangement, or identical
 * assertion blocks) without extracting them into reusable helper methods or fixtures.
 */
public final class TestCodeDuplication extends AbstractSmell {

    private static final int MIN_CONSECUTIVE_DUPLICATE_STATEMENTS = 3;

    private final List<MethodUsage> smellyInstances = new ArrayList<>();

    public TestCodeDuplication() {
        super("Test Code Duplication");
    }

    @Override
    public void runAnalysis(CompilationUnit testFileCompilationUnit,
                            CompilationUnit productionFileCompilationUnit,
                            String testFileName,
                            String productionFileName) throws FileNotFoundException {
        smellyInstances.clear();

        List<MethodDeclaration> testMethods = new ArrayList<>();
        testFileCompilationUnit.accept(new VoidVisitorAdapter<Void>() {
            @Override
            public void visit(MethodDeclaration md, Void arg) {
                super.visit(md, arg);
                if (Util.isValidTestMethod(md) && md.getBody().isPresent()) {
                    testMethods.add(md);
                }
            }
        }, null);

        if (testMethods.size() < 2) {
            return;
        }

        // Map method to normalized statements
        Map<MethodDeclaration, List<NormalizedStmt>> methodStatements = new LinkedHashMap<>();
        for (var md : testMethods) {
            List<NormalizedStmt> stmts = new ArrayList<>();
            for (Statement s : md.getBody().get().getStatements()) {
                String normalized = s.toString().replaceAll("\\s+", " ").trim();
                int line = s.getRange().map(r -> r.begin.line).orElse(0);
                stmts.add(new NormalizedStmt(normalized, line));
            }
            methodStatements.put(md, stmts);
        }

        Map<MethodDeclaration, Set<String>> methodFlaggedRanges = new LinkedHashMap<>();

        for (int i = 0; i < testMethods.size(); i++) {
            var m1 = testMethods.get(i);
            var stmts1 = methodStatements.get(m1);
            if (stmts1 == null || stmts1.isEmpty()) continue;

            for (int j = i + 1; j < testMethods.size(); j++) {
                var m2 = testMethods.get(j);
                var stmts2 = methodStatements.get(m2);
                if (stmts2 == null || stmts2.isEmpty()) continue;

                // Find longest common consecutive sequences of >= 3 statements
                findDuplicateSequences(m1, stmts1, m2, stmts2, methodFlaggedRanges);
            }
        }

        methodFlaggedRanges.forEach((md, ranges) -> {
            if (!ranges.isEmpty()) {
                var rangeStr = String.join(",", ranges);
                TestMethod testMethod = new TestMethod(md.getNameAsString());
                testMethod.setRange(rangeStr);
                testMethod.setHasSmell(true);
                smellyElementList.add(testMethod);
            }
        });
    }

    private void findDuplicateSequences(MethodDeclaration m1, List<NormalizedStmt> stmts1,
                                        MethodDeclaration m2, List<NormalizedStmt> stmts2,
                                        Map<MethodDeclaration, Set<String>> methodFlaggedRanges) {
        int len1 = stmts1.size();
        int len2 = stmts2.size();

        for (int start1 = 0; start1 < len1; start1++) {
            for (int start2 = 0; start2 < len2; start2++) {
                int matchLen = 0;
                while (start1 + matchLen < len1 && start2 + matchLen < len2 &&
                        stmts1.get(start1 + matchLen).text().equals(stmts2.get(start2 + matchLen).text())) {
                    matchLen++;
                }

                if (matchLen >= MIN_CONSECUTIVE_DUPLICATE_STATEMENTS ||
                        (matchLen >= 2 && matchLen == len1 && matchLen == len2)) {
                    int begin1 = stmts1.get(start1).line();
                    int end1 = stmts1.get(start1 + matchLen - 1).line();
                    int begin2 = stmts2.get(start2).line();
                    int end2 = stmts2.get(start2 + matchLen - 1).line();

                    methodFlaggedRanges.computeIfAbsent(m1, _ -> new LinkedHashSet<>()).add(begin1 + "-" + end1);
                    methodFlaggedRanges.computeIfAbsent(m2, _ -> new LinkedHashSet<>()).add(begin2 + "-" + end2);
                }
            }
        }
    }

    public ArrayList<SmellyElement> list() {
        return (ArrayList<SmellyElement>) smellyElementList;
    }

    private record NormalizedStmt(String text, int line) {}
}
