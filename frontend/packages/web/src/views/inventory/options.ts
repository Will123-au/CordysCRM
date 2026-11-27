import type { InventoryDeviceCategory, InventoryDeviceStatus } from '@lib/shared/models/inventory';

export const STATUS_LIST: InventoryDeviceStatus[] = [
  'IN_TRANSIT',
  'REFURBISHING',
  'LISTED',
  'RESERVED',
  'SOLD',
  'WRITTEN_OFF',
];

export const CATEGORY_LIST: InventoryDeviceCategory[] = ['LAPTOP', 'DESKTOP', 'NETWORK', 'NAS', 'ACCESSORY', 'OTHER'];

export const CONDITION_GRADES = ['A', 'B', 'C'];

// 常用渠道，下拉里可以直接输入别的
export const CHANNEL_SUGGESTIONS = ['FB Marketplace', 'Gumtree', '小红书', '微信群', '朋友介绍', '老客户', 'eBay'];

export const SOURCE_SUGGESTIONS = ['Grays', 'Lloyds', '公司清仓', 'FB Marketplace', 'Gumtree', 'eBay', '个人'];

export const STATUS_TAG_TYPE: Record<InventoryDeviceStatus, 'default' | 'info' | 'warning' | 'success' | 'error'> = {
  IN_TRANSIT: 'default',
  REFURBISHING: 'warning',
  LISTED: 'info',
  RESERVED: 'warning',
  SOLD: 'success',
  WRITTEN_OFF: 'error',
};

export function formatMoney(value?: number | null, currency = 'AUD') {
  if (value === null || value === undefined) return '-';
  const symbol = currency === 'CNY' ? '¥' : '$';
  const sign = value < 0 ? '-' : '';
  return `${sign}${symbol}${Math.abs(Number(value)).toLocaleString(undefined, { maximumFractionDigits: 2 })}`;
}
