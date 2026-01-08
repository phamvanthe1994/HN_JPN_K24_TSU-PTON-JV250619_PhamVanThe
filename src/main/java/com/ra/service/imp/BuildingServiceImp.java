package com.ra.service.imp;

import com.ra.model.dto.BuildingRequestDTO;
import com.ra.model.dto.BuildingResponseDTO;
import com.ra.model.entity.Building;
import com.ra.model.enums.BuildingStatus;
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
                building -> {
                    BuildingStatus st = BuildingStatus.fromValue(building.getStatus());
                    return
                            BuildingResponseDTO.builder()
                                    .id(building.getId())
                                    .buildingName(building.getBuildingName())
                                    .buildingArea(building.getBuildingArea())
                                    .areaUnit(building.getAreaUnit())
                                    .startDate(building.getStartDate())
                                    .time(building.getTime())
                                    .timeUnit(building.getTimeUnit())
                                    .design(building.getDesign())
                                    .content(building.getContent())
                                    .status(st.getLabel())
                                    .build();
                });
    }

    @Override
    public BuildingResponseDTO create(BuildingRequestDTO dto) {
        if (buildingRepository.existsByBuildingNameIgnoreCase(dto.getBuildingName())) {
            throw new RuntimeException("Tên tòa nhà đã tồn tại !");
        }
        BuildingStatus st = BuildingStatus.fromValue(dto.getStatus());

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
                .status(st.getValue())
                .build();

        Building newBuilding = buildingRepository.save(building);

        BuildingStatus saveSt = BuildingStatus.fromValue(newBuilding.getStatus());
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
                .status(saveSt.getLabel())
                .build();
    }

    @Override
    public BuildingResponseDTO update(BuildingRequestDTO dto, int id) {

        Building building = buildingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tòa nhà !"));

        if (!building.getBuildingName().equalsIgnoreCase(dto.getBuildingName())
                && buildingRepository.existsByBuildingNameIgnoreCase(dto.getBuildingName())) {
            throw new RuntimeException("Tên tòa nhà đã tồn tại !");
        }

        building.setBuildingName(dto.getBuildingName());
        building.setBuildingArea(dto.getBuildingArea());
        building.setAreaUnit(dto.getAreaUnit());
        building.setStartDate(dto.getStartDate());
        building.setTime(dto.getTime());
        building.setTimeUnit(dto.getTimeUnit());
        building.setContent(dto.getContent());

        BuildingStatus st = BuildingStatus.fromValue(dto.getStatus());
        if (dto.getStatus() != null) {
            st = BuildingStatus.fromValue(dto.getStatus());
            building.setStatus(st.getValue());
        } else {
            st = BuildingStatus.fromValue(building.getStatus());
        }
        if (dto.getDesign() != null) {
            String newDesignUrl = uploadFileService.uploadFile(dto.getDesign());
            building.setDesign(newDesignUrl);
        }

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
                .status(st.getLabel())
                .build();
    }

    @Override
    public Page<BuildingResponseDTO> searchByBuildingName(String name, Pageable pageable) {
        return buildingRepository.findBuildingByBuildingNameContainingIgnoreCase(name, pageable)
                .map(building -> {
                    BuildingStatus st = BuildingStatus.fromValue(building.getStatus());
                    return
                            BuildingResponseDTO.builder()
                                    .id(building.getId())
                                    .buildingName(building.getBuildingName())
                                    .buildingArea(building.getBuildingArea())
                                    .areaUnit(building.getAreaUnit())
                                    .startDate(building.getStartDate())
                                    .time(building.getTime())
                                    .timeUnit(building.getTimeUnit())
                                    .design(building.getDesign())
                                    .content(building.getContent())
                                    .status(st.getLabel())
                                    .build();

                });
    }

    @Override
    public Page<BuildingResponseDTO> searchByStatus(Integer status, Pageable pageable) {

        BuildingStatus stSearch = BuildingStatus.fromValue(status);

        return buildingRepository.findByStatus(stSearch.getValue(), pageable)
                .map(building -> {
                            BuildingStatus st = BuildingStatus.fromValue(building.getStatus());
                            return
                                    BuildingResponseDTO.builder()
                                            .id(building.getId())
                                            .buildingName(building.getBuildingName())
                                            .buildingArea(building.getBuildingArea())
                                            .areaUnit(building.getAreaUnit())
                                            .startDate(building.getStartDate())
                                            .time(building.getTime())
                                            .timeUnit(building.getTimeUnit())
                                            .design(building.getDesign())
                                            .content(building.getContent())
                                            .status(st.getLabel())
                                            .build();
                        }
                );
    }

    @Override
    public BuildingResponseDTO changeStatus(int id, Integer status) {
        Building building = buildingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tòa nhà !"));

        if (building.getStatus() != null && building.getStatus() == BuildingStatus.COMPLETED.getValue()) {
            throw new RuntimeException("Tòa nhà đã được hoàn thành , không thể đổi trạng thái quy hoạch");
        }

        BuildingStatus newSt = BuildingStatus.fromValue(status);
        building.setStatus(newSt.getValue());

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
                .status(newSt.getLabel())
                .build();
    }
}
