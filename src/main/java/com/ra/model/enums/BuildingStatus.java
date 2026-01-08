package com.ra.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter

public enum BuildingStatus {
    CANCELLED(0, "Đã hủy bỏ"),
    IN_PROGRESS(1, "Đang thực hiện"),
    COMPLETED(2, "Đã hoàn thành");

    private final int value;
    private final String label;

    public static BuildingStatus fromValue(Integer value) {
        if (value == null) {
            return IN_PROGRESS;
        }
        for (BuildingStatus status : BuildingStatus.values()) {
            if (status.getValue() == value) {
                return status;
            }
        }
        throw new IllegalArgumentException("Trạng thái không hợp lệ: " + value + "(Các giá trị hợp lệ là: 0, 1, 2)");
    }

}
