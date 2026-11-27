package cn.cordys.crm.inventory.service;

import cn.cordys.common.dto.condition.BaseCondition;
import cn.cordys.common.exception.GenericException;
import cn.cordys.common.pager.PageUtils;
import cn.cordys.common.pager.Pager;
import cn.cordys.common.service.BaseService;
import cn.cordys.common.uid.IDGenerator;
import cn.cordys.common.util.BeanUtils;
import cn.cordys.common.util.Translator;
import cn.cordys.crm.customer.domain.Customer;
import cn.cordys.crm.inventory.constants.InventoryDeviceCategory;
import cn.cordys.crm.inventory.constants.InventoryDeviceStatus;
import cn.cordys.crm.inventory.domain.InventoryDevice;
import cn.cordys.crm.inventory.dto.request.InventoryDeviceEditRequest;
import cn.cordys.crm.inventory.dto.request.InventoryDevicePageRequest;
import cn.cordys.crm.inventory.dto.request.InventoryDeviceStatusRequest;
import cn.cordys.crm.inventory.dto.response.InventoryDeviceResponse;
import cn.cordys.crm.inventory.dto.response.InventoryListingResponse;
import cn.cordys.crm.inventory.dto.response.InventoryStatisticsResponse;
import cn.cordys.crm.inventory.mapper.ExtInventoryDeviceMapper;
import cn.cordys.mybatis.BaseMapper;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import jakarta.annotation.Resource;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
@Transactional(rollbackFor = Exception.class)
public class InventoryDeviceService {

    public static final String DEFAULT_CURRENCY = "AUD";
    private static final Set<String> CURRENCIES = Set.of("AUD", "CNY");
    private static final int AGING_DAYS = 30;

    /**
     * 允许排序的字段：前端字段名 -> 数据库列
     */
    private static final Map<String, String> SORT_COLUMNS = Map.ofEntries(
            Map.entry("deviceNo", "d.device_no"),
            Map.entry("model", "d.model"),
            Map.entry("status", "d.status"),
            Map.entry("purchaseDate", "d.purchase_date"),
            Map.entry("purchasePrice", "d.purchase_price"),
            Map.entry("listPrice", "d.list_price"),
            Map.entry("saleDate", "d.sale_date"),
            Map.entry("salePrice", "d.sale_price"),
            Map.entry("createTime", "d.create_time"),
            Map.entry("updateTime", "d.update_time")
    );

    @Resource
    private BaseMapper<InventoryDevice> inventoryDeviceMapper;
    @Resource
    private ExtInventoryDeviceMapper extInventoryDeviceMapper;
    @Resource
    private BaseMapper<Customer> customerMapper;
    @Resource
    private BaseService baseService;

    public Pager<List<InventoryDeviceResponse>> list(InventoryDevicePageRequest request, String orgId) {
        if (StringUtils.isNotBlank(request.getKeyword())) {
            request.setKeyword(BaseCondition.transferKeyword(request.getKeyword().trim()));
        }
        String sortSql = buildSortSql(request);
        Page<Object> page = PageHelper.startPage(request.getCurrent(), request.getPageSize());
        List<InventoryDeviceResponse> list = extInventoryDeviceMapper.list(request, orgId, sortSql);
        long now = System.currentTimeMillis();
        list.forEach(item -> InventoryDeviceCalculator.fill(item, now));
        baseService.setCreateAndUpdateUserName(list);
        return PageUtils.setPageInfo(page, list);
    }

    private String buildSortSql(InventoryDevicePageRequest request) {
        if (request.getSort() == null || StringUtils.isBlank(request.getSort().getName())) {
            return null;
        }
        String column = SORT_COLUMNS.get(request.getSort().getName());
        if (column == null) {
            return null;
        }
        String type = request.getSort().getType();
        boolean asc = Strings.CI.equalsAny(type, "asc", "ascend");
        return column + (asc ? " asc" : " desc");
    }

