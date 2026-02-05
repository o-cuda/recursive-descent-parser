package com.parser.logicexpander.service.parser;

/**
 * Represents a token in the logical expression.
 * A token consists of a type and the actual text value from the input.
 */
public class Token {

    /**
     * The type of this token
     */
    private TokenType type;

    /**
     * The actual text value of this token from the input
     */
    private String value;

    /**
     * Constructor for Token
     */
    public Token(TokenType type, String value) {
        this.type = type;
        this.value = value;
    }

    /**
     * Default constructor (required for serialization)
     */
    public Token() {
    }

    public TokenType getType() {
        return type;
    }

    public void setType(TokenType type) {
        this.type = type;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    /**
     * Factory method to create a VARIABLE token
     */
    public static Token variable(String value) {
        return new Token(TokenType.VARIABLE, value);
    }

    /**
     * Factory method to create an AND token
     */
    public static Token and() {
        return new Token(TokenType.AND, "AND");
    }

    /**
     * Factory method to create an XOR token
     */
    public static Token xor() {
        return new Token(TokenType.XOR, "XOR");
    }

    /**
     * Factory method to create a NOT token
     */
    public static Token not() {
        return new Token(TokenType.NOT, "NOT");
    }

    /**
     * Factory method to create a LEFT_PAREN token
     */
    public static Token leftParen() {
        return new Token(TokenType.LEFT_PAREN, "(");
    }

    /**
     * Factory method to create a RIGHT_PAREN token
     */
    public static Token rightParen() {
        return new Token(TokenType.RIGHT_PAREN, ")");
    }

    /**
     * Factory method to create an EOF token
     */
    public static Token eof() {
        return new Token(TokenType.EOF, "");
    }

    /**
     * Factory method to create an INVALID token
     */
    public static Token invalid(String value) {
        return new Token(TokenType.INVALID, value);
    }
}
