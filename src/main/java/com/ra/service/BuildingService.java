package com.ra.service;

import com.ra.model.dto.BuildingRequestDTO;
import com.ra.model.dto.BuildingResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BuildingService {
    Page<BuildingResponseDTO> findAll(Pageable pageable);

    BuildingResponseDTO create(BuildingRequestDTO dto);

    BuildingResponseDTO update(BuildingRequestDTO dto, int id);

    Page<BuildingResponseDTO> searchByBuildingName(String name, Pageable pageable);

    Page<BuildingResponseDTO> searchByStatus(Integer status, Pageable pageable);

    BuildingResponseDTO changeStatus(int id, Integer status);

}
