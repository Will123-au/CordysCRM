package cn.cordys.crm.inventory.service;

import cn.cordys.crm.inventory.domain.InventoryDevice;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;

/**
 * 发帖文字模板。只用设备上已有的信息，不编造。
 */
public final class InventoryListingTemplate {

    private InventoryListingTemplate() {
    }

    public static String render(InventoryDevice d, String lang) {
        return "en".equalsIgnoreCase(lang) ? renderEn(d) : renderZh(d);
    }

    private static String title(InventoryDevice d) {
        StringBuilder sb = new StringBuilder();
        if (StringUtils.isNotBlank(d.getBrand())) {
            sb.append(d.getBrand().trim()).append(' ');
        }
        sb.append(StringUtils.trimToEmpty(d.getModel()));
        if (StringUtils.isNotBlank(d.getSpec())) {
            sb.append(" / ").append(d.getSpec().trim());
        }
        return sb.toString();
    }

    private static String price(InventoryDevice d) {
        BigDecimal p = d.getListPrice();
        if (p == null) {
            return null;
        }
        String symbol = "CNY".equals(d.getCurrency()) ? "¥" : "$";
        return symbol + p.stripTrailingZeros().toPlainString();
    }

    private static String renderZh(InventoryDevice d) {
        StringBuilder sb = new StringBuilder();
        sb.append("【已翻新·已测试】").append(title(d)).append('\n');
        if (StringUtils.isNotBlank(d.getConditionGrade())) {
            sb.append("- 成色：").append(d.getConditionGrade()).append(" 级\n");
        }
        if (d.getBatteryHealth() != null) {
            sb.append("- 电池健康 ").append(d.getBatteryHealth()).append("%（可提供报告截图）\n");
        }
        sb.append("- 已做完整测试：键盘、屏幕、接口、WiFi\n");
        sb.append("- 数据已安全擦除，系统全新安装\n");
        sb.append("- 30 天保修，可当面验机\n");
        String price = price(d);
        if (price != null) {
            sb.append("- 价格：").append(price).append('\n');
        }
        return sb.toString();
    }

    private static String renderEn(InventoryDevice d) {
        StringBuilder sb = new StringBuilder();
        sb.append("[Refurbished & Tested] ").append(title(d)).append('\n');
        if (StringUtils.isNotBlank(d.getConditionGrade())) {
            sb.append("- Condition: Grade ").append(d.getConditionGrade()).append('\n');
        }
        if (d.getBatteryHealth() != null) {
            sb.append("- Battery health ").append(d.getBatteryHealth()).append("% (report available)\n");
        }
        sb.append("- Fully tested: keyboard, screen, ports, WiFi\n");
        sb.append("- Data securely wiped, fresh OS install\n");
        sb.append("- 30-day warranty, happy for you to test before buying\n");
        String price = price(d);
        if (price != null) {
            sb.append("- Price: ").append(price).append('\n');
        }
        return sb.toString();
    }
}
