<template>
  <div class="flex h-full flex-col gap-[16px] overflow-auto">
    <!-- 看板 -->
    <n-grid :x-gap="16" :y-gap="16" responsive="screen" cols="1 s:2 l:4">
      <n-gi>
        <n-card size="small">
          <n-statistic :label="t('inventory.stat.inStock')" :value="stat?.inStockCount ?? 0" />
          <div class="stat-sub">
            {{ t('inventory.stat.inStockCost') }}：{{ formatMoney(stat?.inStockCost, currency) }}
          </div>
          <div v-if="stat?.agingCount" class="stat-sub text-[var(--warning-yellow)]">
            {{ t('inventory.stat.aging', { count: stat.agingCount }) }}
          </div>
        </n-card>
      </n-gi>
      <n-gi>
        <n-card size="small">
          <n-statistic :label="t('inventory.stat.monthProfit')">
            {{ formatMoney(stat?.monthProfit, currency) }}
          </n-statistic>
          <div class="stat-sub">{{ t('inventory.stat.monthSold', { count: stat?.monthSoldCount ?? 0 }) }}</div>
        </n-card>
      </n-gi>
      <n-gi>
        <n-card size="small">
          <n-statistic :label="t('inventory.stat.totalProfit')">
            {{ formatMoney(stat?.totalProfit, currency) }}
          </n-statistic>
          <div class="stat-sub">{{ t('inventory.stat.totalSold', { count: stat?.soldCount ?? 0 }) }}</div>
        </n-card>
      </n-gi>
      <n-gi>
        <n-card size="small">
          <n-statistic :label="t('inventory.stat.avgProfit')">
            {{ formatMoney(stat?.avgProfit, currency) }}
          </n-statistic>
          <div v-if="stat?.avgDaysToSell !== null && stat?.avgDaysToSell !== undefined" class="stat-sub">
            {{ t('inventory.stat.avgDays', { days: stat.avgDaysToSell }) }}
          </div>
          <div v-if="stat?.avgProfitPerHour !== null && stat?.avgProfitPerHour !== undefined" class="stat-sub">
            {{ t('inventory.stat.avgPerHour') }}：{{ formatMoney(stat.avgProfitPerHour, currency) }}
          </div>
        </n-card>
      </n-gi>
    </n-grid>

    <n-card v-if="stat && (stat.byChannel.length || stat.byCategory.length)" size="small">
      <div class="flex flex-wrap gap-x-[32px] gap-y-[8px] text-[13px]">
        <div v-if="stat.byChannel.length" class="flex flex-wrap items-center gap-[8px]">
          <span class="text-[var(--text-n4)]">{{ t('inventory.stat.byChannel') }}</span>
          <n-tag v-for="g in stat.byChannel" :key="g.key" size="small" :bordered="false">
            {{ g.key }} · {{ g.count }} · {{ formatMoney(g.profit, currency) }}
          </n-tag>
        </div>
        <div v-if="stat.byCategory.length" class="flex flex-wrap items-center gap-[8px]">
          <span class="text-[var(--text-n4)]">{{ t('inventory.stat.byCategory') }}</span>
          <n-tag v-for="g in stat.byCategory" :key="g.key" size="small" :bordered="false">
            {{ t(`inventory.category.${g.key}`) }} · {{ g.count }} · {{ formatMoney(g.profit, currency) }}
          </n-tag>
        </div>
      </div>
    </n-card>

    <!-- 列表 -->
    <n-card class="flex-1" content-class="flex flex-col gap-[12px]">
      <div class="flex flex-wrap items-center justify-between gap-[12px]">
        <div class="flex flex-wrap items-center gap-[12px]">
          <n-button v-if="hasAnyPermission(['INVENTORY:ADD'])" type="primary" @click="openDrawer()">
            {{ t('inventory.add') }}
          </n-button>
          <n-button v-if="hasAnyPermission(['INVENTORY:DELETE']) && checkedRowKeys.length" @click="handleBatchDelete">
            {{ t('common.batchDelete') }}
          </n-button>
        </div>
        <div class="flex flex-wrap items-center gap-[12px]">
          <n-radio-group v-model:value="currency" size="small" @update:value="refreshAll">
            <n-radio-button value="AUD">AUD</n-radio-button>
            <n-radio-button value="CNY">CNY</n-radio-button>
          </n-radio-group>
          <n-checkbox v-model:checked="inStockOnly" @update:checked="search">
            {{ t('inventory.inStockOnly') }}
          </n-checkbox>
          <n-select
            v-model:value="category"
            :options="categoryOptions"
            :placeholder="t('inventory.allCategory')"
            clearable
            class="!w-[140px]"
            @update:value="search"
          />
          <n-select
            v-model:value="statuses"
            :options="statusOptions"
            :placeholder="t('inventory.allStatus')"
            multiple
            clearable
            max-tag-count="responsive"
            class="!w-[200px]"
            @update:value="search"
          />
          <n-input
            v-model:value="keyword"
            :placeholder="t('inventory.searchPlaceholder')"
            clearable
            class="!w-[240px]"
            @keyup.enter="search"
            @clear="search"
          />
        </div>
      </div>
      <n-data-table
        v-model:checked-row-keys="checkedRowKeys"
        remote
        :loading="loading"
        :columns="columns"
        :data="list"
        :row-key="(row: InventoryDeviceItem) => row.id"
        :pagination="pagination"
        :scroll-x="1500"
        flex-height
        class="min-h-[400px] flex-1"
        @update:page="handlePageChange"
        @update:page-size="handlePageSizeChange"
        @update:sorter="handleSorterChange"
      />
    </n-card>

    <deviceDrawer
      v-model:visible="drawerVisible"
      :device-id="activeId"
      :default-currency="currency"
      @saved="refreshAll"
    />
    <sellModal v-model:visible="sellVisible" :device="activeDevice" @saved="refreshAll" />
    <listingModal v-model:visible="listingVisible" :device-id="activeId" />
  </div>
