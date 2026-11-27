package cn.cordys.crm.inventory.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 快速改状态。改成 SOLD 时需要成交价，卖出日期不填就用今天。
 */
@Data
public class InventoryDeviceStatusRequest {

    @NotBlank
    @Size(max = 32)
    private String id;

    @NotBlank
    @Size(max = 32)
    @Schema(description = "新状态")
    private String status;

    @DecimalMin(value = "0.00")
    @DecimalMax(value = "100000000.00")
    private BigDecimal salePrice;

    private Long saleDate;

    @Size(max = 64)
    private String saleChannel;

    @Size(max = 32)
    private String customerId;

    @Size(max = 128)
    private String buyerName;
}
