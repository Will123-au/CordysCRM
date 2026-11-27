package cn.cordys.crm.inventory.service;

import cn.cordys.crm.inventory.domain.InventoryDevice;
import cn.cordys.crm.inventory.dto.response.InventoryStatisticsResponse;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

/**
 * 纯计算的单元测试，不需要数据库
 */
class InventoryDeviceCalculatorTest {

    private static final ZoneId ZONE = ZoneId.of("Australia/Brisbane");
    private static final long DAY = 24L * 60 * 60 * 1000;

    private static long at(int year, int month, int day) {
        return LocalDate.of(year, month, day).atStartOfDay(ZONE).toInstant().toEpochMilli();
    }

    private static InventoryDevice device(String status, String purchase, String parts, String sale) {
        InventoryDevice d = new InventoryDevice();
        d.setCategory("LAPTOP");
        d.setStatus(status);
        d.setCurrency("AUD");
        d.setPurchasePrice(new BigDecimal(purchase));
        d.setPartsCost(parts == null ? null : new BigDecimal(parts));
        d.setSalePrice(sale == null ? null : new BigDecimal(sale));
        return d;
    }

    @Test
    void soldDeviceHasProfitMarginAndPerHour() {
        InventoryDevice d = device("SOLD", "200", "60", "450");
        d.setHoursSpent(new BigDecimal("4"));

        Assertions.assertEquals(0, new BigDecimal("260").compareTo(InventoryDeviceCalculator.totalCost(d)));
        Assertions.assertEquals(0, new BigDecimal("190").compareTo(InventoryDeviceCalculator.profit(d)));
        Assertions.assertEquals(0, new BigDecimal("42.2").compareTo(InventoryDeviceCalculator.profitMargin(d)));
        Assertions.assertEquals(0, new BigDecimal("47.50").compareTo(InventoryDeviceCalculator.profitPerHour(d)));
        Assertions.assertNull(InventoryDeviceCalculator.expectedProfit(d));
    }

    @Test
    void unsoldDeviceHasNoProfitButExpectedProfit() {
        InventoryDevice d = device("LISTED", "200", null, null);
        d.setListPrice(new BigDecimal("399"));

        Assertions.assertNull(InventoryDeviceCalculator.profit(d));
        Assertions.assertNull(InventoryDeviceCalculator.profitPerHour(d));
        Assertions.assertEquals(0, new BigDecimal("199").compareTo(InventoryDeviceCalculator.expectedProfit(d)));
    }

    @Test
    void daysInStockUsesSaleDateWhenSold() {
        InventoryDevice d = device("SOLD", "100", null, "150");
        d.setPurchaseDate(at(2026, 11, 1));
        d.setSaleDate(at(2026, 11, 11));
        Assertions.assertEquals(10L, InventoryDeviceCalculator.daysInStock(d, at(2026, 12, 31)));

        InventoryDevice listed = device("LISTED", "100", null, null);
        listed.setPurchaseDate(at(2026, 11, 1));
        Assertions.assertEquals(5L, InventoryDeviceCalculator.daysInStock(listed, at(2026, 11, 1) + 5 * DAY));
    }

    @Test
    void statisticsSplitsStockSoldAndThisMonth() {
        long now = at(2026, 11, 27);

        InventoryDevice soldThisMonth = device("SOLD", "200", "50", "400");
        soldThisMonth.setPurchaseDate(at(2026, 11, 1));
        soldThisMonth.setSaleDate(at(2026, 11, 11));
        soldThisMonth.setSaleChannel("FB Marketplace");
        soldThisMonth.setHoursSpent(new BigDecimal("3"));

        InventoryDevice soldLastMonth = device("SOLD", "100", null, "180");
        soldLastMonth.setPurchaseDate(at(2026, 10, 1));
        soldLastMonth.setSaleDate(at(2026, 10, 21));
        soldLastMonth.setSaleChannel("Gumtree");

        InventoryDevice oldStock = device("LISTED", "300", "20", null);
        oldStock.setPurchaseDate(at(2026, 9, 1));

        InventoryDevice newStock = device("REFURBISHING", "150", null, null);
        newStock.setPurchaseDate(at(2026, 11, 20));

        InventoryDevice writtenOff = device("WRITTEN_OFF", "50", null, null);

        InventoryStatisticsResponse s = InventoryDeviceService.buildStatistics(
                List.of(soldThisMonth, soldLastMonth, oldStock, newStock, writtenOff), "AUD", ZONE, now);

        Assertions.assertEquals(2, s.getInStockCount());
        Assertions.assertEquals(0, new BigDecimal("470").compareTo(s.getInStockCost()));
        Assertions.assertEquals(1, s.getAgingCount());
        Assertions.assertEquals(2, s.getSoldCount());
        Assertions.assertEquals(0, new BigDecimal("580").compareTo(s.getTotalRevenue()));
        Assertions.assertEquals(0, new BigDecimal("230").compareTo(s.getTotalProfit()));
        Assertions.assertEquals(1, s.getMonthSoldCount());
        Assertions.assertEquals(0, new BigDecimal("150").compareTo(s.getMonthProfit()));
        Assertions.assertEquals(0, new BigDecimal("115").compareTo(s.getAvgProfit()));
        Assertions.assertEquals(0, new BigDecimal("15").compareTo(s.getAvgDaysToSell()));
        Assertions.assertEquals(0, new BigDecimal("50").compareTo(s.getAvgProfitPerHour()));
        Assertions.assertEquals(1L, s.getStatusCount().get("WRITTEN_OFF"));
        Assertions.assertEquals("FB Marketplace", s.getByChannel().getFirst().getKey());
    }

    @Test
    void listingTemplateOnlyUsesEnteredInfo() {
        InventoryDevice d = device("LISTED", "200", null, null);
        d.setBrand("Lenovo");
        d.setModel("ThinkPad T14");
        d.setSpec("i5 / 16GB / 512GB");
        d.setListPrice(new BigDecimal("450.00"));

        String zh = InventoryListingTemplate.render(d, "zh");
        Assertions.assertTrue(zh.contains("Lenovo ThinkPad T14 / i5 / 16GB / 512GB"));
        Assertions.assertTrue(zh.contains("$450"));
        Assertions.assertFalse(zh.contains("电池健康"));

        d.setBatteryHealth(87);
        String en = InventoryListingTemplate.render(d, "en");
        Assertions.assertTrue(en.contains("Battery health 87%"));
    }
}
