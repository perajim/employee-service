package com.invex.employees.controller;

import com.invex.employees.constants.EmployeeConstants;
import com.invex.employees.dto.ApiResponseDTO;
import com.invex.employees.dto.EmployeeRequestDTO;
import com.invex.employees.dto.EmployeeResponseDTO;
import com.invex.employees.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/employees")
@RequiredArgsConstructor
@Tag(name = "Employees", description = "Employee management operations")
public class EmployeeController {

    private final EmployeeService employeeService;

    // ── GET /employees ───────────────────────────────────────────────────────

    @GetMapping
    @Operation(summary = "Get all employees", description = "Returns the full list of registered employees")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Employees retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<ApiResponseDTO<List<EmployeeResponseDTO>>> getAllEmployees(
            HttpServletRequest request) {
        logHeaders(request);
        List<EmployeeResponseDTO> employees = employeeService.getAllEmployees();
        return ResponseEntity.ok(ApiResponseDTO.success(employees, EmployeeConstants.EMPLOYEES_RETRIEVED));
    }

    // ── GET /employees/{id} ──────────────────────────────────────────────────

    @GetMapping("/{id}")
    @Operation(summary = "Get employee by ID", description = "Returns a single employee by their unique ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Employee found"),
        @ApiResponse(responseCode = "404", description = "Employee not found")
    })
    public ResponseEntity<ApiResponseDTO<EmployeeResponseDTO>> getEmployeeById(
            @Parameter(description = "Employee ID", required = true) @PathVariable Long id,
            HttpServletRequest request) {
        logHeaders(request);
        EmployeeResponseDTO employee = employeeService.getEmployeeById(id);
        return ResponseEntity.ok(ApiResponseDTO.success(employee, EmployeeConstants.EMPLOYEE_RETRIEVED));
    }

    // ── POST /employees ──────────────────────────────────────────────────────

    @PostMapping
    @Operation(summary = "Create one or more employees",
               description = "Inserts one or multiple employees in a single request")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Employee(s) created successfully"),
        @ApiResponse(responseCode = "400", description = "Validation error")
    })
    public ResponseEntity<ApiResponseDTO<List<EmployeeResponseDTO>>> createEmployees(
            @Valid @RequestBody List<@Valid EmployeeRequestDTO> requestDTOs,
            HttpServletRequest request) {
        logHeaders(request);
        List<EmployeeResponseDTO> created = employeeService.createEmployees(requestDTOs);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.created(created, EmployeeConstants.EMPLOYEE_CREATED));
    }

    // ── PUT /employees/{id} ──────────────────────────────────────────────────

    @PutMapping("/{id}")
    @Operation(summary = "Update an employee",
               description = "Updates all or some fields of an existing employee")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Employee updated successfully"),
        @ApiResponse(responseCode = "404", description = "Employee not found"),
        @ApiResponse(responseCode = "400", description = "Validation error")
    })
    public ResponseEntity<ApiResponseDTO<EmployeeResponseDTO>> updateEmployee(
            @Parameter(description = "Employee ID", required = true) @PathVariable Long id,
            @Valid @RequestBody EmployeeRequestDTO requestDTO,
            HttpServletRequest request) {
        logHeaders(request);
        EmployeeResponseDTO updated = employeeService.updateEmployee(id, requestDTO);
        return ResponseEntity.ok(ApiResponseDTO.success(updated, EmployeeConstants.EMPLOYEE_UPDATED));
    }

    // ── DELETE /employees/{id} ───────────────────────────────────────────────

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an employee", description = "Removes an employee by their ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Employee deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Employee not found")
    })
    public ResponseEntity<ApiResponseDTO<Void>> deleteEmployee(
            @Parameter(description = "Employee ID", required = true) @PathVariable Long id,
            HttpServletRequest request) {
        logHeaders(request);
        employeeService.deleteEmployee(id);
        return ResponseEntity.ok(ApiResponseDTO.success(null, EmployeeConstants.EMPLOYEE_DELETED));
    }

    // ── GET /employees/search?name={name} ────────────────────────────────────

    @GetMapping("/search")
    @Operation(summary = "Search employees by name",
               description = "Partial, case-insensitive search across first, second and surnames")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Search completed successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid search parameter")
    })
    public ResponseEntity<ApiResponseDTO<List<EmployeeResponseDTO>>> searchByName(
            @Parameter(description = "Name fragment to search for", required = true)
            @RequestParam String name,
            HttpServletRequest request) {
        logHeaders(request);
        List<EmployeeResponseDTO> results = employeeService.searchByName(name);
        return ResponseEntity.ok(ApiResponseDTO.success(results, EmployeeConstants.EMPLOYEES_FOUND));
    }

    // ── private helpers ──────────────────────────────────────────────────────

    private void logHeaders(HttpServletRequest request) {
        log.debug("Request URI: {} | {}: {} | {}: {}",
                request.getRequestURI(),
                EmployeeConstants.HEADER_REQUEST_ID,
                request.getHeader(EmployeeConstants.HEADER_REQUEST_ID),
                EmployeeConstants.HEADER_CORRELATION_ID,
                request.getHeader(EmployeeConstants.HEADER_CORRELATION_ID));
    }
}
