package com.parser.logicexpander.model;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Response DTO for the logic verification API.
 * Contains the verification result.
 */
public class VerifyResponse {

    @Schema(
        description = "True if the verifySolution is one of the solutions of the expression",
        example = "true"
    )
    private boolean isValid;

    @Schema(
        description = "The normalized solution string that was verified",
        example = "{pezzo1} and {pezzo2} and {pezzo3}"
    )
    private String solution;

    public VerifyResponse() {
    }

    public VerifyResponse(boolean isValid, String solution) {
        this.isValid = isValid;
        this.solution = solution;
    }

    public boolean isValid() {
        return isValid;
    }

    public void setValid(boolean valid) {
        this.isValid = valid;
    }

    public String getSolution() {
        return solution;
    }

    public void setSolution(String solution) {
        this.solution = solution;
    }
}
