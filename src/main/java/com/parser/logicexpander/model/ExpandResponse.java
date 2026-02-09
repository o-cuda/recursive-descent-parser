package com.parser.logicexpander.model;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * Response DTO for the logic expansion API.
 * Contains the list of expanded logical solutions.
 */
public class ExpandResponse {

    @Schema(
        description = "List of expanded logical solutions",
        example = "[\"{pezzo1} and {pezzo2} and {pezzo3}\", \"{pezzo1} and {pezzo2} and {pezzo4}\"]"
    )
    private List<String> solutions;

    public ExpandResponse() {
    }

    public ExpandResponse(List<String> solutions) {
        this.solutions = solutions;
    }

    public List<String> getSolutions() {
        return solutions;
    }

    public void setSolutions(List<String> solutions) {
        this.solutions = solutions;
    }
}
