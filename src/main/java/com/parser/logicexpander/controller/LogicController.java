package com.parser.logicexpander.controller;

import com.parser.logicexpander.model.ExpandRequest;
import com.parser.logicexpander.model.ExpandResponse;
import com.parser.logicexpander.service.LogicService;
import com.parser.logicexpander.service.parser.RecursiveDescentParser;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for the Logic Expander API.
 * Provides endpoints to expand logical expressions using a Recursive Descent Parser.
 */
@RestController
@RequestMapping("/api")
@Tag(name = "Logic Expander", description = "APIs for expanding logical expressions")
public class LogicController {

    private static final Logger log = LoggerFactory.getLogger(LogicController.class);

    private final LogicService logicService;
    private final Counter requestCounter;
    private final Counter errorCounter;

    public LogicController(LogicService logicService, MeterRegistry meterRegistry) {
        this.logicService = logicService;
        this.requestCounter = Counter.builder("logic.expand.requests")
                .description("Total number of expansion requests")
                .register(meterRegistry);
        this.errorCounter = Counter.builder("logic.expand.errors")
                .description("Total number of expansion errors")
                .register(meterRegistry);
    }

    /**
     * Expand a logical expression into its possible solutions.
     *
     * @param request The request containing the logical expression
     * @return The response containing the list of solutions
     */
    @PostMapping("/expand")
    @Operation(
        summary = "Expand a logical expression",
        description = "Parses a logical expression and returns all valid combinations. " +
                     "Supports AND, XOR, NOT operators with variables and parentheses."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Expression successfully expanded",
            content = @Content(schema = @Schema(implementation = ExpandResponse.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid request (null/empty expression or parse error)",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Internal server error",
            content = @Content
        )
    })
    public ResponseEntity<ExpandResponse> expand(@Valid @RequestBody ExpandRequest request) {
        log.info("Received expansion request for expression: {}", request.getExpression());
        requestCounter.increment();

        try {
            List<String> solutions = logicService.expandExpression(request.getExpression());
            log.info("Successfully expanded expression. Solutions count: {}", solutions.size());
            return ResponseEntity.ok(new ExpandResponse(solutions));

        } catch (IllegalArgumentException | RecursiveDescentParser.ParseException e) {
            log.error("Failed to expand expression: {}", e.getMessage());
            errorCounter.increment();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();

        } catch (Exception e) {
            log.error("Unexpected error during expansion: {}", e.getMessage(), e);
            errorCounter.increment();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Exception handler for parse exceptions
     */
    @ExceptionHandler(RecursiveDescentParser.ParseException.class)
    public ResponseEntity<ErrorResponse> handleParseException(RecursiveDescentParser.ParseException e) {
        log.error("Parse exception: {}", e.getMessage());
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse("PARSE_ERROR", e.getMessage()));
    }

    /**
     * Exception handler for illegal argument exceptions
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(IllegalArgumentException e) {
        log.error("Illegal argument: {}", e.getMessage());
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse("INVALID_ARGUMENT", e.getMessage()));
    }

    /**
     * Error response record
     */
    record ErrorResponse(String error, String message) {}
}
