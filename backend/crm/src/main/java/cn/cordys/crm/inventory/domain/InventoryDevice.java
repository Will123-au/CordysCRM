package cn.cordys.crm.inventory.domain;

import cn.cordys.common.domain.BaseModel;
import cn.cordys.common.util.BigDecimalNoTrailingZeroSerializer;
import tools.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Table;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 单台设备（二手电脑、网络设备、NAS 等）
 */
@Data
@Table(name = "inventory_device")
public class InventoryDevice extends BaseModel {

    @Schema(description = "组织机构id")
    private String organizationId;

    @Schema(description = "设备编号，例如 T14-003")
    private String deviceNo;

    @Schema(description = "类别：LAPTOP/DESKTOP/NETWORK/NAS/ACCESSORY/OTHER")
    private String category;

    @Schema(description = "品牌")
    private String brand;

    @Schema(description = "型号")
    private String model;

    @Schema(description = "序列号")
    private String serialNumber;

    @Schema(description = "配置，例如 i5-1135G7 / 16GB / 512GB")
    private String spec;

    @Schema(description = "成色：A/B/C")
    private String conditionGrade;

    @Schema(description = "电池健康 %")
    private Integer batteryHealth;

    @Schema(description = "测试记录")
    private String testNotes;

    @Schema(description = "状态：IN_TRANSIT/REFURBISHING/LISTED/RESERVED/SOLD/WRITTEN_OFF")
    private String status;

    @Schema(description = "币种：AUD/CNY")
    private String currency;

    @Schema(description = "进货来源，例如 Grays、公司清仓、个人")
    private String purchaseSource;

    @Schema(description = "进货日期（时间戳）")
    private Long purchaseDate;

    @Schema(description = "买价")
    @JsonSerialize(using = BigDecimalNoTrailingZeroSerializer.class)
    private BigDecimal purchasePrice;

    @Schema(description = "配件成本（SSD、内存、电池等）")
    @JsonSerialize(using = BigDecimalNoTrailingZeroSerializer.class)
    private BigDecimal partsCost;

    @Schema(description = "其他成本（运费、平台费等）")
    @JsonSerialize(using = BigDecimalNoTrailingZeroSerializer.class)
    private BigDecimal otherCost;

    @Schema(description = "挂牌价")
    @JsonSerialize(using = BigDecimalNoTrailingZeroSerializer.class)
    private BigDecimal listPrice;

    @Schema(description = "帖子链接")
    private String listingUrl;

    @Schema(description = "卖出日期（时间戳）")
    private Long saleDate;

    @Schema(description = "成交价")
    @JsonSerialize(using = BigDecimalNoTrailingZeroSerializer.class)
    private BigDecimal salePrice;

    @Schema(description = "卖出渠道")
    private String saleChannel;

    @Schema(description = "关联客户id")
    private String customerId;

    @Schema(description = "买家名称")
    private String buyerName;

    @Schema(description = "花的小时（沟通 + 翻新 + 面交）")
    @JsonSerialize(using = BigDecimalNoTrailingZeroSerializer.class)
    private BigDecimal hoursSpent;

    @Schema(description = "备注")
    private String remark;
}
