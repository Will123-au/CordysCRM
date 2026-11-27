package cn.cordys.crm.inventory.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class InventoryListingResponse {
    @Schema(description = "发帖文字")
    private String text;
}
