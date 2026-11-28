package cn.cordys.crm.inventory.controller;

import cn.cordys.common.constants.PermissionConstants;
import cn.cordys.common.dto.SortRequest;
import cn.cordys.common.pager.Pager;
import cn.cordys.crm.base.BaseTest;
import cn.cordys.crm.inventory.domain.InventoryDevice;
import cn.cordys.crm.inventory.dto.request.InventoryDeviceEditRequest;
import cn.cordys.crm.inventory.dto.request.InventoryDevicePageRequest;
import cn.cordys.crm.inventory.dto.request.InventoryDeviceStatusRequest;
import cn.cordys.crm.inventory.dto.response.InventoryDeviceResponse;
import cn.cordys.crm.inventory.dto.response.InventoryListingResponse;
import cn.cordys.crm.inventory.dto.response.InventoryStatisticsResponse;
import cn.cordys.mybatis.BaseMapper;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.List;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class InventoryDeviceControllerTests extends BaseTest {

    private static final String BASE_PATH = "/inventory/device/";
    private static String deviceId;
    private static String secondId;

    @Resource
    private BaseMapper<InventoryDevice> inventoryDeviceMapper;

    @Override
    protected String getBasePath() {
        return BASE_PATH;
    }

    private InventoryDeviceEditRequest laptop() {
        InventoryDeviceEditRequest request = new InventoryDeviceEditRequest();
        request.setCategory("LAPTOP");
        request.setStatus("REFURBISHING");
        request.setBrand("Lenovo");
        request.setModel("ThinkPad T14 Gen 2");
        request.setSpec("i5-1135G7 / 16GB / 512GB");
        request.setDeviceNo("T14-001");
        request.setBatteryHealth(88);
        request.setPurchaseSource("Grays");
        request.setPurchaseDate(System.currentTimeMillis() - 10L * 24 * 60 * 60 * 1000);
        request.setPurchasePrice(new BigDecimal("200"));
        request.setPartsCost(new BigDecimal("60"));
        request.setListPrice(new BigDecimal("450"));
        return request;
    }

    @Test
    @Order(1)
    void add() throws Exception {
        MvcResult result = requestPostWithOkAndReturn("add", laptop());
        InventoryDeviceResponse device = getResultData(result, InventoryDeviceResponse.class);
        deviceId = device.getId();

        Assertions.assertEquals("AUD", device.getCurrency());
        Assertions.assertEquals(0, new BigDecimal("260").compareTo(device.getTotalCost()));
        Assertions.assertEquals(0, new BigDecimal("190").compareTo(device.getExpectedProfit()));
        Assertions.assertNull(device.getProfit());
        Assertions.assertEquals(10L, device.getDaysInStock());

        InventoryDevice db = inventoryDeviceMapper.selectByPrimaryKey(deviceId);
        Assertions.assertEquals(DEFAULT_ORGANIZATION_ID, db.getOrganizationId());
        Assertions.assertEquals(0, BigDecimal.ZERO.compareTo(db.getOtherCost()));

        // 第二台：人民币、网络设备
        InventoryDeviceEditRequest second = laptop();
        second.setCategory("NETWORK");
        second.setModel("Deco X50");
        second.setCurrency("cny");
        second.setDeviceNo("DECO-001");
        secondId = getResultData(requestPostWithOkAndReturn("add", second), InventoryDeviceResponse.class).getId();

        requestPostPermissionTest(PermissionConstants.INVENTORY_ADD, "add", laptop());
    }

    @Test
    @Order(2)
    void addInvalid() throws Exception {
        InventoryDeviceEditRequest badCategory = laptop();
        badCategory.setCategory("PHONE");
        requestPost("add", badCategory).andExpect(status().is5xxServerError());

        InventoryDeviceEditRequest soldWithoutPrice = laptop();
        soldWithoutPrice.setStatus("SOLD");
        requestPost("add", soldWithoutPrice).andExpect(status().is5xxServerError());

        InventoryDeviceEditRequest badCurrency = laptop();
        badCurrency.setCurrency("USD");
        requestPost("add", badCurrency).andExpect(status().is5xxServerError());

        InventoryDeviceEditRequest badCustomer = laptop();
        badCustomer.setCustomerId("not-exist");
        requestPost("add", badCustomer).andExpect(status().is5xxServerError());

        InventoryDeviceEditRequest noModel = laptop();
        noModel.setModel(null);
        requestPost("add", noModel).andExpect(status().isBadRequest());
    }

    @Test
    @Order(3)
    void page() throws Exception {
        InventoryDevicePageRequest request = new InventoryDevicePageRequest();
        request.setCurrent(1);
        request.setPageSize(10);
        request.setCurrency("AUD");
        request.setKeyword("T14");
        SortRequest sort = new SortRequest();
        sort.setName("purchasePrice");
        sort.setType("asc");
        request.setSort(sort);

        Pager<List<InventoryDeviceResponse>> pager = getPageResult(requestPostWithOkAndReturn("page", request),
                InventoryDeviceResponse.class);
        Assertions.assertTrue(pager.getList().stream().anyMatch(d -> deviceId.equals(d.getId())));
        Assertions.assertTrue(pager.getList().stream().noneMatch(d -> secondId.equals(d.getId())));
        Assertions.assertTrue(pager.getList().stream().allMatch(d -> d.getTotalCost() != null));

        // 只看库存中 + 类别
        request.setKeyword(null);
        request.setCurrency("CNY");
        request.setCategory("NETWORK");
        request.setInStockOnly(true);
        pager = getPageResult(requestPostWithOkAndReturn("page", request), InventoryDeviceResponse.class);
        Assertions.assertEquals(1, pager.getList().size());
        Assertions.assertEquals(secondId, pager.getList().getFirst().getId());

        // 不在白名单的排序字段会被忽略，不报错
        sort.setName("model; drop table inventory_device");
        requestPostWithOk("page", request);

        requestPostPermissionTest(PermissionConstants.INVENTORY_READ, "page", request);
    }

    @Test
    @Order(4)
    void update() throws Exception {
        InventoryDeviceEditRequest request = laptop();
        request.setId(deviceId);
        request.setStatus("LISTED");
        request.setListingUrl("https://example.com/item/1");
        request.setBatteryHealth(null);
        request.setPartsCost(null);
        InventoryDeviceResponse device = getResultData(requestPostWithOkAndReturn("update", request),
                InventoryDeviceResponse.class);

        Assertions.assertEquals("LISTED", device.getStatus());
        // 编辑时可以把字段清空
        Assertions.assertNull(device.getBatteryHealth());
        Assertions.assertEquals(0, new BigDecimal("200").compareTo(device.getTotalCost()));

        requestPostPermissionTest(PermissionConstants.INVENTORY_UPDATE, "update", request);
    }

    @Test
    @Order(5)
    void sell() throws Exception {
        InventoryDeviceStatusRequest noPrice = new InventoryDeviceStatusRequest();
        noPrice.setId(deviceId);
        noPrice.setStatus("SOLD");
        requestPost("status", noPrice).andExpect(status().is5xxServerError());

        InventoryDeviceStatusRequest request = new InventoryDeviceStatusRequest();
        request.setId(deviceId);
        request.setStatus("SOLD");
        request.setSalePrice(new BigDecimal("420"));
        request.setSaleChannel("FB Marketplace");
        request.setBuyerName("Tom");
        InventoryDeviceResponse device = getResultData(requestPostWithOkAndReturn("status", request),
                InventoryDeviceResponse.class);

        Assertions.assertEquals("SOLD", device.getStatus());
        Assertions.assertNotNull(device.getSaleDate());
        Assertions.assertEquals(0, new BigDecimal("220").compareTo(device.getProfit()));
        Assertions.assertNull(device.getExpectedProfit());

        requestPostPermissionTest(PermissionConstants.INVENTORY_UPDATE, "status", request);
    }

    @Test
    @Order(6)
    void getAndListing() throws Exception {
        InventoryDeviceResponse device = getResultData(requestGetWithOkAndReturn("get/{0}", deviceId),
                InventoryDeviceResponse.class);
        Assertions.assertEquals("Tom", device.getBuyerName());
        Assertions.assertNotNull(device.getCreateUserName());

        requestGet("get/{0}", "not-exist").andExpect(status().is5xxServerError());

        InventoryListingResponse zh = getResultData(requestGetWithOkAndReturn("listing/{0}?lang=zh", secondId),
                InventoryListingResponse.class);
        Assertions.assertTrue(zh.getText().contains("Deco X50"));
        Assertions.assertTrue(zh.getText().contains("¥450"));
        InventoryListingResponse en = getResultData(requestGetWithOkAndReturn("listing/{0}?lang=en", secondId),
                InventoryListingResponse.class);
        Assertions.assertTrue(en.getText().startsWith("[Refurbished & Tested]"));

        requestGetPermissionTest(PermissionConstants.INVENTORY_READ, "get/{0}", deviceId);
    }

    @Test
    @Order(7)
    void statistics() throws Exception {
        InventoryStatisticsResponse stat = getResultData(
                requestGetWithOkAndReturn("statistics?currency=AUD&timeZone=Australia/Brisbane"),
                InventoryStatisticsResponse.class);
        Assertions.assertEquals("AUD", stat.getCurrency());
        Assertions.assertTrue(stat.getSoldCount() >= 1);
        Assertions.assertTrue(stat.getTotalProfit().compareTo(new BigDecimal("220")) >= 0);
        Assertions.assertTrue(stat.getMonthSoldCount() >= 1);

        InventoryStatisticsResponse cny = getResultData(requestGetWithOkAndReturn("statistics?currency=CNY"),
                InventoryStatisticsResponse.class);
        Assertions.assertEquals(1, cny.getInStockCount());
        Assertions.assertEquals(0, new BigDecimal("260").compareTo(cny.getInStockCost()));

        requestGet("statistics?currency=USD").andExpect(status().is5xxServerError());

        requestGetPermissionTest(PermissionConstants.INVENTORY_READ, "statistics");
    }

    @Test
    @Order(8)
    void delete() throws Exception {
        requestGetWithOk("delete/{0}", deviceId);
        Assertions.assertNull(inventoryDeviceMapper.selectByPrimaryKey(deviceId));

        requestPostWithOk("batch/delete", List.of(secondId, "not-exist"));
        Assertions.assertNull(inventoryDeviceMapper.selectByPrimaryKey(secondId));

        requestGetPermissionTest(PermissionConstants.INVENTORY_DELETE, "delete/{0}", "not-exist");
    }
}
