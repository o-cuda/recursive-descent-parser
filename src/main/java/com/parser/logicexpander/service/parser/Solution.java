package com.parser.logicexpander.service.parser;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Represents a set of solutions from parsing a logical expression.
 * A solution is a combination of variable values that satisfies the expression.
 */
public class Solution {

    /**
     * Set of solution strings
     */
    private Set<String> solutions;

    /**
     * Create an empty solution set
     */
    public Solution() {
        this.solutions = new HashSet<>();
    }

    /**
     * Create a solution with an existing set
     */
    public Solution(Set<String> solutions) {
        this.solutions = solutions != null ? solutions : new HashSet<>();
    }

    public Set<String> getSolutions() {
        return solutions;
    }

    public void setSolutions(Set<String> solutions) {
        this.solutions = solutions;
    }

    /**
     * Create a solution with a single value
     */
    public static Solution single(String value) {
        Solution solution = new Solution();
        solution.solutions.add(value);
        return solution;
    }

    /**
     * Create a negated solution (NOT operation)
     * Negates each solution by prepending "NOT "
     */
    public static Solution negate(Solution solution) {
        Solution result = new Solution();
        for (String s : solution.solutions) {
            result.solutions.add("NOT " + s);
        }
        return result;
    }

    /**
     * Perform AND operation (Cartesian Product)
     * Combines every solution from left with every solution from right
     */
    public static Solution and(Solution left, Solution right) {
        Solution result = new Solution();
        for (String leftSolution : left.solutions) {
            for (String rightSolution : right.solutions) {
                result.solutions.add(leftSolution + " and " + rightSolution);
            }
        }
        return result;
    }

    /**
     * Perform XOR operation (Exclusive OR)
     * Returns solutions that are in left OR right, but NOT in both.
     * Result = (Left ∪ Right) - (Left ∩ Right)
     */
    public static Solution xor(Solution left, Solution right) {
        Solution result = new Solution();

        // Find intersection (solutions present in both)
        Set<String> intersection = new HashSet<>(left.solutions);
        intersection.retainAll(right.solutions);

        // Find union (all solutions)
        Set<String> union = new HashSet<>(left.solutions);
        union.addAll(right.solutions);

        // Remove intersection from union
        for (String solution : union) {
            if (!intersection.contains(solution)) {
                result.solutions.add(solution);
            }
        }

        return result;
    }

    /**
     * Convert solution set to a sorted list
     */
    public List<String> toList() {
        return solutions.stream()
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * Get the number of solutions
     */
    public int size() {
        return solutions.size();
    }

    /**
     * Check if solution set is empty
     */
    public boolean isEmpty() {
        return solutions.isEmpty();
    }

    /**
     * Check if the solution set contains a specific solution string
     * O(1) average time complexity due to HashSet
     */
    public boolean contains(String solution) {
        return solutions.contains(solution);
    }

    /**
     * Check if any solution from another solution set is contained in this set
     * Returns true if there's any overlap
     */
    public boolean containsAny(Solution other) {
        return solutions.stream().anyMatch(other.solutions::contains);
    }
}
