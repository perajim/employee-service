package com.invex.employees.service;

import com.invex.employees.dto.EmployeeRequestDTO;
import com.invex.employees.dto.EmployeeResponseDTO;

import java.util.List;

public interface EmployeeService {

    List<EmployeeResponseDTO> getAllEmployees();

    EmployeeResponseDTO getEmployeeById(Long id);

    List<EmployeeResponseDTO> createEmployees(List<EmployeeRequestDTO> requestDTOs);

    EmployeeResponseDTO updateEmployee(Long id, EmployeeRequestDTO requestDTO);

    void deleteEmployee(Long id);

    List<EmployeeResponseDTO> searchByName(String name);
}
