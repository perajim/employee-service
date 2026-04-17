package com.invex.employees.constants;

public final class EmployeeConstants {

    private EmployeeConstants() {
        // Utility class — no instantiation
    }

    // Date formats
    public static final String DATE_FORMAT = "dd-MM-yyyy";
    public static final String DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

    // Success messages
    public static final String EMPLOYEES_RETRIEVED = "Employees retrieved successfully";
    public static final String EMPLOYEE_RETRIEVED = "Employee retrieved successfully";
    public static final String EMPLOYEE_CREATED = "Employee(s) created successfully";
    public static final String EMPLOYEE_UPDATED = "Employee updated successfully";
    public static final String EMPLOYEE_DELETED = "Employee deleted successfully";
    public static final String EMPLOYEES_FOUND = "Search completed successfully";

    // Error messages
    public static final String EMPLOYEE_NOT_FOUND = "Employee not found with id: ";
    public static final String EMPLOYEE_LIST_EMPTY = "No employees found";
    public static final String INVALID_REQUEST = "Invalid request data";

    // Log messages
    public static final String LOG_GET_ALL = "Fetching all employees";
    public static final String LOG_GET_BY_ID = "Fetching employee with id: {}";
    public static final String LOG_CREATE = "Creating {} employee(s)";
    public static final String LOG_UPDATE = "Updating employee with id: {}";
    public static final String LOG_DELETE = "Deleting employee with id: {}";
    public static final String LOG_SEARCH = "Searching employees by name: {}";

    // HTTP header names
    public static final String HEADER_REQUEST_ID = "X-Request-Id";
    public static final String HEADER_CORRELATION_ID = "X-Correlation-Id";
}
