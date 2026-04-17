package com.invex.employees.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.invex.employees.dto.EmployeeRequestDTO;
import com.invex.employees.dto.EmployeeResponseDTO;
import com.invex.employees.exception.EmployeeNotFoundException;
import com.invex.employees.exception.GlobalExceptionHandler;
import com.invex.employees.service.EmployeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("EmployeeController Unit Tests")
class EmployeeControllerTest {

    @Mock
    private EmployeeService employeeService;

    @InjectMocks
    private EmployeeController employeeController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private EmployeeResponseDTO responseDTO;
    private EmployeeRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(employeeController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        responseDTO = EmployeeResponseDTO.builder()
                .id(1L)
                .firstName("Juan")
                .paternalSurname("García")
                .age(30)
                .gender("M")
                .birthDate(LocalDate.of(1993, 6, 15))
                .position("Software Engineer")
                .active(true)
                .build();

        requestDTO = EmployeeRequestDTO.builder()
                .firstName("Juan")
                .paternalSurname("García")
                .age(30)
                .gender("M")
                .birthDate(LocalDate.of(1993, 6, 15))
                .position("Software Engineer")
                .active(true)
                .build();
    }

    @Test
    @DisplayName("GET /employees - returns 200 with list")
    void getAllEmployees_returns200() throws Exception {
        when(employeeService.getAllEmployees()).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data[0].firstName").value("Juan"));
    }

    @Test
    @DisplayName("GET /employees/{id} - returns 200 when found")
    void getById_returns200() throws Exception {
        when(employeeService.getEmployeeById(1L)).thenReturn(responseDTO);

        mockMvc.perform(get("/employees/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1));
    }

    @Test
    @DisplayName("GET /employees/{id} - returns 404 when not found")
    void getById_returns404() throws Exception {
        when(employeeService.getEmployeeById(99L))
                .thenThrow(new EmployeeNotFoundException(99L));

        mockMvc.perform(get("/employees/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("POST /employees - returns 201 when created")
    void createEmployees_returns201() throws Exception {
        when(employeeService.createEmployees(anyList())).thenReturn(List.of(responseDTO));

        mockMvc.perform(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(List.of(requestDTO))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201));
    }

    @Test
    @DisplayName("PUT /employees/{id} - returns 200 when updated")
    void updateEmployee_returns200() throws Exception {
        when(employeeService.updateEmployee(eq(1L), any())).thenReturn(responseDTO);

        mockMvc.perform(put("/employees/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.firstName").value("Juan"));
    }

    @Test
    @DisplayName("DELETE /employees/{id} - returns 200 when deleted")
    void deleteEmployee_returns200() throws Exception {
        doNothing().when(employeeService).deleteEmployee(1L);

        mockMvc.perform(delete("/employees/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200));
    }

    @Test
    @DisplayName("GET /employees/search?name= - returns 200 with results")
    void searchByName_returns200() throws Exception {
        when(employeeService.searchByName("Juan")).thenReturn(List.of(responseDTO));

        mockMvc.perform(get("/employees/search").param("name", "Juan"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].firstName").value("Juan"));
    }
}
