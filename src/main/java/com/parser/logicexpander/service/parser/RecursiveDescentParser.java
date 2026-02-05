package com.parser.logicexpander.service.parser;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Recursive Descent Parser for logical expressions.
 * Parses expressions containing AND, XOR, NOT operators, variables, and parentheses.
 * <p>
 * Grammar:
 * expression ::= xorExpression
 * xorExpression ::= andExpression (XOR andExpression)*
 * andExpression ::= notExpression (AND notExpression)*
 * notExpression ::= NOT notExpression | primaryExpression
 * primaryExpression ::= VARIABLE | LEFT_PAREN expression RIGHT_PAREN
 */
public class RecursiveDescentParser {

    private static final Logger log = LoggerFactory.getLogger(RecursiveDescentParser.class);

    private final List<Token> tokens;
    private int current = 0;

    public RecursiveDescentParser(List<Token> tokens) {
        this.tokens = tokens;
        log.info("Parser initialized with {} tokens", tokens.size());
    }

    /**
     * Parse the token list and return the solution set
     */
    public Solution parse() {
        log.info("Starting parse operation");
        Solution result = parseExpression();
        log.info("Parse complete. Generated {} solutions", result.size());
        return result;
    }

    /**
     * Parse an expression (entry point)
     * expression ::= xorExpression
     */
    private Solution parseExpression() {
        return parseXorExpression();
    }

    /**
     * Parse XOR expressions (lowest precedence)
     * xorExpression ::= andExpression (XOR andExpression)*
     */
    private Solution parseXorExpression() {
        log.debug("Parsing XOR expression");
        Solution left = parseAndExpression();

        while (match(TokenType.XOR)) {
            log.debug("Found XOR operator");
            advance(); // Consume XOR
            Solution right = parseAndExpression();
            left = Solution.xor(left, right);
            log.debug("XOR operation result: {} solutions", left.size());
        }

        return left;
    }

    /**
     * Parse AND expressions (medium precedence)
     * andExpression ::= notExpression (AND notExpression)*
     */
    private Solution parseAndExpression() {
        log.debug("Parsing AND expression");
        Solution left = parseNotExpression();

        while (match(TokenType.AND)) {
            log.debug("Found AND operator");
            advance(); // Consume AND
            Solution right = parseNotExpression();
            left = Solution.and(left, right);
            log.debug("AND operation result: {} solutions", left.size());
        }

        return left;
    }

    /**
     * Parse NOT expressions (highest precedence)
     * notExpression ::= NOT notExpression | primaryExpression
     */
    private Solution parseNotExpression() {
        log.debug("Parsing NOT expression");

        if (match(TokenType.NOT)) {
            log.debug("Found NOT operator");
            advance(); // Consume NOT
            Solution operand = parseNotExpression();
            Solution result = Solution.negate(operand);
            log.debug("NOT operation result: {} solutions", result.size());
            return result;
        }

        return parsePrimaryExpression();
    }

    /**
     * Parse primary expressions (variables and parenthesized expressions)
     * primaryExpression ::= VARIABLE | LEFT_PAREN expression RIGHT_PAREN
     */
    private Solution parsePrimaryExpression() {
        log.debug("Parsing primary expression");

        if (match(TokenType.VARIABLE)) {
            Token varToken = advance();
            log.debug("Found variable: {}", varToken.getValue());
            return Solution.single(varToken.getValue());
        }

        if (match(TokenType.LEFT_PAREN)) {
            log.debug("Found left parenthesis, parsing nested expression");
            advance(); // Consume '('
            Solution expression = parseExpression();
            consume(TokenType.RIGHT_PAREN, "Expected ')' after expression");
            log.debug("Completed parsing parenthesized expression");
            return expression;
        }

        Token currentToken = peek();
        throw new ParseException(
            "Expected variable or '(', found: " + (currentToken != null ? currentToken.getType() : "EOF")
        );
    }

    /**
     * Check if the current token matches the given type
     */
    private boolean match(TokenType type) {
        if (isAtEnd()) {
            return false;
        }
        return peek().getType() == type;
    }

    /**
     * Consume and return the current token
     */
    private Token advance() {
        if (!isAtEnd()) {
            current++;
        }
        return tokens.get(current - 1);
    }

    /**
     * Return the current token without consuming it
     */
    private Token peek() {
        if (current >= tokens.size()) {
            return null;
        }
        return tokens.get(current);
    }

    /**
     * Consume the current token if it matches the expected type, otherwise throw an error
     */
    private Token consume(TokenType type, String message) {
        if (check(type)) {
            return advance();
        }
        throw new ParseException(message);
    }

    /**
     * Check if the current token is of the given type
     */
    private boolean check(TokenType type) {
        if (isAtEnd()) {
            return false;
        }
        return peek().getType() == type;
    }

    /**
     * Check if we've reached the end of the token list
     */
    private boolean isAtEnd() {
        return current < tokens.size() && tokens.get(current).getType() == TokenType.EOF;
    }

    /**
     * Custom exception for parsing errors
     */
    public static class ParseException extends RuntimeException {
        public ParseException(String message) {
            super(message);
        }
    }
}
