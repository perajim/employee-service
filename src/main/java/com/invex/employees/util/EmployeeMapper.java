package com.invex.employees.util;

import com.invex.employees.dto.EmployeeRequestDTO;
import com.invex.employees.dto.EmployeeResponseDTO;
import com.invex.employees.model.Employee;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface EmployeeMapper {

    EmployeeResponseDTO toResponseDTO(Employee employee);

    List<EmployeeResponseDTO> toResponseDTOList(List<Employee> employees);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "active", defaultValue = "true")
    Employee toEntity(EmployeeRequestDTO requestDTO);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    void updateEntityFromDTO(EmployeeRequestDTO requestDTO, @MappingTarget Employee employee);
}
