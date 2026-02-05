package com.parser.logicexpander.service.parser;

/**
 * Enumeration of token types for the logical expression tokenizer.
 * Represents the different types of tokens that can appear in a logical expression.
 */
public enum TokenType {

    /**
     * Variable enclosed in curly braces, e.g., {pezzo1}
     */
    VARIABLE,

    /**
     * AND operator
     */
    AND,

    /**
     * XOR (exclusive OR) operator
     */
    XOR,

    /**
     * NOT operator
     */
    NOT,

    /**
     * Left parenthesis
     */
    LEFT_PAREN,

    /**
     * Right parenthesis
     */
    RIGHT_PAREN,

    /**
     * Left curly brace
     */
    LEFT_BRACE,

    /**
     * Right curly brace
     */
    RIGHT_BRACE,

    /**
     * End of input
     */
    EOF,

    /**
     * Invalid token
     */
    INVALID
}
