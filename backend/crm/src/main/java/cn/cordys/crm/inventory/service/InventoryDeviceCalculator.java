package cn.cordys.crm.inventory.service;

import cn.cordys.crm.inventory.constants.InventoryDeviceStatus;
import cn.cordys.crm.inventory.domain.InventoryDevice;
import cn.cordys.crm.inventory.dto.response.InventoryDeviceResponse;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.concurrent.TimeUnit;

/**
 * 利润、库存天数等计算。纯函数，方便单元测试。
 */
public final class InventoryDeviceCalculator {

    private InventoryDeviceCalculator() {
    }

    public static BigDecimal nz(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    public static BigDecimal totalCost(InventoryDevice d) {
        return nz(d.getPurchasePrice()).add(nz(d.getPartsCost())).add(nz(d.getOtherCost()));
    }

    /**
     * 只有已卖出且有成交价时才有利润
     */
    public static BigDecimal profit(InventoryDevice d) {
        if (!InventoryDeviceStatus.SOLD.name().equals(d.getStatus()) || d.getSalePrice() == null) {
            return null;
        }
        return d.getSalePrice().subtract(totalCost(d));
    }

    public static BigDecimal profitMargin(InventoryDevice d) {
        BigDecimal profit = profit(d);
        if (profit == null || d.getSalePrice().signum() == 0) {
            return null;
        }
        return profit.multiply(BigDecimal.valueOf(100)).divide(d.getSalePrice(), 1, RoundingMode.HALF_UP);
    }

    public static BigDecimal profitPerHour(InventoryDevice d) {
        BigDecimal profit = profit(d);
        if (profit == null || d.getHoursSpent() == null || d.getHoursSpent().signum() <= 0) {
            return null;
        }
        return profit.divide(d.getHoursSpent(), 2, RoundingMode.HALF_UP);
    }

    /**
     * 未卖出时，按挂牌价估算利润
     */
    public static BigDecimal expectedProfit(InventoryDevice d) {
        if (InventoryDeviceStatus.SOLD.name().equals(d.getStatus()) || d.getListPrice() == null) {
            return null;
        }
        return d.getListPrice().subtract(totalCost(d));
    }

    /**
     * 进货日期（没有就用创建时间）到卖出日期（没卖就到 now）的天数
     */
    public static Long daysInStock(InventoryDevice d, long now) {
        Long start = d.getPurchaseDate() != null ? d.getPurchaseDate() : d.getCreateTime();
        if (start == null) {
            return null;
        }
        long end;
        if (InventoryDeviceStatus.SOLD.name().equals(d.getStatus()) && d.getSaleDate() != null) {
            end = d.getSaleDate();
        } else {
            end = now;
        }
        return Math.max(0L, TimeUnit.MILLISECONDS.toDays(end - start));
    }

    public static <T extends InventoryDeviceResponse> T fill(T r, long now) {
        r.setTotalCost(totalCost(r));
        r.setProfit(profit(r));
        r.setProfitMargin(profitMargin(r));
        r.setProfitPerHour(profitPerHour(r));
        r.setExpectedProfit(expectedProfit(r));
        r.setDaysInStock(daysInStock(r, now));
        return r;
    }
}
