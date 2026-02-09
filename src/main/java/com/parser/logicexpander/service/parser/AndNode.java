package com.parser.logicexpander.service.parser;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * AST node representing an AND operation.
 * A candidate is valid if it's the concatenation of a left and right solution.
 */
public class AndNode implements ASTNode {

    private final ASTNode left;
    private final ASTNode right;

    public AndNode(ASTNode left, ASTNode right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public boolean containsAny(Set<String> candidates) {
        // For AND, we need to check if any candidate matches "left and right"
        // A candidate matches if it can be split into parts where:
        // - the parts are valid for their respective nodes

        for (String candidate : candidates) {
            if (matchesAnd(candidate)) {
                return true; // Early exit on first match
            }
        }
        return false;
    }

    /**
     * Check if a candidate string matches "left and right" pattern.
     * Handles nested AND expressions correctly.
     */
    private boolean matchesAnd(String candidate) {
        // Split by " and " and try all possible partitions
        List<String> parts = splitByAnd(candidate);

        // Try each possible split point
        // For example, "a and b and c" could be:
        // - "a" | "b and c" (if this is a left-nested AND)
        // - "a and b" | "c" (if we want to match against right as single value)
        // We need to try all possibilities

        for (int i = 1; i < parts.size(); i++) {
            // Split: parts[0..i-1] and parts[i..n-1]

            // Build left part string
            String leftPart = String.join(" and ", parts.subList(0, i));
            // Build right part string
            String rightPart = String.join(" and ", parts.subList(i, parts.size()));

            // Check if left part matches left node
            if (left.containsAny(Set.of(leftPart))) {
                // Check if right part matches right node
                if (right.containsAny(Set.of(rightPart))) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Split a string by " and " and return the parts.
     */
    private List<String> splitByAnd(String s) {
        List<String> parts = new ArrayList<>();
        int start = 0;
        while (true) {
            int idx = s.indexOf(" and ", start);
            if (idx == -1) {
                parts.add(s.substring(start));
                break;
            }
            parts.add(s.substring(start, idx));
            start = idx + 5; // " and ".length()
        }
        return parts;
    }

    @Override
    public int size() {
        return left.size() * right.size();
    }
}
