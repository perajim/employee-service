package com.invex.employees.integration;

import com.invex.employees.dto.ApiResponseDTO;
import com.invex.employees.dto.EmployeeRequestDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * End-to-end integration tests for the Employee REST API.
 * Uses a real Spring context with an embedded H2 database.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Employee API — Integration Tests")
class EmployeeIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    private TestRestTemplate authenticatedClient() {
        return restTemplate.withBasicAuth("admin", "admin123");
    }

    // ── GET /employees ─────────────────────────────────────────────────────────

    @Test
    @Order(1)
    @DisplayName("GET /employees — returns 200 and pre-loaded data")
    void getAllEmployees_returns200WithPreloadedData() {
        ResponseEntity<ApiResponseDTO> response = authenticatedClient()
                .getForEntity("/employees", ApiResponseDTO.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo(200);
        assertThat(response.getBody().getData()).isNotNull();
    }

    // ── POST /employees ────────────────────────────────────────────────────────

    @Test
    @Order(2)
    @DisplayName("POST /employees — creates employee and returns 201")
    void createEmployee_returns201() {
        EmployeeRequestDTO request = EmployeeRequestDTO.builder()
                .firstName("Integration")
                .paternalSurname("Test")
                .age(25)
                .gender("M")
                .birthDate(LocalDate.of(1999, 1, 1))
                .position("Tester")
                .active(true)
                .build();

        ResponseEntity<ApiResponseDTO> response = authenticatedClient()
                .postForEntity("/employees", List.of(request), ApiResponseDTO.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo(201);
    }

    // ── GET /employees/{id} ────────────────────────────────────────────────────

    @Test
    @Order(3)
    @DisplayName("GET /employees/1 — returns 200 for existing employee")
    void getEmployeeById_returns200() {
        ResponseEntity<ApiResponseDTO> response = authenticatedClient()
                .getForEntity("/employees/1", ApiResponseDTO.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo(200);
    }

    @Test
    @Order(4)
    @DisplayName("GET /employees/999 — returns 404 for non-existing employee")
    void getEmployeeById_returns404() {
        ResponseEntity<ApiResponseDTO> response = authenticatedClient()
                .getForEntity("/employees/999", ApiResponseDTO.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    // ── PUT /employees/{id} ────────────────────────────────────────────────────

    @Test
    @Order(5)
    @DisplayName("PUT /employees/1 — updates employee and returns 200")
    void updateEmployee_returns200() {
        EmployeeRequestDTO updateRequest = EmployeeRequestDTO.builder()
                .firstName("Juan")
                .paternalSurname("García")
                .age(31)
                .gender("M")
                .birthDate(LocalDate.of(1993, 6, 15))
                .position("Senior Software Engineer")
                .active(true)
                .build();

        ResponseEntity<ApiResponseDTO> response = authenticatedClient()
                .exchange("/employees/1", HttpMethod.PUT,
                        new HttpEntity<>(updateRequest), ApiResponseDTO.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo(200);
    }

    // ── GET /employees/search?name={name} ──────────────────────────────────────

    @Test
    @Order(6)
    @DisplayName("GET /employees/search?name=Juan — returns matching results")
    void searchByName_returnsResults() {
        ResponseEntity<ApiResponseDTO> response = authenticatedClient()
                .getForEntity("/employees/search?name=Juan", ApiResponseDTO.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).isNotNull();
    }

    // ── DELETE /employees/{id} ─────────────────────────────────────────────────

    @Test
    @Order(7)
    @DisplayName("DELETE /employees/1 — deletes employee and returns 200")
    void deleteEmployee_returns200() {
        ResponseEntity<ApiResponseDTO> response = authenticatedClient()
                .exchange("/employees/1", HttpMethod.DELETE,
                        null, ApiResponseDTO.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    // ── Unauthorized access ────────────────────────────────────────────────────

    @Test
    @Order(8)
    @DisplayName("GET /employees — returns 401 without credentials")
    void getAllEmployees_returns401WithoutAuth() {
        ResponseEntity<String> response = restTemplate
                .getForEntity("/employees", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }
}
