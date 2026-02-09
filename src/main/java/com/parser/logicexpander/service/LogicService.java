package com.parser.logicexpander.service;

import com.parser.logicexpander.model.VerifyResponse;
import com.parser.logicexpander.service.parser.ASTNode;
import com.parser.logicexpander.service.parser.RecursiveDescentParser;
import com.parser.logicexpander.service.parser.Solution;
import com.parser.logicexpander.service.parser.Tokenizer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service layer for the Logic Expander application.
 * Orchestrates the tokenization and parsing of logical expressions.
 */
@Service
public class LogicService {

    private static final Logger log = LoggerFactory.getLogger(LogicService.class);

    /**
     * Expand a logical expression into its possible solutions.
     *
     * @param expression The logical expression string to expand
     * @return A list of strings representing the valid combinations
     * @throws IllegalArgumentException if the expression is null or empty
     * @throws RecursiveDescentParser.ParseException if the expression is syntactically invalid
     */
    public List<String> expandExpression(String expression) {
        log.info("Starting expansion for expression: {}", expression);

        if (expression == null || expression.trim().isEmpty()) {
            log.error("Expression is null or empty");
            throw new IllegalArgumentException("Expression cannot be null or empty");
        }

        try {
            // Step 1: Tokenize the input expression
            log.info("Step 1: Tokenizing expression");
            Tokenizer tokenizer = new Tokenizer(expression);
            var tokens = tokenizer.tokenize();

            // Step 2: Parse the tokens and compute solutions
            log.info("Step 2: Parsing tokens and computing solutions");
            RecursiveDescentParser parser = new RecursiveDescentParser(tokens);
            Solution solution = parser.parse();

            // Step 3: Convert solution set to sorted list
            List<String> result = solution.toList();
            log.info("Expansion complete. Generated {} solutions", result.size());

            return result;

        } catch (RecursiveDescentParser.ParseException e) {
            log.error("Parse error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error during expansion: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to expand expression: " + e.getMessage(), e);
        }
    }

    /**
     * Verify if a solution expression is valid for the given expression.
     * This is optimized using AST-based verification that avoids generating all solutions.
     *
     * @param expression The logical expression string to expand
     * @param verifySolution The solution expression to verify
     * @return A VerifyResponse containing the verification result and the normalized solution
     * @throws IllegalArgumentException if the expression is null or empty
     * @throws RecursiveDescentParser.ParseException if the expression is syntactically invalid
     */
    public VerifyResponse verifySolution(String expression, String verifySolution) {
        log.info("Starting verification for expression: {} with solution: {}", expression, verifySolution);

        if (expression == null || expression.trim().isEmpty()) {
            log.error("Expression is null or empty");
            throw new IllegalArgumentException("Expression cannot be null or empty");
        }

        if (verifySolution == null || verifySolution.trim().isEmpty()) {
            log.error("Verify solution is null or empty");
            throw new IllegalArgumentException("Verify solution cannot be null or empty");
        }

        try {
            // Step 1: Parse the main expression into an AST for efficient verification
            log.info("Step 1: Parsing main expression into AST");
            Tokenizer tokenizer = new Tokenizer(expression);
            var tokens = tokenizer.tokenize();
            RecursiveDescentParser parser = new RecursiveDescentParser(tokens);
            ASTNode ast = parser.parseAST();

            // Step 2: Parse the verify solution expression to get candidate values
            log.info("Step 2: Parsing verify solution expression");
            Tokenizer verifyTokenizer = new Tokenizer(verifySolution);
            var verifyTokens = verifyTokenizer.tokenize();
            RecursiveDescentParser verifyParser = new RecursiveDescentParser(verifyTokens);
            Solution verifySolutions = verifyParser.parse();

            // Step 3: Check if any candidate solution is valid using the AST
            // This is much faster than generating all solutions
            log.info("Step 3: Checking if any candidate solution is valid using AST");
            boolean isValid = ast.containsAny(verifySolutions.getSolutions());

            // Get the normalized solution (first one for display)
            String normalizedSolution = verifySolutions.isEmpty() ? null : verifySolutions.toList().get(0);

            log.info("Verification complete. Result: {}", isValid);
            return new VerifyResponse(isValid, normalizedSolution);

        } catch (RecursiveDescentParser.ParseException e) {
            log.error("Parse error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error during verification: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to verify solution: " + e.getMessage(), e);
        }
    }
}
