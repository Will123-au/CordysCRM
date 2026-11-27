package cn.cordys.crm.inventory.constants;

import java.util.Arrays;

/**
 * 设备类别
 */
public enum InventoryDeviceCategory {
    LAPTOP,
    DESKTOP,
    NETWORK,
    NAS,
    ACCESSORY,
    OTHER;

    public static boolean isValid(String value) {
        return Arrays.stream(values()).anyMatch(v -> v.name().equals(value));
    }
}
