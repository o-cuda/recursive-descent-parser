package com.parser.logicexpander.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for the logic verification API.
 * Contains a logical expression and a solution to verify.
 */
public class VerifyRequest {

    @Schema(
        description = "Logical expression to expand (e.g., '{pezzo1} AND {pezzo2} AND ({pezzo3} XOR {pezzo4})')",
        example = "{pezzo1} AND {pezzo2} AND ({pezzo3} XOR {pezzo4})",
        required = true
    )
    @NotBlank(message = "Expression cannot be null or empty")
    private String expression;

    @Schema(
        description = "Solution expression to verify (e.g., '{pezzo1} AND {pezzo2} AND {pezzo3}')",
        example = "{pezzo1} AND {pezzo2} AND {pezzo3}",
        required = true
    )
    @NotBlank(message = "Verify solution cannot be null or empty")
    private String verifySolution;

    public VerifyRequest() {
    }

    public VerifyRequest(String expression, String verifySolution) {
        this.expression = expression;
        this.verifySolution = verifySolution;
    }

    public String getExpression() {
        return expression;
    }

    public void setExpression(String expression) {
        this.expression = expression;
    }

    public String getVerifySolution() {
        return verifySolution;
    }

    public void setVerifySolution(String verifySolution) {
        this.verifySolution = verifySolution;
    }
}
