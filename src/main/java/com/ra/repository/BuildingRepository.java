package com.ra.repository;

import com.ra.model.entity.Building;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BuildingRepository extends JpaRepository<Building, Integer> {
    boolean existsByBuildingNameIgnoreCase(String buildingName);

    Page<Building> findBuildingByBuildingNameContainingIgnoreCase(String buildingName, Pageable pageable);

    Page<Building> findByStatus(Integer status, Pageable pageable);
}