    public InventoryDeviceResponse get(String id, String orgId) {
        InventoryDeviceResponse device = extInventoryDeviceMapper.getById(id, orgId);
        if (device == null) {
            throw new GenericException(Translator.get("inventory.device.not_exist"));
        }
        InventoryDeviceCalculator.fill(device, System.currentTimeMillis());
        return baseService.setCreateAndUpdateUserName(device);
    }

    public InventoryDeviceResponse add(InventoryDeviceEditRequest request, String userId, String orgId) {
        InventoryDevice device = BeanUtils.copyBean(new InventoryDevice(), request);
        normalizeAndValidate(device, orgId);
        long now = System.currentTimeMillis();
        device.setId(IDGenerator.nextStr());
        device.setOrganizationId(orgId);
        device.setCreateUser(userId);
        device.setUpdateUser(userId);
        device.setCreateTime(now);
        device.setUpdateTime(now);
        inventoryDeviceMapper.insert(device);
        return get(device.getId(), orgId);
    }

    public InventoryDeviceResponse update(InventoryDeviceEditRequest request, String userId, String orgId) {
        if (StringUtils.isBlank(request.getId())) {
            throw new GenericException(Translator.get("inventory.device.id_required"));
        }
        InventoryDevice original = checkExist(request.getId(), orgId);
        InventoryDevice device = BeanUtils.copyBean(new InventoryDevice(), request);
        normalizeAndValidate(device, orgId);
        device.setOrganizationId(orgId);
        device.setCreateUser(original.getCreateUser());
        device.setCreateTime(original.getCreateTime());
        device.setUpdateUser(userId);
        device.setUpdateTime(System.currentTimeMillis());
        extInventoryDeviceMapper.updateFull(device);
        return get(device.getId(), orgId);
    }

    public InventoryDeviceResponse updateStatus(InventoryDeviceStatusRequest request, String userId, String orgId) {
        InventoryDevice device = checkExist(request.getId(), orgId);
        device.setStatus(request.getStatus());
        if (InventoryDeviceStatus.SOLD.name().equals(request.getStatus())) {
            if (request.getSalePrice() != null) {
                device.setSalePrice(request.getSalePrice());
            }
            if (request.getSaleDate() != null) {
                device.setSaleDate(request.getSaleDate());
            }
            if (StringUtils.isNotBlank(request.getSaleChannel())) {
                device.setSaleChannel(request.getSaleChannel());
            }
            if (StringUtils.isNotBlank(request.getCustomerId())) {
                device.setCustomerId(request.getCustomerId());
            }
            if (StringUtils.isNotBlank(request.getBuyerName())) {
                device.setBuyerName(request.getBuyerName());
            }
        }
        normalizeAndValidate(device, orgId);
        device.setUpdateUser(userId);
        device.setUpdateTime(System.currentTimeMillis());
        extInventoryDeviceMapper.updateFull(device);
        return get(device.getId(), orgId);
    }

    public void delete(String id, String orgId) {
        checkExist(id, orgId);
        inventoryDeviceMapper.deleteByPrimaryKey(id);
    }

    public void batchDelete(List<String> ids, String orgId) {
        if (CollectionUtils.isEmpty(ids)) {
            return;
        }
        List<InventoryDevice> devices = inventoryDeviceMapper.selectByIds(ids);
        List<String> ownIds = devices.stream()
                .filter(d -> Objects.equals(d.getOrganizationId(), orgId))
                .map(InventoryDevice::getId)
                .toList();
        if (!ownIds.isEmpty()) {
            inventoryDeviceMapper.deleteByIds(ownIds);
        }
    }

    private InventoryDevice checkExist(String id, String orgId) {
        InventoryDevice device = inventoryDeviceMapper.selectByPrimaryKey(id);
        if (device == null || !Objects.equals(device.getOrganizationId(), orgId)) {
            throw new GenericException(Translator.get("inventory.device.not_exist"));
        }
        return device;
    }

