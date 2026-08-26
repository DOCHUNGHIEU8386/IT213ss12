package com.example.it213ss12.bai3;

import java.time.LocalDate;

/**
 * DTO công khai dùng để trả thông tin tracking đơn hàng.
 *
 * Chỉ chứa những dữ liệu cần thiết cho việc theo dõi đơn hàng.
 * Tuyệt đối không chứa thông tin PII hoặc thông tin tài chính của khách hàng.
 */
public record ShipmentPublicStatusDTO(
        String trackingCode,
        String shipperName,
        String currentLocation,
        String status,
        LocalDate estimatedDeliveryDate
) {
}