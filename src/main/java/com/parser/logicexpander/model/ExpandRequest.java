package com.parser.logicexpander.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for the logic expansion API.
 * Contains the logical expression string to be parsed and expanded.
 */
public class ExpandRequest {

    @Schema(
        description = "Logical expression to expand (e.g., '{pezzo1} AND {pezzo2} AND ({pezzo3} XOR {pezzo4})')",
        example = "{pezzo1} AND {pezzo2} AND ({pezzo3} XOR {pezzo4})",
        required = true
    )
    @NotBlank(message = "Expression cannot be null or empty")
    private String expression;

    public ExpandRequest() {
    }

    public ExpandRequest(String expression) {
        this.expression = expression;
    }

    public String getExpression() {
        return expression;
    }

    public void setExpression(String expression) {
        this.expression = expression;
    }
}
