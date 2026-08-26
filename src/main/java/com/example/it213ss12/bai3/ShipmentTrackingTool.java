package com.example.it213ss12.bai3;

import com.rikkei.mcp.entity.Shipment;
import com.rikkei.mcp.repository.ShipmentRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

/**
 * MCP Tool dùng để tra cứu trạng thái vận đơn.
 *
 * Nguyên tắc bảo mật:
 * Không trả trực tiếp Shipment Entity cho AI.
 * Entity được ánh xạ sang ShipmentPublicStatusDTO trước khi trả về.
 */
@Component
public class ShipmentTrackingTool {

    private final ShipmentRepository shipmentRepository;

    public ShipmentTrackingTool(ShipmentRepository shipmentRepository) {
        this.shipmentRepository = shipmentRepository;
    }

    @Tool(
            name = "get_shipment_status",
            description = "Tra cứu trạng thái và thông tin vận chuyển cơ bản theo mã vận đơn"
    )
    public ShipmentPublicStatusDTO getShipmentStatus(
            @ToolParam(description = "Mã vận đơn, ví dụ: RK-88219")
            String trackingCode
    ) {

        Shipment shipment = shipmentRepository
                .findByTrackingCode(trackingCode)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Không tìm thấy vận đơn: " + trackingCode
                        )
                );

        /*
         * Không trả trực tiếp:
         *
         * return shipment;
         *
         * Vì Shipment có thể chứa:
         * - customerFullName
         * - customerPhone
         * - customerAddress
         * - customerWalletBalance
         *
         * Thay vào đó chỉ expose dữ liệu cần thiết.
         */
        return new ShipmentPublicStatusDTO(
                shipment.getTrackingCode(),
                shipment.getShipperName(),
                shipment.getCurrentLocation(),
                shipment.getStatus(),
                shipment.getEstimatedDeliveryDate()
        );
    }
}