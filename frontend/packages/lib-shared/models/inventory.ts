export type InventoryDeviceStatus = 'IN_TRANSIT' | 'REFURBISHING' | 'LISTED' | 'RESERVED' | 'SOLD' | 'WRITTEN_OFF';

export type InventoryDeviceCategory = 'LAPTOP' | 'DESKTOP' | 'NETWORK' | 'NAS' | 'ACCESSORY' | 'OTHER';

export type InventoryCurrency = 'AUD' | 'CNY';

export interface InventoryDeviceParams {
  id?: string;
  deviceNo?: string;
  category: InventoryDeviceCategory;
  brand?: string;
  model: string;
  serialNumber?: string;
  spec?: string;
  conditionGrade?: string;
  batteryHealth?: number | null;
  testNotes?: string;
  status: InventoryDeviceStatus;
  currency?: InventoryCurrency;
  purchaseSource?: string;
  purchaseDate?: number | null;
  purchasePrice: number;
  partsCost?: number | null;
  otherCost?: number | null;
  listPrice?: number | null;
  listingUrl?: string;
  saleDate?: number | null;
  salePrice?: number | null;
  saleChannel?: string;
  customerId?: string;
  buyerName?: string;
  hoursSpent?: number | null;
  remark?: string;
}

export interface InventoryDeviceItem extends InventoryDeviceParams {
  id: string;
  organizationId: string;
  totalCost?: number;
  profit?: number | null;
  profitMargin?: number | null;
  profitPerHour?: number | null;
  expectedProfit?: number | null;
  daysInStock?: number | null;
  customerName?: string;
  createUser: string;
  createUserName?: string;
  createTime: number;
  updateUser: string;
  updateUserName?: string;
  updateTime: number;
}

export interface InventoryStatusParams {
  id: string;
  status: InventoryDeviceStatus;
  salePrice?: number | null;
  saleDate?: number | null;
  saleChannel?: string;
  customerId?: string;
  buyerName?: string;
}

export interface InventoryGroupStat {
  key: string;
  count: number;
  profit: number;
}

export interface InventoryStatistics {
  currency: InventoryCurrency;
  statusCount: Record<InventoryDeviceStatus, number>;
  inStockCount: number;
  inStockCost: number;
  soldCount: number;
  totalRevenue: number;
  totalProfit: number;
  monthSoldCount: number;
  monthProfit: number;
  avgProfit?: number | null;
  avgDaysToSell?: number | null;
  avgProfitPerHour?: number | null;
  agingCount: number;
  byCategory: InventoryGroupStat[];
  byChannel: InventoryGroupStat[];
}
