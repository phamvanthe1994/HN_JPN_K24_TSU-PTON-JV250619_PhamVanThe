package com.ra.model.dto;

import lombok.*;

import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class BuildingResponseDTO {
    private int id;
    private String buildingName;
    private double buildingArea;
    private String areaUnit;
    private Date startDate;
    private Integer time;
    private String timeUnit;
    private String design; //URL ảnh
    private String content;
    private Integer status;
    // 10 field
}
