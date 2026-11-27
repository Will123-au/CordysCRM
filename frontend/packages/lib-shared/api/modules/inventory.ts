import type { CordysAxios } from '@lib/shared/api/http/Axios';
import {
  AddInventoryDeviceUrl,
  BatchDeleteInventoryDeviceUrl,
  DeleteInventoryDeviceUrl,
  GetInventoryDeviceListUrl,
  GetInventoryDeviceUrl,
  GetInventoryListingUrl,
  GetInventoryStatisticsUrl,
  UpdateInventoryDeviceStatusUrl,
  UpdateInventoryDeviceUrl,
} from '@lib/shared/api/requrls/inventory';
import type { CommonList, TableQueryParams } from '@lib/shared/models/common';
import type {
  InventoryCurrency,
  InventoryDeviceItem,
  InventoryDeviceParams,
  InventoryStatistics,
  InventoryStatusParams,
} from '@lib/shared/models/inventory';

export default function useInventoryApi(CDR: CordysAxios) {
  // 设备列表
  function getInventoryDeviceList(data: TableQueryParams) {
    return CDR.post<CommonList<InventoryDeviceItem>>({ url: GetInventoryDeviceListUrl, data });
  }

  // 设备详情
  function getInventoryDevice(id: string) {
    return CDR.get<InventoryDeviceItem>({ url: `${GetInventoryDeviceUrl}/${id}` });
  }

  // 新增设备
  function addInventoryDevice(data: InventoryDeviceParams) {
    return CDR.post<InventoryDeviceItem>({ url: AddInventoryDeviceUrl, data });
  }

  // 编辑设备
  function updateInventoryDevice(data: InventoryDeviceParams) {
    return CDR.post<InventoryDeviceItem>({ url: UpdateInventoryDeviceUrl, data });
  }

  // 快速改状态
  function updateInventoryDeviceStatus(data: InventoryStatusParams) {
    return CDR.post<InventoryDeviceItem>({ url: UpdateInventoryDeviceStatusUrl, data });
  }

  // 删除设备
  function deleteInventoryDevice(id: string) {
    return CDR.get({ url: `${DeleteInventoryDeviceUrl}/${id}` });
  }

  // 批量删除
  function batchDeleteInventoryDevice(data: (string | number)[]) {
    return CDR.post({ url: BatchDeleteInventoryDeviceUrl, data });
  }

  // 库存看板
  function getInventoryStatistics(currency: InventoryCurrency, timeZone?: string) {
    return CDR.get<InventoryStatistics>({ url: GetInventoryStatisticsUrl, params: { currency, timeZone } });
  }

  // 生成发帖文字
  function getInventoryListing(id: string, lang: 'zh' | 'en') {
    return CDR.get<{ text: string }>({ url: `${GetInventoryListingUrl}/${id}`, params: { lang } });
  }

  return {
    getInventoryDeviceList,
    getInventoryDevice,
    addInventoryDevice,
    updateInventoryDevice,
    updateInventoryDeviceStatus,
    deleteInventoryDevice,
    batchDeleteInventoryDevice,
    getInventoryStatistics,
    getInventoryListing,
  };
}
