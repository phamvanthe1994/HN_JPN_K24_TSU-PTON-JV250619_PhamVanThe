package com.ra.controller;

import com.ra.model.dto.ApiResponse;
import com.ra.model.dto.BuildingRequestDTO;
import com.ra.model.dto.BuildingResponseDTO;
import com.ra.service.BuildingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/buildings")
public class BuildingController {
    @Autowired
    private BuildingService buildingService;

    @GetMapping
    public ResponseEntity<?> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String orderBy
    ) {
        Sort sort = orderBy.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<BuildingResponseDTO> result = buildingService.findAll(pageable);
        return ResponseEntity.status(HttpStatus.OK).body(
                ApiResponse.builder()
                        .success(true)
                        .message("Thành công !")
                        .data(result.getContent())
                        .errors(null)
                        .httpStatus(HttpStatus.OK.value())
                        .build()
        );
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @ModelAttribute BuildingRequestDTO dto) {
        BuildingResponseDTO created = buildingService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.builder()
                        .success(true)
                        .message("Tạo mới  tòa nhà thành công !")
                        .data(created)
                        .errors(null)
                        .httpStatus(HttpStatus.CREATED.value())
                        .build()
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable int id, @Valid @ModelAttribute BuildingRequestDTO dto) {
        BuildingResponseDTO updated = buildingService.update(dto, id);
        return ResponseEntity.status(HttpStatus.OK).body(
                ApiResponse.builder()
                        .success(true)
                        .message("Cập nhật tòa nhà thành công!")
                        .data(updated.getContent())
                        .errors(null)
                        .httpStatus(HttpStatus.OK.value())
                        .build()
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> changStatus(@PathVariable int id, @RequestParam Integer status) {
        BuildingResponseDTO updated = buildingService.changeStatus(id, status);

        return ResponseEntity.status(HttpStatus.OK).body(
                ApiResponse.builder()
                        .success(true)
                        .message("Cập nhật trạng thái quy hoạch thành công !")
                        .data(updated.getContent())
                        .errors(null)
                        .httpStatus(HttpStatus.OK.value())
                        .build()
        );
    }

    @GetMapping("/search")
    public ResponseEntity<?> search(
            @RequestParam(required = false) String buildingName,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        Page<BuildingResponseDTO> result;
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        if (buildingName != null) {
            result = buildingService.searchByBuildingName(buildingName, pageable);
        } else if (status != null) {
            result = buildingService.searchByStatus(status, pageable);
        } else {
            throw new RuntimeException("Thiếu tham số tìm kiếm !");
        }
        if (result.isEmpty()) {
            throw new RuntimeException("Không tìm thấy tòa nhà phù hợp !");
        }
        return ResponseEntity.status(HttpStatus.OK).body(
                ApiResponse.builder()
                        .success(true)
                        .message("Tìm kiếm tòa nhà thành công !")
                        .data(result.getContent())
                        .errors(null)
                        .httpStatus(HttpStatus.OK.value())
                        .build()
        );
    }
}