</template>

<script setup lang="ts">
  import {
    DataTableColumns,
    DataTableRowKey,
    DataTableSortState,
    NButton,
    NCard,
    NCheckbox,
    NDataTable,
    NDropdown,
    NGi,
    NGrid,
    NInput,
    NRadioButton,
    NRadioGroup,
    NSelect,
    NStatistic,
    NTag,
    useDialog,
    useMessage,
  } from 'naive-ui';
  import dayjs from 'dayjs';

  import { useI18n } from '@lib/shared/hooks/useI18n';
  import type {
    InventoryCurrency,
    InventoryDeviceCategory,
    InventoryDeviceItem,
    InventoryDeviceStatus,
    InventoryStatistics,
  } from '@lib/shared/models/inventory';

  import deviceDrawer from './components/deviceDrawer.vue';
  import listingModal from './components/listingModal.vue';
  import sellModal from './components/sellModal.vue';

  import {
    batchDeleteInventoryDevice,
    deleteInventoryDevice,
    getInventoryDeviceList,
    getInventoryStatistics,
    updateInventoryDeviceStatus,
  } from '@/api/modules';
  import { hasAnyPermission } from '@/utils/permission';

  import { CATEGORY_LIST, formatMoney, STATUS_LIST, STATUS_TAG_TYPE } from './options';

  const { t } = useI18n();
  const message = useMessage();
  const dialog = useDialog();

  const CURRENCY_KEY = 'inventory.currency';
  function readCurrency(): InventoryCurrency {
    try {
      const saved = localStorage.getItem(CURRENCY_KEY);
      return saved === 'CNY' ? 'CNY' : 'AUD';
    } catch {
      return 'AUD';
    }
  }

  const currency = ref<InventoryCurrency>(readCurrency());
  const keyword = ref('');
  const category = ref<InventoryDeviceCategory | null>(null);
  const statuses = ref<InventoryDeviceStatus[]>([]);
  const inStockOnly = ref(false);
  const sort = ref<{ name: string; type: string } | undefined>();

  const loading = ref(false);
  const list = ref<InventoryDeviceItem[]>([]);
  const checkedRowKeys = ref<DataTableRowKey[]>([]);
  const stat = ref<InventoryStatistics>();

  const pagination = reactive({
    page: 1,
    pageSize: 20,
    itemCount: 0,
    showSizePicker: true,
    pageSizes: [20, 50, 100],
  });

  const drawerVisible = ref(false);
  const sellVisible = ref(false);
  const listingVisible = ref(false);
  const activeId = ref<string>();
  const activeDevice = ref<InventoryDeviceItem>();

  const categoryOptions = computed(() =>
    CATEGORY_LIST.map((value) => ({ label: t(`inventory.category.${value}`), value }))
  );
  const statusOptions = computed(() => STATUS_LIST.map((value) => ({ label: t(`inventory.status.${value}`), value })));

  async function loadList() {
    loading.value = true;
    try {
      const res = await getInventoryDeviceList({
        current: pagination.page,
        pageSize: pagination.pageSize,
        keyword: keyword.value?.trim() || undefined,
        category: category.value || undefined,
        statuses: statuses.value.length ? statuses.value : undefined,
        inStockOnly: inStockOnly.value || undefined,
        sort: sort.value,
        currency: currency.value,
      });
      // 列表和看板都按当前币种显示
      list.value = res.list;
      pagination.itemCount = res.total;
    } catch (error) {
      // eslint-disable-next-line no-console
      console.log(error);
    } finally {
      loading.value = false;
    }
  }

  async function loadStatistics() {
    try {
      let timeZone: string | undefined;
      try {
        timeZone = Intl.DateTimeFormat().resolvedOptions().timeZone;
      } catch {
        timeZone = undefined;
      }
      stat.value = await getInventoryStatistics(currency.value, timeZone);
    } catch (error) {
      // eslint-disable-next-line no-console
      console.log(error);
    }
  }

  function search() {
    pagination.page = 1;
    loadList();
  }

  function refreshAll() {
    try {
      localStorage.setItem(CURRENCY_KEY, currency.value);
    } catch {
      // 浏览器不允许存储时忽略
    }
    checkedRowKeys.value = [];
    loadList();
    loadStatistics();
  }

  function handlePageChange(page: number) {
    pagination.page = page;
    loadList();
  }

  function handlePageSizeChange(pageSize: number) {
    pagination.pageSize = pageSize;
    pagination.page = 1;
    loadList();
  }

  function handleSorterChange(sorter: DataTableSortState | DataTableSortState[] | null) {
    const s = Array.isArray(sorter) ? sorter[0] : sorter;
    sort.value = s && s.order ? { name: String(s.columnKey), type: s.order === 'ascend' ? 'asc' : 'desc' } : undefined;
    search();
  }

  function openDrawer(row?: InventoryDeviceItem) {
    activeId.value = row?.id;
    drawerVisible.value = true;
  }

  function openSell(row: InventoryDeviceItem) {
    activeDevice.value = row;
    sellVisible.value = true;
  }

  function openListing(row: InventoryDeviceItem) {
    activeId.value = row.id;
    listingVisible.value = true;
  }

  function handleDelete(row: InventoryDeviceItem) {
    dialog.warning({
      title: t('inventory.deleteTitle'),
      content: t('inventory.deleteContent'),
      positiveText: t('common.delete'),
      negativeText: t('common.cancel'),
      onPositiveClick: async () => {
        await deleteInventoryDevice(row.id);
        message.success(t('common.deleteSuccess'));
        refreshAll();
      },
    });
  }

  function handleBatchDelete() {
    dialog.warning({
      title: t('inventory.batchDeleteTitle', { count: checkedRowKeys.value.length }),
      content: t('inventory.deleteContent'),
      positiveText: t('common.delete'),
      negativeText: t('common.cancel'),
      onPositiveClick: async () => {
        await batchDeleteInventoryDevice(checkedRowKeys.value);
        message.success(t('common.deleteSuccess'));
        refreshAll();
      },
    });
  }

  async function changeStatus(row: InventoryDeviceItem, status: InventoryDeviceStatus) {
    if (status === 'SOLD') {
      openSell(row);
      return;
    }
    try {
      await updateInventoryDeviceStatus({ id: row.id, status });
      message.success(t('common.updateSuccess'));
      refreshAll();
    } catch (error) {
      // eslint-disable-next-line no-console
      console.log(error);
    }
  }

  function formatDate(value?: number | null) {
    return value ? dayjs(value).format('YYYY-MM-DD') : '-';
  }

  function moneyCell(value: number | null | undefined, row: InventoryDeviceItem) {
    return formatMoney(value, row.currency);
  }

  function profitCell(row: InventoryDeviceItem) {
    const sold = row.status === 'SOLD';
    const value = sold ? row.profit : row.expectedProfit;
    if (value === null || value === undefined) return '-';
    let color = '';
    if (value < 0) color = 'var(--error-red)';
    else if (sold) color = 'var(--success-green)';
    return h(
      'span',
      { style: { color, opacity: sold ? 1 : 0.6 }, title: sold ? '' : t('inventory.field.expectedProfit') },
      formatMoney(value, row.currency)
    );
  }

  const columns = computed<DataTableColumns<InventoryDeviceItem>>(() => {
    const canUpdate = hasAnyPermission(['INVENTORY:UPDATE']);
    const canDelete = hasAnyPermission(['INVENTORY:DELETE']);
    return [
      { type: 'selection', fixed: 'left', disabled: () => !canDelete },
      { title: t('inventory.field.deviceNo'), key: 'deviceNo', width: 100, fixed: 'left', sorter: true },
      {
        title: t('inventory.field.model'),
        key: 'model',
        width: 220,
        fixed: 'left',
        ellipsis: { tooltip: true },
        render: (row) =>
          h('a', { class: 'cursor-pointer text-[var(--primary-8)]', onClick: () => openDrawer(row) }, [
            [row.brand, row.model].filter(Boolean).join(' '),
          ]),
      },
      { title: t('inventory.field.spec'), key: 'spec', width: 200, ellipsis: { tooltip: true } },
      {
        title: t('inventory.field.category'),
        key: 'category',
        width: 100,
        render: (row) => t(`inventory.category.${row.category}`),
      },
      {
        title: t('inventory.field.status'),
        key: 'status',
        width: 110,
        sorter: true,
        render: (row) =>
          h(
            NTag,
            { type: STATUS_TAG_TYPE[row.status], size: 'small', bordered: false },
            { default: () => t(`inventory.status.${row.status}`) }
          ),
      },
      {
        title: t('inventory.field.batteryHealth'),
        key: 'batteryHealth',
        width: 110,
        render: (row) =>
          row.batteryHealth === null || row.batteryHealth === undefined ? '-' : `${row.batteryHealth}%`,
      },
      {
        title: t('inventory.field.purchaseDate'),
        key: 'purchaseDate',
        width: 120,
        sorter: true,
        render: (row) => formatDate(row.purchaseDate),
      },
      {
        title: t('inventory.field.totalCost'),
        key: 'totalCost',
        width: 110,
        render: (row) => moneyCell(row.totalCost, row),
      },
      {
        title: t('inventory.field.listPrice'),
        key: 'listPrice',
        width: 110,
        sorter: true,
        render: (row) => moneyCell(row.listPrice, row),
      },
      {
        title: t('inventory.field.salePrice'),
        key: 'salePrice',
        width: 110,
        sorter: true,
        render: (row) => moneyCell(row.salePrice, row),
      },
      { title: t('inventory.field.profit'), key: 'profit', width: 110, render: profitCell },
      {
        title: t('inventory.field.daysInStock'),
        key: 'daysInStock',
        width: 100,
        render: (row) => row.daysInStock ?? '-',
      },
      {
        title: t('inventory.field.saleChannel'),
        key: 'saleChannel',
        width: 130,
        ellipsis: { tooltip: true },
        render: (row) => row.saleChannel || '-',
      },
      {
        title: t('inventory.field.buyerName'),
        key: 'buyerName',
        width: 120,
        ellipsis: { tooltip: true },
        render: (row) => row.customerName || row.buyerName || '-',
      },
      {
        title: t('common.operation'),
        key: 'operation',
        width: 230,
        fixed: 'right',
        render: (row) => {
          const buttons = [];
          if (canUpdate) {
            buttons.push(
              h(NButton, { size: 'small', text: true, type: 'primary', onClick: () => openDrawer(row) }, () =>
                t('common.edit')
              )
            );
            if (row.status !== 'SOLD') {
              buttons.push(
                h(NButton, { size: 'small', text: true, type: 'primary', onClick: () => openSell(row) }, () =>
                  t('inventory.action.sell')
                )
              );
            }
            buttons.push(
              h(
                NDropdown,
                {
                  trigger: 'click',
                  options: statusOptions.value.filter((o) => o.value !== row.status),
                  onSelect: (key: InventoryDeviceStatus) => changeStatus(row, key),
                },
                () =>
                  h(NButton, { size: 'small', text: true, type: 'primary' }, () => t('inventory.action.changeStatus'))
              )
            );
          }
          buttons.push(
            h(NButton, { size: 'small', text: true, type: 'primary', onClick: () => openListing(row) }, () =>
              t('inventory.action.listing')
            )
          );
          if (canDelete) {
            buttons.push(
              h(NButton, { size: 'small', text: true, type: 'error', onClick: () => handleDelete(row) }, () =>
                t('common.delete')
              )
            );
          }
          return h('div', { class: 'flex items-center gap-[12px]' }, buttons);
        },
      },
    ];
  });

  onMounted(() => {
    refreshAll();
  });
</script>

<style lang="less" scoped>
  .stat-sub {
    margin-top: 4px;
    font-size: 12px;
    color: var(--text-n4);
  }
</style>
