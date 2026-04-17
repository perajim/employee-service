package com.invex.employees.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invex.employees.constants.EmployeeConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Employee data response")
public class EmployeeResponseDTO {

    @Schema(description = "Employee unique identifier", example = "1")
    private Long id;

    @Schema(description = "Employee's first name", example = "Juan")
    private String firstName;

    @Schema(description = "Employee's second name", example = "Carlos")
    private String secondName;

    @Schema(description = "Employee's paternal surname", example = "García")
    private String paternalSurname;

    @Schema(description = "Employee's maternal surname", example = "López")
    private String maternalSurname;

    @Schema(description = "Employee's age", example = "30")
    private Integer age;

    @Schema(description = "Employee's gender", example = "M")
    private String gender;

    @JsonFormat(pattern = EmployeeConstants.DATE_FORMAT)
    @Schema(description = "Employee's birth date (dd-MM-yyyy)", example = "15-06-1993")
    private LocalDate birthDate;

    @Schema(description = "Employee's position", example = "Software Engineer")
    private String position;

    @JsonFormat(pattern = EmployeeConstants.DATETIME_FORMAT)
    @Schema(description = "Timestamp when the record was created")
    private LocalDateTime createdAt;

    @Schema(description = "Whether the employee is active", example = "true")
    private Boolean active;
}
