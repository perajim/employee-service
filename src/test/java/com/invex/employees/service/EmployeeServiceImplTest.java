package com.invex.employees.service;

import com.invex.employees.dto.EmployeeRequestDTO;
import com.invex.employees.dto.EmployeeResponseDTO;
import com.invex.employees.exception.EmployeeNotFoundException;
import com.invex.employees.model.Employee;
import com.invex.employees.repository.EmployeeRepository;
import com.invex.employees.util.EmployeeMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("EmployeeServiceImpl Unit Tests")
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private EmployeeMapper employeeMapper;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Employee employee;
    private EmployeeResponseDTO responseDTO;
    private EmployeeRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        employee = Employee.builder()
                .id(1L)
                .firstName("Juan")
                .paternalSurname("García")
                .age(30)
                .gender("M")
                .birthDate(LocalDate.of(1993, 6, 15))
                .position("Software Engineer")
                .active(true)
                .build();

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

    // ── getAllEmployees ───────────────────────────────────────────────────────

    @Test
    @DisplayName("getAllEmployees - returns list of employees")
    void getAllEmployees_returnsListSuccessfully() {
        when(employeeRepository.findAll()).thenReturn(List.of(employee));
        when(employeeMapper.toResponseDTOList(anyList())).thenReturn(List.of(responseDTO));

        List<EmployeeResponseDTO> result = employeeService.getAllEmployees();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getFirstName()).isEqualTo("Juan");
        verify(employeeRepository).findAll();
    }

    // ── getEmployeeById ───────────────────────────────────────────────────────

    @Test
    @DisplayName("getEmployeeById - returns employee when found")
    void getEmployeeById_returnsEmployee() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(employeeMapper.toResponseDTO(employee)).thenReturn(responseDTO);

        EmployeeResponseDTO result = employeeService.getEmployeeById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("getEmployeeById - throws EmployeeNotFoundException when not found")
    void getEmployeeById_throwsException_whenNotFound() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.getEmployeeById(99L))
                .isInstanceOf(EmployeeNotFoundException.class)
                .hasMessageContaining("99");
    }

    // ── createEmployees ───────────────────────────────────────────────────────

    @Test
    @DisplayName("createEmployees - creates and returns employees")
    void createEmployees_returnsCreatedEmployees() {
        when(employeeMapper.toEntity(requestDTO)).thenReturn(employee);
        when(employeeRepository.saveAll(anyList())).thenReturn(List.of(employee));
        when(employeeMapper.toResponseDTOList(anyList())).thenReturn(List.of(responseDTO));

        List<EmployeeResponseDTO> result = employeeService.createEmployees(List.of(requestDTO));

        assertThat(result).hasSize(1);
        verify(employeeRepository).saveAll(anyList());
    }

    // ── updateEmployee ────────────────────────────────────────────────────────

    @Test
    @DisplayName("updateEmployee - updates and returns employee")
    void updateEmployee_updatesSuccessfully() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(employee)).thenReturn(employee);
        when(employeeMapper.toResponseDTO(employee)).thenReturn(responseDTO);
        doNothing().when(employeeMapper).updateEntityFromDTO(requestDTO, employee);

        EmployeeResponseDTO result = employeeService.updateEmployee(1L, requestDTO);

        assertThat(result).isNotNull();
        verify(employeeRepository).save(employee);
    }

    @Test
    @DisplayName("updateEmployee - throws exception when employee not found")
    void updateEmployee_throwsException_whenNotFound() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.updateEmployee(99L, requestDTO))
                .isInstanceOf(EmployeeNotFoundException.class);
    }

    // ── deleteEmployee ────────────────────────────────────────────────────────

    @Test
    @DisplayName("deleteEmployee - deletes successfully")
    void deleteEmployee_deletesSuccessfully() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        doNothing().when(employeeRepository).delete(employee);

        assertThatCode(() -> employeeService.deleteEmployee(1L)).doesNotThrowAnyException();
        verify(employeeRepository).delete(employee);
    }

    @Test
    @DisplayName("deleteEmployee - throws exception when not found")
    void deleteEmployee_throwsException_whenNotFound() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.deleteEmployee(99L))
                .isInstanceOf(EmployeeNotFoundException.class);
    }

    // ── searchByName ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("searchByName - returns matching employees")
    void searchByName_returnsResults() {
        when(employeeRepository.findByNameContainingIgnoreCase("Juan"))
                .thenReturn(List.of(employee));
        when(employeeMapper.toResponseDTOList(anyList())).thenReturn(List.of(responseDTO));

        List<EmployeeResponseDTO> result = employeeService.searchByName("Juan");

        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("searchByName - throws exception when name is blank")
    void searchByName_throwsException_whenBlank() {
        assertThatThrownBy(() -> employeeService.searchByName("  "))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
