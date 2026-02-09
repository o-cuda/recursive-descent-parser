package com.parser.logicexpander.service.parser;

import java.util.Set;

/**
 * AST node representing a single variable.
 */
public class VariableNode implements ASTNode {

    private final String variable;

    public VariableNode(String variable) {
        this.variable = variable;
    }

    @Override
    public boolean containsAny(Set<String> candidates) {
        // A variable node matches if the candidate equals this variable
        return candidates.contains(variable);
    }

    @Override
    public int size() {
        return 1;
    }

    public String getVariable() {
        return variable;
    }
}
