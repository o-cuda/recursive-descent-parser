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
            // Handle alphabetic characters - should only be operators (AND, XOR, NOT)
            // Variables MUST be enclosed in curly braces
            else if (Character.isLetter(current)) {
                tokens.add(tokenizeWord());
            }
            // Handle unexpected characters (like standalone '}' without opening '{')
            else if (current == '}') {
                throw new RecursiveDescentParser.ParseException(
                        "Boolean variable must start with '{'. Found closing '}' without opening '{' at position " + position
                );
            }
            // Handle other unexpected characters
            else {
                throw new RecursiveDescentParser.ParseException(
                        "Unexpected character '" + current + "' at position " + position
                );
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
            char c = input.charAt(position);
            // Check for invalid characters (opening brace)
            if (c == '{') {
                throw new RecursiveDescentParser.ParseException(
                        "Boolean variable cannot contain '{' at position " + position
                );
            }
            variableName.append(c);
            position++;
        }

        if (position < input.length() && input.charAt(position) == '}') {
            position++; // Skip closing brace
            String varName = variableName.toString().trim();
            if (varName.isEmpty()) {
                throw new RecursiveDescentParser.ParseException(
                        "Boolean variable cannot be empty at position " + start
                );
            }
            String varWithBraces = "{" + varName + "}";
            log.debug("Tokenized variable: {}", varWithBraces);
            return Token.variable(varWithBraces);
        }

        throw new RecursiveDescentParser.ParseException(
                "Unclosed curly brace for variable starting at position " + start
        );
    }

    /**
     * Tokenize a word (operator or keyword)
     * Variables MUST be enclosed in curly braces, so any other word is an error
     */
    private Token tokenizeWord() {
        int start = position;
        StringBuilder word = new StringBuilder();

        // Read alphanumeric characters (letters and digits)
        while (position < input.length()) {
            char c = input.charAt(position);
            if (Character.isLetterOrDigit(c) || c == '_') {
                word.append(c);
                position++;
            } else {
                break;
            }
        }

        String wordStr = word.toString();

        Token token = switch (wordStr.toUpperCase()) {
            case "AND" -> Token.and();
            case "XOR" -> Token.xor();
            case "NOT" -> Token.not();
            default -> {
                throw new RecursiveDescentParser.ParseException(
                        "Boolean variable '" + wordStr + "' at position " + start + " must be enclosed in curly braces. Example: {" + wordStr + "}"
                );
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
