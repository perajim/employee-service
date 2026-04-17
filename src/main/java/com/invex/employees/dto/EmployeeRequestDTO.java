package com.invex.employees.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invex.employees.constants.EmployeeConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import javax.validation.constraints.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Payload to create or update an employee")
public class EmployeeRequestDTO {

    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name must not exceed 100 characters")
    @Schema(description = "Employee's first name", example = "Juan")
    private String firstName;

    @Size(max = 100, message = "Second name must not exceed 100 characters")
    @Schema(description = "Employee's second name", example = "Carlos")
    private String secondName;

    @NotBlank(message = "Paternal surname is required")
    @Size(max = 100, message = "Paternal surname must not exceed 100 characters")
    @Schema(description = "Employee's paternal surname", example = "García")
    private String paternalSurname;

    @Size(max = 100, message = "Maternal surname must not exceed 100 characters")
    @Schema(description = "Employee's maternal surname", example = "López")
    private String maternalSurname;

    @NotNull(message = "Age is required")
    @Min(value = 18, message = "Employee must be at least 18 years old")
    @Max(value = 100, message = "Age must not exceed 100")
    @Schema(description = "Employee's age", example = "30")
    private Integer age;

    @NotBlank(message = "Gender is required")
    @Pattern(regexp = "^[MF]$", message = "Gender must be M or F")
    @Schema(description = "Employee's gender (M or F)", example = "M")
    private String gender;

    @NotNull(message = "Birth date is required")
    @JsonFormat(pattern = EmployeeConstants.DATE_FORMAT)
    @Past(message = "Birth date must be in the past")
    @Schema(description = "Employee's birth date (dd-MM-yyyy)", example = "15-06-1993")
    private LocalDate birthDate;

    @NotBlank(message = "Position is required")
    @Size(max = 200, message = "Position must not exceed 200 characters")
    @Schema(description = "Employee's job position", example = "Software Engineer")
    private String position;

    @Schema(description = "Whether the employee is active", example = "true")
    private Boolean active;
}
