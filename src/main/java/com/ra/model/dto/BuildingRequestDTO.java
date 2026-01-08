package com.ra.model.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class BuildingRequestDTO {
    @NotBlank(message = "Tên tòa nhà không được để trống !")
    private String buildingName;

    @NotNull(message = "Diện tích xây dựng không được để trống !")
    @Positive(message = "Diện tích xây dựng phải > 0")
    private Double buildingArea;

    @NotBlank(message = "Đơn vị diện tích xây dựng không được để trống !")
    private String areaUnit;

    @NotNull(message = "Ngày khởi công không được để trống !")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date startDate;

    @NotNull(message = "Thời gian xây dựng không được để trống !")
    @Min(value = 1, message = "Thời gian xây dựng phải >= 1")
    private Integer time;

    @NotBlank(message = "Đơn vị tính thời gian xây dựng không được để trống !")
    private String timeUnit;

    private MultipartFile design; // up ảnh

    @NotBlank(message = "Nội dung xây dựng không được để trống")
    private String content;

    private Integer status;
}
