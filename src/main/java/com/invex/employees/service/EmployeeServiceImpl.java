package com.invex.employees.service;

import com.invex.employees.constants.EmployeeConstants;
import com.invex.employees.dto.EmployeeRequestDTO;
import com.invex.employees.dto.EmployeeResponseDTO;
import com.invex.employees.exception.EmployeeNotFoundException;
import com.invex.employees.model.Employee;
import com.invex.employees.repository.EmployeeRepository;
import com.invex.employees.util.EmployeeMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponseDTO> getAllEmployees() {
        log.debug(EmployeeConstants.LOG_GET_ALL);
        return employeeMapper.toResponseDTOList(employeeRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponseDTO getEmployeeById(Long id) {
        log.debug(EmployeeConstants.LOG_GET_BY_ID, id);
        Employee employee = findEmployeeOrThrow(id);
        return employeeMapper.toResponseDTO(employee);
    }

    @Override
    @Transactional
    public List<EmployeeResponseDTO> createEmployees(List<EmployeeRequestDTO> requestDTOs) {
        log.debug(EmployeeConstants.LOG_CREATE, requestDTOs.size());
        List<Employee> employees = requestDTOs.stream()
                .map(employeeMapper::toEntity)
                .toList();
        List<Employee> saved = employeeRepository.saveAll(employees);
        return employeeMapper.toResponseDTOList(saved);
    }

    @Override
    @Transactional
    public EmployeeResponseDTO updateEmployee(Long id, EmployeeRequestDTO requestDTO) {
        log.debug(EmployeeConstants.LOG_UPDATE, id);
        Employee employee = findEmployeeOrThrow(id);
        employeeMapper.updateEntityFromDTO(requestDTO, employee);
        return employeeMapper.toResponseDTO(employeeRepository.save(employee));
    }

    @Override
    @Transactional
    public void deleteEmployee(Long id) {
        log.debug(EmployeeConstants.LOG_DELETE, id);
        Employee employee = findEmployeeOrThrow(id);
        employeeRepository.delete(employee);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponseDTO> searchByName(String name) {
        log.debug(EmployeeConstants.LOG_SEARCH, name);
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Search parameter 'name' must not be blank");
        }
        return employeeMapper.toResponseDTOList(
                employeeRepository.findByNameContainingIgnoreCase(name.trim()));
    }

    // ── private helpers ──────────────────────────────────────────────────────

    private Employee findEmployeeOrThrow(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
    }
}
