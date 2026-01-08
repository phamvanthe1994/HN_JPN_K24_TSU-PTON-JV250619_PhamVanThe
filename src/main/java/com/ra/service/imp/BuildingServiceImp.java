package com.ra.service.imp;

import com.ra.model.dto.BuildingRequestDTO;
import com.ra.model.dto.BuildingResponseDTO;
import com.ra.model.entity.Building;
import com.ra.repository.BuildingRepository;
import com.ra.service.BuildingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class BuildingServiceImp implements BuildingService {
    @Autowired
    private BuildingRepository buildingRepository;

    @Autowired
    private UploadFileService uploadFileService;

    @Override
    public Page<BuildingResponseDTO> findAll(Pageable pageable) {
        return buildingRepository.findAll(pageable).map(
                building -> BuildingResponseDTO.builder()
                        .id(building.getId())
                        .buildingName(building.getBuildingName())
                        .buildingArea(building.getBuildingArea())
                        .areaUnit(building.getAreaUnit())
                        .startDate(building.getStartDate())
                        .time(building.getTime())
                        .timeUnit(building.getTimeUnit())
                        .design(building.getDesign())
                        .content(building.getContent())
                        .status(building.getStatus())
                        .build()
        );
    }

    @Override
    public BuildingResponseDTO create(BuildingRequestDTO dto) {
        if (buildingRepository.existsByBuildingNameIgnoreCase(dto.getBuildingName())) {
            throw new RuntimeException("Tên tòa nhà đã tồn tại !");
        }
        Integer status = (dto.getStatus() == null) ? 1 : dto.getStatus();

        String designUrl = uploadFileService.uploadFile(dto.getDesign());

        Building building = Building.builder()
                .buildingName(dto.getBuildingName())
                .buildingArea(dto.getBuildingArea())
                .areaUnit(dto.getAreaUnit())
                .startDate(dto.getStartDate())
                .time(dto.getTime())
                .timeUnit(dto.getTimeUnit())
                .design(designUrl)
                .content(dto.getContent())
                .status(status)
                .build();
        Building newBuilding = buildingRepository.save(building);
        return BuildingResponseDTO.builder()
                .id(newBuilding.getId())
                .buildingName(newBuilding.getBuildingName())
                .buildingArea(newBuilding.getBuildingArea())
                .areaUnit(newBuilding.getAreaUnit())
                .startDate(newBuilding.getStartDate())
                .time(newBuilding.getTime())
                .timeUnit(newBuilding.getTimeUnit())
                .design(newBuilding.getDesign())
                .content(newBuilding.getContent())
                .status(newBuilding.getStatus())
                .build();
    }

    @Override
    public BuildingResponseDTO update(BuildingRequestDTO dto, int id) {
        Building building = buildingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tòa nhà !"));

        building.setBuildingName(dto.getBuildingName());
        building.setBuildingArea(dto.getBuildingArea());
        building.setAreaUnit(dto.getAreaUnit());
        building.setStartDate(dto.getStartDate());
        building.setTime(dto.getTime());
        building.setTimeUnit(dto.getTimeUnit());
        building.setContent(dto.getContent());
        if (dto.getStatus() != null) {
            building.setStatus(dto.getStatus());
        }
        if (dto.getDesign() != null) {
            String newDesignUrl = uploadFileService.uploadFile(dto.getDesign());
            building.setDesign(newDesignUrl);
        }

        //*** Phần này coppy tí sai check lại
        Building newBuilding = buildingRepository.save(building);
        return BuildingResponseDTO.builder()
                .id(newBuilding.getId())
                .buildingName(newBuilding.getBuildingName())
                .buildingArea(newBuilding.getBuildingArea())
                .areaUnit(newBuilding.getAreaUnit())
                .startDate(newBuilding.getStartDate())
                .time(newBuilding.getTime())
                .timeUnit(newBuilding.getTimeUnit())
                .design(newBuilding.getDesign())
                .content(newBuilding.getContent())
                .status(newBuilding.getStatus())
                .build();
    }

    @Override
    public Page<BuildingResponseDTO> searchByBuildingName(String name, Pageable pageable) {
        return buildingRepository.findBuildingByBuildingNameContainingIgnoreCase(name, pageable).map(
                building -> BuildingResponseDTO.builder()
                        .id(building.getId())
                        .buildingName(building.getBuildingName())
                        .buildingArea(building.getBuildingArea())
                        .areaUnit(building.getAreaUnit())
                        .startDate(building.getStartDate())
                        .time(building.getTime())
                        .timeUnit(building.getTimeUnit())
                        .design(building.getDesign())
                        .content(building.getContent())
                        .status(building.getStatus())
                        .build()
        );
    }

    @Override
    public Page<BuildingResponseDTO> searchByStatus(Integer status, Pageable pageable) {
        return buildingRepository.findByStatus(status, pageable).map(
                building -> BuildingResponseDTO.builder()
                        .id(building.getId())
                        .buildingName(building.getBuildingName())
                        .buildingArea(building.getBuildingArea())
                        .areaUnit(building.getAreaUnit())
                        .startDate(building.getStartDate())
                        .time(building.getTime())
                        .timeUnit(building.getTimeUnit())
                        .design(building.getDesign())
                        .content(building.getContent())
                        .status(building.getStatus())
                        .build()
        );
    }

    @Override
    public BuildingResponseDTO changeStatus(int id, Integer status) {
        Building building = buildingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tòa nhà !"));

        if (building.getStatus() != null && building.getStatus() == 2) {
            throw new RuntimeException("Tòa nhà đã được hoàn thành , không thể đổi trạng thái quy hoạch");
        }
        building.setStatus(status);

        Building newBuilding = buildingRepository.save(building);
        return BuildingResponseDTO.builder()
                .id(newBuilding.getId())
                .buildingName(newBuilding.getBuildingName())
                .buildingArea(newBuilding.getBuildingArea())
                .areaUnit(newBuilding.getAreaUnit())
                .startDate(newBuilding.getStartDate())
                .time(newBuilding.getTime())
                .timeUnit(newBuilding.getTimeUnit())
                .design(newBuilding.getDesign())
                .content(newBuilding.getContent())
                .status(newBuilding.getStatus())
                .build();
    }
}
