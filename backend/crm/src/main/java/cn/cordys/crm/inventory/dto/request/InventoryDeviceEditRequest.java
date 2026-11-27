package cn.cordys.crm.inventory.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 新增 / 编辑设备。新增时 id 为空，编辑时必须有 id。
 */
@Data
public class InventoryDeviceEditRequest {

    @Schema(description = "id，编辑时必填")
    @Size(max = 32)
    private String id;

    @Size(max = 64)
    @Schema(description = "设备编号")
    private String deviceNo;

    @NotBlank
    @Size(max = 32)
    @Schema(description = "类别", requiredMode = Schema.RequiredMode.REQUIRED)
    private String category;

    @Size(max = 64)
    private String brand;

    @NotBlank
    @Size(max = 128)
    @Schema(description = "型号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String model;

    @Size(max = 128)
    private String serialNumber;

    @Size(max = 500)
    private String spec;

    @Size(max = 8)
    private String conditionGrade;

    @Min(0)
    @Max(100)
    private Integer batteryHealth;

    @Size(max = 5000)
    private String testNotes;

    @NotBlank
    @Size(max = 32)
    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED)
    private String status;

    @Size(max = 8)
    @Schema(description = "币种，默认 AUD")
    private String currency;

    @Size(max = 64)
    private String purchaseSource;

    private Long purchaseDate;

    @NotNull
    @DecimalMin(value = "0.00")
    @DecimalMax(value = "100000000.00")
    @Schema(description = "买价", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal purchasePrice;

    @DecimalMin(value = "0.00")
    @DecimalMax(value = "100000000.00")
    private BigDecimal partsCost;

    @DecimalMin(value = "0.00")
    @DecimalMax(value = "100000000.00")
    private BigDecimal otherCost;

    @DecimalMin(value = "0.00")
    @DecimalMax(value = "100000000.00")
    private BigDecimal listPrice;

    @Size(max = 500)
    private String listingUrl;

    private Long saleDate;

    @DecimalMin(value = "0.00")
    @DecimalMax(value = "100000000.00")
    private BigDecimal salePrice;

    @Size(max = 64)
    private String saleChannel;

    @Size(max = 32)
    private String customerId;

    @Size(max = 128)
    private String buyerName;

    @DecimalMin(value = "0.00")
    @DecimalMax(value = "10000.00")
    private BigDecimal hoursSpent;

    @Size(max = 5000)
    private String remark;
}
