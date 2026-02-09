package com.parser.logicexpander.service;

import com.parser.logicexpander.model.VerifyResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for the LogicService
 */
@SpringBootTest
class LogicServiceTest {

    @Autowired
    private LogicService logicService;

    @Test
    void testVerifyValidSolution() {
        // Expression: {pezzo1} AND {pezzo2} AND ({pezzo3} XOR {pezzo4})
        // Valid solutions: {pezzo1} and {pezzo2} and {pezzo3}, {pezzo1} and {pezzo2} and {pezzo4}
        VerifyResponse response = logicService.verifySolution(
                "{pezzo1} AND {pezzo2} AND ({pezzo3} XOR {pezzo4})",
                "{pezzo1} AND {pezzo2} AND {pezzo3}"
        );

        assertTrue(response.isValid());
        assertEquals("{pezzo1} and {pezzo2} and {pezzo3}", response.getSolution());
    }

    @Test
    void testVerifyInvalidSolution() {
        // Expression: {pezzo1} AND ({pezzo3} XOR {pezzo4})
        // Solutions: pezzo1 and pezzo3, pezzo1 and pezzo4
        // The verify solution pezzo5 is not in any solution
        VerifyResponse response = logicService.verifySolution(
                "{pezzo1} AND ({pezzo3} XOR {pezzo4})",
                "{pezzo5}"
        );

        assertFalse(response.isValid());
    }

    @Test
    void testVerifySecondValidSolution() {
        // Expression: {pezzo1} AND ({pezzo3} XOR {pezzo4})
        // Solutions: pezzo1 and pezzo3, pezzo1 and pezzo4
        VerifyResponse response = logicService.verifySolution(
                "{pezzo1} AND ({pezzo3} XOR {pezzo4})",
                "{pezzo1} AND {pezzo4}"
        );

        assertTrue(response.isValid());
    }

    @Test
    void testVerifyWithXorInSolution() {
        // Expression: {pezzo1} AND {pezzo2} AND ({pezzo3} XOR {pezzo4})
        // Solutions: pezzo1 and pezzo2 and pezzo3, pezzo1 and pezzo2 and pezzo4
        // Verify with {pezzo3} XOR {pezzo4} which expands to pezzo3, pezzo4
        // Should return false because neither "pezzo3" nor "pezzo4" is in the main solutions
        VerifyResponse response = logicService.verifySolution(
                "{pezzo1} AND {pezzo2} AND ({pezzo3} XOR {pezzo4})",
                "{pezzo3} XOR {pezzo4}"
        );

        // The XOR in verifySolution expands to "pezzo3" and "pezzo4"
        // Neither of these is a full solution of the main expression
        assertFalse(response.isValid());
    }

    @Test
    void testVerifyEmptyExpressionThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            logicService.verifySolution("", "{pezzo1}");
        });
    }

    @Test
    void testVerifyNullExpressionThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            logicService.verifySolution(null, "{pezzo1}");
        });
    }

    @Test
    void testVerifyEmptyVerifySolutionThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            logicService.verifySolution("{pezzo1}", "");
        });
    }

    @Test
    void testVerifyNullVerifySolutionThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            logicService.verifySolution("{pezzo1}", null);
        });
    }
}
