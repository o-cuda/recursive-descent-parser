package com.parser.logicexpander.service.parser;

import java.util.HashSet;
import java.util.Set;

/**
 * AST node representing an XOR operation (symmetric difference).
 * A candidate is valid if it's in left OR right, but NOT in both.
 */
public class XorNode implements ASTNode {

    private final ASTNode left;
    private final ASTNode right;

    public XorNode(ASTNode left, ASTNode right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public boolean containsAny(Set<String> candidates) {
        // For XOR, a candidate is valid if:
        // - it's in left XOR right (symmetric difference)
        // We can check this without generating all solutions

        for (String candidate : candidates) {
            boolean inLeft = left.containsAny(Set.of(candidate));
            boolean inRight = right.containsAny(Set.of(candidate));

            // XOR: valid if in exactly one side (not both, not neither)
            if (inLeft ^ inRight) {
                return true; // Early exit on first match
            }
        }
        return false;
    }

    @Override
    public int size() {
        // XOR size = |left| + |right| - 2 * |intersection|
        // We can't easily compute intersection without generating solutions
        // So we return the maximum possible size
        return left.size() + right.size();
    }
}
