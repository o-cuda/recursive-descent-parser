package com.parser.logicexpander.service.parser;

import java.util.Set;

/**
 * Base interface for AST nodes representing logical expressions.
 * Supports efficient verification without generating all solutions.
 */
public interface ASTNode {

    /**
     * Check if any of the candidate solutions is valid for this node.
     * Returns true as soon as a match is found (early exit optimization).
     *
     * @param candidates Set of candidate solution strings to check
     * @return true if any candidate is valid, false otherwise
     */
    boolean containsAny(Set<String> candidates);

    /**
     * Get the total number of solutions this node would generate.
     * Used for logging and metrics.
     *
     * @return total number of solutions
     */
    int size();
}