    /**
     * 统一的数据整理和校验（新增、编辑、改状态都会走这里）
     */
    void normalizeAndValidate(InventoryDevice device, String orgId) {
        if (!InventoryDeviceCategory.isValid(device.getCategory())) {
            throw new GenericException(Translator.get("inventory.device.category_invalid"));
        }
        if (!InventoryDeviceStatus.isValid(device.getStatus())) {
            throw new GenericException(Translator.get("inventory.device.status_invalid"));
        }
        if (StringUtils.isBlank(device.getCurrency())) {
            device.setCurrency(DEFAULT_CURRENCY);
        }
        device.setCurrency(device.getCurrency().toUpperCase(Locale.ROOT));
        if (!CURRENCIES.contains(device.getCurrency())) {
            throw new GenericException(Translator.get("inventory.device.currency_invalid"));
        }
        if (device.getPurchasePrice() == null) {
            device.setPurchasePrice(BigDecimal.ZERO);
        }
        if (device.getPartsCost() == null) {
            device.setPartsCost(BigDecimal.ZERO);
        }
        if (device.getOtherCost() == null) {
            device.setOtherCost(BigDecimal.ZERO);
        }
        if (InventoryDeviceStatus.SOLD.name().equals(device.getStatus())) {
            if (device.getSalePrice() == null) {
                throw new GenericException(Translator.get("inventory.device.sale_price_required"));
            }
            if (device.getSaleDate() == null) {
                device.setSaleDate(System.currentTimeMillis());
            }
        }
        if (StringUtils.isNotBlank(device.getCustomerId())) {
            Customer customer = customerMapper.selectByPrimaryKey(device.getCustomerId());
            if (customer == null || !Objects.equals(customer.getOrganizationId(), orgId)) {
                throw new GenericException(Translator.get("inventory.device.customer_not_exist"));
            }
        } else {
            device.setCustomerId(null);
        }
    }

    /**
     * 库存看板
     *
     * @param currency 统计的币种，默认 AUD
     * @param timeZone 用来判断"本月"的时区，例如 Australia/Brisbane；为空用服务器时区
     */
    public InventoryStatisticsResponse statistics(String orgId, String currency, String timeZone) {
        String cur = StringUtils.isBlank(currency) ? DEFAULT_CURRENCY : currency.toUpperCase(Locale.ROOT);
        if (!CURRENCIES.contains(cur)) {
            throw new GenericException(Translator.get("inventory.device.currency_invalid"));
        }
        ZoneId zone = parseZone(timeZone);
        List<InventoryDevice> devices = extInventoryDeviceMapper.listByCurrency(orgId, cur);
        return buildStatistics(devices, cur, zone, System.currentTimeMillis());
    }

    private ZoneId parseZone(String timeZone) {
        if (StringUtils.isBlank(timeZone)) {
            return ZoneId.systemDefault();
        }
        try {
            return ZoneId.of(timeZone);
        } catch (DateTimeException e) {
            return ZoneId.systemDefault();
        }
    }

