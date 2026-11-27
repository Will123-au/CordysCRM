package cn.cordys.crm.inventory.constants;

import java.util.Arrays;

/**
 * 单台设备的库存状态
 */
public enum InventoryDeviceStatus {
    /** 已下单，还没到手 */
    IN_TRANSIT,
    /** 翻新 / 测试中 */
    REFURBISHING,
    /** 已发帖，在售 */
    LISTED,
    /** 客户已预订 */
    RESERVED,
    /** 已卖出 */
    SOLD,
    /** 报废、自用、拆件 */
    WRITTEN_OFF;

    public static boolean isValid(String value) {
        return Arrays.stream(values()).anyMatch(v -> v.name().equals(value));
    }

    /**
     * 还算作库存（占用资金）的状态
     */
    public static boolean isInStock(String value) {
        return IN_TRANSIT.name().equals(value)
                || REFURBISHING.name().equals(value)
                || LISTED.name().equals(value)
                || RESERVED.name().equals(value);
    }
}
