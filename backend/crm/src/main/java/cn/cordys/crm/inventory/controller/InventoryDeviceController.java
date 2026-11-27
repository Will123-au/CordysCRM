package cn.cordys.crm.inventory.controller;

import cn.cordys.common.constants.PermissionConstants;
import cn.cordys.common.pager.Pager;
import cn.cordys.context.OrganizationContext;
import cn.cordys.crm.inventory.dto.request.InventoryDeviceEditRequest;
import cn.cordys.crm.inventory.dto.request.InventoryDevicePageRequest;
import cn.cordys.crm.inventory.dto.request.InventoryDeviceStatusRequest;
import cn.cordys.crm.inventory.dto.response.InventoryDeviceResponse;
import cn.cordys.crm.inventory.dto.response.InventoryListingResponse;
import cn.cordys.crm.inventory.dto.response.InventoryStatisticsResponse;
import cn.cordys.crm.inventory.service.InventoryDeviceService;
import cn.cordys.security.SessionUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.NotEmpty;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "设备库存")
@RestController
@RequestMapping("/inventory/device")
public class InventoryDeviceController {

    @Resource
    private InventoryDeviceService inventoryDeviceService;

    @PostMapping("/page")
    @RequiresPermissions(PermissionConstants.INVENTORY_READ)
    @Operation(summary = "设备列表")
    public Pager<List<InventoryDeviceResponse>> list(@Validated @RequestBody InventoryDevicePageRequest request) {
        return inventoryDeviceService.list(request, OrganizationContext.getOrganizationId());
    }

    @GetMapping("/get/{id}")
    @RequiresPermissions(PermissionConstants.INVENTORY_READ)
    @Operation(summary = "设备详情")
    public InventoryDeviceResponse get(@PathVariable String id) {
        return inventoryDeviceService.get(id, OrganizationContext.getOrganizationId());
    }

    @PostMapping("/add")
    @RequiresPermissions(PermissionConstants.INVENTORY_ADD)
    @Operation(summary = "新增设备")
    public InventoryDeviceResponse add(@Validated @RequestBody InventoryDeviceEditRequest request) {
        return inventoryDeviceService.add(request, SessionUtils.getUserId(), OrganizationContext.getOrganizationId());
    }

    @PostMapping("/update")
    @RequiresPermissions(PermissionConstants.INVENTORY_UPDATE)
    @Operation(summary = "编辑设备")
    public InventoryDeviceResponse update(@Validated @RequestBody InventoryDeviceEditRequest request) {
        return inventoryDeviceService.update(request, SessionUtils.getUserId(), OrganizationContext.getOrganizationId());
    }

    @PostMapping("/status")
    @RequiresPermissions(PermissionConstants.INVENTORY_UPDATE)
    @Operation(summary = "快速改状态（卖出时带成交价）")
    public InventoryDeviceResponse updateStatus(@Validated @RequestBody InventoryDeviceStatusRequest request) {
        return inventoryDeviceService.updateStatus(request, SessionUtils.getUserId(), OrganizationContext.getOrganizationId());
    }

    @GetMapping("/delete/{id}")
    @RequiresPermissions(PermissionConstants.INVENTORY_DELETE)
    @Operation(summary = "删除设备")
    public void delete(@PathVariable String id) {
        inventoryDeviceService.delete(id, OrganizationContext.getOrganizationId());
    }

    @PostMapping("/batch/delete")
    @RequiresPermissions(PermissionConstants.INVENTORY_DELETE)
    @Operation(summary = "批量删除设备")
    public void batchDelete(@RequestBody @NotEmpty List<String> ids) {
        inventoryDeviceService.batchDelete(ids, OrganizationContext.getOrganizationId());
    }

    @GetMapping("/statistics")
    @RequiresPermissions(PermissionConstants.INVENTORY_READ)
    @Operation(summary = "库存看板")
    public InventoryStatisticsResponse statistics(@RequestParam(required = false) String currency,
                                                  @RequestParam(required = false) String timeZone) {
        return inventoryDeviceService.statistics(OrganizationContext.getOrganizationId(), currency, timeZone);
    }

    @GetMapping("/listing/{id}")
    @RequiresPermissions(PermissionConstants.INVENTORY_READ)
    @Operation(summary = "生成发帖文字（lang=zh 小红书 / en Marketplace）")
    public InventoryListingResponse listing(@PathVariable String id, @RequestParam(required = false, defaultValue = "zh") String lang) {
        return inventoryDeviceService.listingText(id, lang, OrganizationContext.getOrganizationId());
    }
}