    static InventoryStatisticsResponse buildStatistics(List<InventoryDevice> devices, String currency, ZoneId zone, long now) {
        InventoryStatisticsResponse stat = new InventoryStatisticsResponse();
        stat.setCurrency(currency);
        for (InventoryDeviceStatus s : InventoryDeviceStatus.values()) {
            stat.getStatusCount().put(s.name(), 0L);
        }

        LocalDate today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate();
        long monthStart = today.withDayOfMonth(1).atStartOfDay(zone).toInstant().toEpochMilli();

        BigDecimal daysSum = BigDecimal.ZERO;
        long daysCount = 0;
        BigDecimal hourProfitSum = BigDecimal.ZERO;
        BigDecimal hoursSum = BigDecimal.ZERO;
        Map<String, InventoryStatisticsResponse.GroupStat> byCategory = new TreeMap<>();
        Map<String, InventoryStatisticsResponse.GroupStat> byChannel = new TreeMap<>();

        for (InventoryDevice d : devices) {
            stat.getStatusCount().merge(d.getStatus(), 1L, Long::sum);

            if (InventoryDeviceStatus.isInStock(d.getStatus())) {
                stat.setInStockCount(stat.getInStockCount() + 1);
                stat.setInStockCost(stat.getInStockCost().add(InventoryDeviceCalculator.totalCost(d)));
                Long days = InventoryDeviceCalculator.daysInStock(d, now);
                if (days != null && days > AGING_DAYS) {
                    stat.setAgingCount(stat.getAgingCount() + 1);
                }
                continue;
            }

            BigDecimal profit = InventoryDeviceCalculator.profit(d);
            if (profit == null) {
                continue;
            }
            stat.setSoldCount(stat.getSoldCount() + 1);
            stat.setTotalRevenue(stat.getTotalRevenue().add(d.getSalePrice()));
            stat.setTotalProfit(stat.getTotalProfit().add(profit));

            if (d.getSaleDate() != null && d.getSaleDate() >= monthStart) {
                stat.setMonthSoldCount(stat.getMonthSoldCount() + 1);
                stat.setMonthProfit(stat.getMonthProfit().add(profit));
            }

            Long days = InventoryDeviceCalculator.daysInStock(d, now);
            if (days != null) {
                daysSum = daysSum.add(BigDecimal.valueOf(days));
                daysCount++;
            }
            if (d.getHoursSpent() != null && d.getHoursSpent().signum() > 0) {
                hourProfitSum = hourProfitSum.add(profit);
                hoursSum = hoursSum.add(d.getHoursSpent());
            }

            addGroup(byCategory, d.getCategory(), profit);
            addGroup(byChannel, StringUtils.defaultIfBlank(d.getSaleChannel(), "OTHER"), profit);
        }

        if (stat.getSoldCount() > 0) {
            stat.setAvgProfit(stat.getTotalProfit().divide(BigDecimal.valueOf(stat.getSoldCount()), 2, RoundingMode.HALF_UP));
        }
        if (daysCount > 0) {
            stat.setAvgDaysToSell(daysSum.divide(BigDecimal.valueOf(daysCount), 1, RoundingMode.HALF_UP));
        }
        if (hoursSum.signum() > 0) {
            stat.setAvgProfitPerHour(hourProfitSum.divide(hoursSum, 2, RoundingMode.HALF_UP));
        }
        stat.setByCategory(sortByProfit(byCategory));
        stat.setByChannel(sortByProfit(byChannel));
        return stat;
    }

    private static void addGroup(Map<String, InventoryStatisticsResponse.GroupStat> map, String key, BigDecimal profit) {
        InventoryStatisticsResponse.GroupStat g = map.computeIfAbsent(key, k -> {
            InventoryStatisticsResponse.GroupStat ng = new InventoryStatisticsResponse.GroupStat();
            ng.setKey(k);
            return ng;
        });
        g.setCount(g.getCount() + 1);
        g.setProfit(g.getProfit().add(profit));
    }

    private static List<InventoryStatisticsResponse.GroupStat> sortByProfit(Map<String, InventoryStatisticsResponse.GroupStat> map) {
        return map.values().stream()
                .sorted(Comparator.comparing(InventoryStatisticsResponse.GroupStat::getProfit).reversed())
                .collect(Collectors.toList());
    }

    /**
     * 根据设备信息生成发帖文字（Marketplace 用英文，小红书用中文）
     */
    public InventoryListingResponse listingText(String id, String lang, String orgId) {
        InventoryDevice d = checkExist(id, orgId);
        InventoryListingResponse response = new InventoryListingResponse();
        response.setText(InventoryListingTemplate.render(d, lang));
        return response;
    }
}
