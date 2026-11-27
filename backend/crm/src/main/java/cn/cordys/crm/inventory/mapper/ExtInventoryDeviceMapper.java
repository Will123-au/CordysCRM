package cn.cordys.crm.inventory.mapper;

import cn.cordys.crm.inventory.domain.InventoryDevice;
import cn.cordys.crm.inventory.dto.request.InventoryDevicePageRequest;
import cn.cordys.crm.inventory.dto.response.InventoryDeviceResponse;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ExtInventoryDeviceMapper {

    /**
     * 分页列表（带客户名称）
     *
     * @param request  查询条件（keyword 需已转义）
     * @param orgId    组织 id
     * @param sortSql  已经过白名单校验的排序语句，可为空
     */
    List<InventoryDeviceResponse> list(@Param("request") InventoryDevicePageRequest request,
                                       @Param("orgId") String orgId,
                                       @Param("sortSql") String sortSql);

    InventoryDeviceResponse getById(@Param("id") String id, @Param("orgId") String orgId);

    /**
     * 统计用：某个币种的全部设备
     */
    List<InventoryDevice> listByCurrency(@Param("orgId") String orgId, @Param("currency") String currency);

    /**
     * 整行更新（允许把字段清空，BaseMapper.updateById 会跳过 null）
     */
    int updateFull(@Param("device") InventoryDevice device);
}
