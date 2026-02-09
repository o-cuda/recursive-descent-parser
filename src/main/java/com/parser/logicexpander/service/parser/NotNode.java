package com.parser.logicexpander.service.parser;

import java.util.Set;

/**
 * AST node representing a NOT operation.
 * A candidate is valid if it has "NOT " prefix and the rest is valid for the operand.
 */
public class NotNode implements ASTNode {

    private final ASTNode operand;

    public NotNode(ASTNode operand) {
        this.operand = operand;
    }

    @Override
    public boolean containsAny(Set<String> candidates) {
        // For NOT, a candidate matches if it starts with "NOT " and the rest matches the operand
        for (String candidate : candidates) {
            if (candidate.startsWith("NOT ")) {
                String remaining = candidate.substring(4); // Remove "NOT "
                if (operand.containsAny(Set.of(remaining))) {
                    return true; // Early exit on first match
                }
            }
        }
        return false;
    }

    @Override
    public int size() {
        return operand.size();
    }
}
