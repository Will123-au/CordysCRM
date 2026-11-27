package cn.cordys.crm.inventory.dto.request;

import cn.cordys.common.dto.BasePageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class InventoryDevicePageRequest extends BasePageRequest {

    @Schema(description = "状态（可多选）")
    private List<String> statuses;

    @Schema(description = "类别")
    private String category;

    @Schema(description = "只看库存中（未卖出、未报废）")
    private Boolean inStockOnly;

    @Schema(description = "币种，AUD / CNY，为空则全部")
    private String currency;
}
