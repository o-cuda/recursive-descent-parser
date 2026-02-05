package com.parser.logicexpander.service.parser;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the RecursiveDescentParser
 */
class RecursiveDescentParserTest {

    @Test
    void testSimpleVariable() {
        Tokenizer tokenizer = new Tokenizer("{pezzo1}");
        List<Token> tokens = tokenizer.tokenize();
        RecursiveDescentParser parser = new RecursiveDescentParser(tokens);
        Solution result = parser.parse();

        assertEquals(1, result.size());
        assertTrue(result.getSolutions().contains("pezzo1"));
    }

    @Test
    void testAndExpression() {
        Tokenizer tokenizer = new Tokenizer("{pezzo1} AND {pezzo2}");
        List<Token> tokens = tokenizer.tokenize();
        RecursiveDescentParser parser = new RecursiveDescentParser(tokens);
        Solution result = parser.parse();

        assertEquals(1, result.size());
        assertTrue(result.getSolutions().contains("pezzo1 and pezzo2"));
    }

    @Test
    void testXorExpression() {
        // XOR of two different variables should produce both
        Tokenizer tokenizer = new Tokenizer("{pezzo1} XOR {pezzo2}");
        List<Token> tokens = tokenizer.tokenize();
        RecursiveDescentParser parser = new RecursiveDescentParser(tokens);
        Solution result = parser.parse();

        assertEquals(2, result.size());
        assertTrue(result.getSolutions().contains("pezzo1"));
        assertTrue(result.getSolutions().contains("pezzo2"));
    }

    @Test
    void testXorWithSameVariable() {
        // XOR of same variable should produce empty set (intersection removed)
        Tokenizer tokenizer = new Tokenizer("{pezzo1} XOR {pezzo1}");
        List<Token> tokens = tokenizer.tokenize();
        RecursiveDescentParser parser = new RecursiveDescentParser(tokens);
        Solution result = parser.parse();

        // Same variable on both sides means intersection = entire set
        // So result should be empty
        assertTrue(result.isEmpty());
    }

    @Test
    void testNotExpression() {
        Tokenizer tokenizer = new Tokenizer("NOT {pezzo1}");
        List<Token> tokens = tokenizer.tokenize();
        RecursiveDescentParser parser = new RecursiveDescentParser(tokens);
        Solution result = parser.parse();

        assertEquals(1, result.size());
        assertTrue(result.getSolutions().contains("NOT pezzo1"));
    }

    @Test
    void testComplexExpression() {
        // {pezzo1} AND ({pezzo3} XOR {pezzo4})
        // Should produce: pezzo1 and pezzo3, pezzo1 and pezzo4
        Tokenizer tokenizer = new Tokenizer("{pezzo1} AND ({pezzo3} XOR {pezzo4})");
        List<Token> tokens = tokenizer.tokenize();
        RecursiveDescentParser parser = new RecursiveDescentParser(tokens);
        Solution result = parser.parse();

        assertEquals(2, result.size());
        assertTrue(result.getSolutions().contains("pezzo1 and pezzo3"));
        assertTrue(result.getSolutions().contains("pezzo1 and pezzo4"));
    }

    @Test
    void testNestedParentheses() {
        Tokenizer tokenizer = new Tokenizer("({pezzo1} AND {pezzo2}) XOR {pezzo3}");
        List<Token> tokens = tokenizer.tokenize();
        RecursiveDescentParser parser = new RecursiveDescentParser(tokens);
        Solution result = parser.parse();

        // XOR between "pezzo1 and pezzo2" and "pezzo3"
        // Since they're different, both should be present
        assertEquals(2, result.size());
    }
}
