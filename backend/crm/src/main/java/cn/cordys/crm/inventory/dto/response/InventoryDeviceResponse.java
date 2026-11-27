package cn.cordys.crm.inventory.dto.response;

import cn.cordys.common.util.BigDecimalNoTrailingZeroSerializer;
import cn.cordys.crm.inventory.domain.InventoryDevice;
import tools.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
public class InventoryDeviceResponse extends InventoryDevice {

    @Schema(description = "总成本 = 买价 + 配件 + 其他")
    @JsonSerialize(using = BigDecimalNoTrailingZeroSerializer.class)
    private BigDecimal totalCost;

    @Schema(description = "利润 = 成交价 - 总成本（未卖出为空）")
    @JsonSerialize(using = BigDecimalNoTrailingZeroSerializer.class)
    private BigDecimal profit;

    @Schema(description = "利润率 %（利润 / 成交价）")
    @JsonSerialize(using = BigDecimalNoTrailingZeroSerializer.class)
    private BigDecimal profitMargin;

    @Schema(description = "每小时利润")
    @JsonSerialize(using = BigDecimalNoTrailingZeroSerializer.class)
    private BigDecimal profitPerHour;

    @Schema(description = "预计利润 = 挂牌价 - 总成本（未卖出时参考）")
    @JsonSerialize(using = BigDecimalNoTrailingZeroSerializer.class)
    private BigDecimal expectedProfit;

    @Schema(description = "库存天数：进货到卖出（未卖出则到今天）")
    private Long daysInStock;

    @Schema(description = "关联客户名称")
    private String customerName;

    @Schema(description = "创建人名称")
    private String createUserName;

    @Schema(description = "更新人名称")
    private String updateUserName;
}
