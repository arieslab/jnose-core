package io.github.arieslab.test.fixtures;

public class ForTestOnlyClassFixture {

    public String regularMethod() {
        return "regular";
    }

    public void resetInternalStateForTesting() {
        // Method dedicated for testing
    }
}
