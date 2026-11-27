import { InventoryRouteEnum } from '@/enums/routeEnum';

import { DEFAULT_LAYOUT } from '../base';
import type { AppRouteRecordRaw } from '../types';

const inventory: AppRouteRecordRaw = {
  path: '/inventory',
  name: InventoryRouteEnum.INVENTORY,
  redirect: '/inventory/device',
  component: DEFAULT_LAYOUT,
  meta: {
    hideChildrenInMenu: true,
    locale: 'menu.inventory',
    permissions: ['INVENTORY:READ'],
    icon: 'iconicon_laptop',
    collapsedLocale: 'menu.inventory',
  },
  children: [
    {
      path: 'device',
      name: InventoryRouteEnum.INVENTORY_DEVICE,
      component: () => import('@/views/inventory/index.vue'),
      meta: {
        locale: 'menu.inventory',
        permissions: ['INVENTORY:READ'],
      },
    },
  ],
};

export default inventory;
