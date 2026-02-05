package com.parser.logicexpander.service.parser;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Tokenizer for logical expressions.
 * Breaks down the input string into individual tokens for parsing.
 * Handles variables enclosed in curly braces, operators, and parentheses.
 */
public class Tokenizer {

    private static final Logger log = LoggerFactory.getLogger(Tokenizer.class);

    private final String input;
    private int position = 0;

    public Tokenizer(String input) {
        this.input = input != null ? input.trim() : "";
        log.debug("Tokenizer initialized with input: {}", this.input);
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    /**
     * Tokenize the entire input string and return a list of tokens
     */
    public List<Token> tokenize() {
        List<Token> tokens = new ArrayList<>();

        while (position < input.length()) {
            skipWhitespace();

            if (position >= input.length()) {
                break;
            }

            char current = input.charAt(position);

            // Handle curly braces
            if (current == '{') {
                tokens.add(tokenizeVariable());
            } else if (current == '(') {
                tokens.add(Token.leftParen());
                position++;
                log.debug("Tokenized: LEFT_PAREN");
            } else if (current == ')') {
                tokens.add(Token.rightParen());
                position++;
                log.debug("Tokenized: RIGHT_PAREN");
            }
            // Handle alphabetic characters (operators)
            else if (Character.isLetter(current)) {
                tokens.add(tokenizeWord());
            }
            // Handle unexpected characters
            else {
                log.warn("Unexpected character at position {}: '{}'", position, current);
                position++;
            }
        }

        tokens.add(Token.eof());
        log.info("Tokenization complete. Total tokens: {}", tokens.size());
        return tokens;
    }

    /**
     * Tokenize a variable enclosed in curly braces
     */
    private Token tokenizeVariable() {
        int start = position;
        position++; // Skip opening brace

        StringBuilder variableName = new StringBuilder();
        while (position < input.length() && input.charAt(position) != '}') {
            variableName.append(input.charAt(position));
            position++;
        }

        if (position < input.length() && input.charAt(position) == '}') {
            position++; // Skip closing brace
            String varName = variableName.toString().trim();
            log.debug("Tokenized variable: {}", varName);
            return Token.variable(varName);
        }

        log.error("Unclosed curly brace at position {}", start);
        return Token.invalid("{");
    }

    /**
     * Tokenize a word (operator or keyword)
     */
    private Token tokenizeWord() {
        int start = position;
        StringBuilder word = new StringBuilder();

        while (position < input.length() && Character.isLetter(input.charAt(position))) {
            word.append(input.charAt(position));
            position++;
        }

        String wordStr = word.toString().toUpperCase();

        Token token = switch (wordStr) {
            case "AND" -> Token.and();
            case "XOR" -> Token.xor();
            case "NOT" -> Token.not();
            default -> {
                log.warn("Unknown word at position {}: {}", start, wordStr);
                yield Token.invalid(wordStr);
            }
        };

        log.debug("Tokenized word: {} -> {}", wordStr, token.getType());
        return token;
    }

    /**
     * Skip whitespace characters
     */
    private void skipWhitespace() {
        while (position < input.length() && Character.isWhitespace(input.charAt(position))) {
            position++;
        }
    }

    /**
     * Check if there are more tokens to read
     */
    public boolean hasMore() {
        return position < input.length();
    }
}
