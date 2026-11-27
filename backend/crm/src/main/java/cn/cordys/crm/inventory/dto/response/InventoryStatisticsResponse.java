package cn.cordys.crm.inventory.dto.response;

import cn.cordys.common.util.BigDecimalNoTrailingZeroSerializer;
import tools.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 库存看板（只统计一个币种）
 */
@Data
public class InventoryStatisticsResponse {

    @Schema(description = "统计的币种")
    private String currency;

    @Schema(description = "各状态的数量")
    private Map<String, Long> statusCount = new LinkedHashMap<>();

    @Schema(description = "库存中的设备数量")
    private long inStockCount;

    @Schema(description = "库存占用资金（未卖出设备的总成本）")
    @JsonSerialize(using = BigDecimalNoTrailingZeroSerializer.class)
    private BigDecimal inStockCost = BigDecimal.ZERO;

    @Schema(description = "已卖出数量")
    private long soldCount;

    @Schema(description = "总销售额")
    @JsonSerialize(using = BigDecimalNoTrailingZeroSerializer.class)
    private BigDecimal totalRevenue = BigDecimal.ZERO;

    @Schema(description = "总利润")
    @JsonSerialize(using = BigDecimalNoTrailingZeroSerializer.class)
    private BigDecimal totalProfit = BigDecimal.ZERO;

    @Schema(description = "本月卖出数量")
    private long monthSoldCount;

    @Schema(description = "本月利润")
    @JsonSerialize(using = BigDecimalNoTrailingZeroSerializer.class)
    private BigDecimal monthProfit = BigDecimal.ZERO;

    @Schema(description = "平均每台利润")
    @JsonSerialize(using = BigDecimalNoTrailingZeroSerializer.class)
    private BigDecimal avgProfit;

    @Schema(description = "平均卖出天数")
    @JsonSerialize(using = BigDecimalNoTrailingZeroSerializer.class)
    private BigDecimal avgDaysToSell;

    @Schema(description = "平均每小时利润（只算填了小时数的）")
    @JsonSerialize(using = BigDecimalNoTrailingZeroSerializer.class)
    private BigDecimal avgProfitPerHour;

    @Schema(description = "库存超过 30 天的设备数量")
    private long agingCount;

    @Schema(description = "按类别的已售统计")
    private List<GroupStat> byCategory = new ArrayList<>();

    @Schema(description = "按卖出渠道的已售统计")
    private List<GroupStat> byChannel = new ArrayList<>();

    @Data
    public static class GroupStat {
        private String key;
        private long count;
        @JsonSerialize(using = BigDecimalNoTrailingZeroSerializer.class)
        private BigDecimal profit = BigDecimal.ZERO;
    }
}
