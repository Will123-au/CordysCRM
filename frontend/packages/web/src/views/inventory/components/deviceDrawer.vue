<template>
  <n-drawer v-model:show="visible" :width="560" placement="right">
    <n-drawer-content :title="form.id ? t('inventory.edit') : t('inventory.add')" closable>
      <n-form ref="formRef" :model="form" :rules="rules" label-placement="top" require-mark-placement="left">
        <n-divider title-placement="left">{{ t('inventory.section.device') }}</n-divider>
        <n-grid :cols="2" :x-gap="12">
          <n-form-item-gi :label="t('inventory.field.category')" path="category">
            <n-select v-model:value="form.category" :options="categoryOptions" />
          </n-form-item-gi>
          <n-form-item-gi :label="t('inventory.field.status')" path="status">
            <n-select v-model:value="form.status" :options="statusOptions" />
          </n-form-item-gi>
          <n-form-item-gi :label="t('inventory.field.brand')" path="brand">
            <n-input v-model:value="form.brand" :maxlength="64" placeholder="Lenovo" />
          </n-form-item-gi>
          <n-form-item-gi :label="t('inventory.field.model')" path="model">
            <n-input v-model:value="form.model" :maxlength="128" placeholder="ThinkPad T14 Gen 2" />
          </n-form-item-gi>
          <n-form-item-gi :span="2" :label="t('inventory.field.spec')" path="spec">
            <n-input v-model:value="form.spec" :maxlength="500" placeholder="i5-1135G7 / 16GB / 512GB SSD" />
          </n-form-item-gi>
          <n-form-item-gi :label="t('inventory.field.deviceNo')" path="deviceNo">
            <n-input v-model:value="form.deviceNo" :maxlength="64" placeholder="T14-003" />
          </n-form-item-gi>
          <n-form-item-gi :label="t('inventory.field.serialNumber')" path="serialNumber">
            <n-input v-model:value="form.serialNumber" :maxlength="128" />
          </n-form-item-gi>
          <n-form-item-gi :label="t('inventory.field.conditionGrade')" path="conditionGrade">
            <n-select v-model:value="form.conditionGrade" :options="gradeOptions" clearable />
          </n-form-item-gi>
          <n-form-item-gi :label="t('inventory.field.batteryHealth')" path="batteryHealth">
            <n-input-number v-model:value="form.batteryHealth" :min="0" :max="100" clearable class="w-full" />
          </n-form-item-gi>
          <n-form-item-gi :span="2" :label="t('inventory.field.testNotes')" path="testNotes">
            <n-input v-model:value="form.testNotes" type="textarea" :autosize="{ minRows: 2, maxRows: 6 }" />
          </n-form-item-gi>
        </n-grid>

        <n-divider title-placement="left">{{ t('inventory.section.purchase') }}</n-divider>
        <n-grid :cols="2" :x-gap="12">
          <n-form-item-gi :label="t('inventory.currency')" path="currency">
            <n-select v-model:value="form.currency" :options="currencyOptions" />
          </n-form-item-gi>
          <n-form-item-gi :label="t('inventory.field.purchaseSource')" path="purchaseSource">
            <n-auto-complete v-model:value="form.purchaseSource" :options="sourceOptions" :maxlength="64" />
          </n-form-item-gi>
          <n-form-item-gi :label="t('inventory.field.purchaseDate')" path="purchaseDate">
            <n-date-picker v-model:value="form.purchaseDate" type="date" clearable class="w-full" />
          </n-form-item-gi>
          <n-form-item-gi :label="t('inventory.field.purchasePrice')" path="purchasePrice">
            <n-input-number v-model:value="form.purchasePrice" :min="0" :precision="2" class="w-full" />
          </n-form-item-gi>
          <n-form-item-gi :label="t('inventory.field.partsCost')" path="partsCost">
            <n-input-number v-model:value="form.partsCost" :min="0" :precision="2" clearable class="w-full" />
          </n-form-item-gi>
          <n-form-item-gi :label="t('inventory.field.otherCost')" path="otherCost">
            <n-input-number v-model:value="form.otherCost" :min="0" :precision="2" clearable class="w-full" />
          </n-form-item-gi>
          <n-form-item-gi :span="2" :label="t('inventory.field.totalCost')">
            <span class="font-medium">{{ formatMoney(totalCost, form.currency) }}</span>
          </n-form-item-gi>
        </n-grid>

        <n-divider title-placement="left">{{ t('inventory.section.sale') }}</n-divider>
        <n-grid :cols="2" :x-gap="12">
          <n-form-item-gi :label="t('inventory.field.listPrice')" path="listPrice">
            <n-input-number v-model:value="form.listPrice" :min="0" :precision="2" clearable class="w-full" />
          </n-form-item-gi>
          <n-form-item-gi :label="t('inventory.field.listingUrl')" path="listingUrl">
            <n-input v-model:value="form.listingUrl" :maxlength="500" />
          </n-form-item-gi>
          <n-form-item-gi :label="t('inventory.field.salePrice')" path="salePrice">
            <n-input-number v-model:value="form.salePrice" :min="0" :precision="2" clearable class="w-full" />
          </n-form-item-gi>
          <n-form-item-gi :label="t('inventory.field.saleDate')" path="saleDate">
            <n-date-picker v-model:value="form.saleDate" type="date" clearable class="w-full" />
          </n-form-item-gi>
          <n-form-item-gi :label="t('inventory.field.saleChannel')" path="saleChannel">
            <n-auto-complete v-model:value="form.saleChannel" :options="channelOptions" :maxlength="64" />
          </n-form-item-gi>
          <n-form-item-gi :label="t('inventory.field.buyerName')" path="buyerName">
            <n-input v-model:value="form.buyerName" :maxlength="128" />
          </n-form-item-gi>
          <n-form-item-gi :label="t('inventory.field.hoursSpent')" path="hoursSpent">
            <n-input-number
              v-model:value="form.hoursSpent"
              :min="0"
              :precision="1"
              :step="0.5"
              clearable
              class="w-full"
            />
          </n-form-item-gi>
          <n-form-item-gi :label="profitLabel">
            <span class="font-medium" :class="profitValue !== null && profitValue < 0 ? 'text-[var(--error-red)]' : ''">
              {{ formatMoney(profitValue, form.currency) }}
            </span>
          </n-form-item-gi>
          <n-form-item-gi :span="2" :label="t('inventory.field.remark')" path="remark">
            <n-input v-model:value="form.remark" type="textarea" :autosize="{ minRows: 2, maxRows: 6 }" />
          </n-form-item-gi>
        </n-grid>
      </n-form>
      <template #footer>
        <div class="flex gap-[12px]">
          <n-button @click="visible = false">{{ t('common.cancel') }}</n-button>
          <n-button type="primary" :loading="saving" @click="handleSave">{{ t('common.save') }}</n-button>
        </div>
      </template>
    </n-drawer-content>
  </n-drawer>
</template>

<script setup lang="ts">
  import {
    FormInst,
    FormRules,
    NAutoComplete,
    NButton,
    NDatePicker,
    NDivider,
    NDrawer,
    NDrawerContent,
    NForm,
    NFormItemGi,
    NGrid,
    NInput,
    NInputNumber,
    NSelect,
    useMessage,
  } from 'naive-ui';

  import { useI18n } from '@lib/shared/hooks/useI18n';
  import type { InventoryCurrency, InventoryDeviceItem, InventoryDeviceParams } from '@lib/shared/models/inventory';

  import { addInventoryDevice, getInventoryDevice, updateInventoryDevice } from '@/api/modules';

  import {
    CATEGORY_LIST,
    CHANNEL_SUGGESTIONS,
    CONDITION_GRADES,
    formatMoney,
    SOURCE_SUGGESTIONS,
    STATUS_LIST,
  } from '../options';

  const props = defineProps<{
    deviceId?: string;
    defaultCurrency: InventoryCurrency;
  }>();

  const emit = defineEmits<{
    (e: 'saved'): void;
  }>();

  const visible = defineModel<boolean>('visible', { required: true });

  const { t } = useI18n();
  const message = useMessage();

  const formRef = ref<FormInst | null>(null);
  const saving = ref(false);

  function emptyForm(): InventoryDeviceParams {
    return {
      category: 'LAPTOP',
      status: 'REFURBISHING',
      currency: props.defaultCurrency,
      model: '',
      purchasePrice: 0,
      purchaseDate: Date.now(),
    };
  }

  const form = ref<InventoryDeviceParams>(emptyForm());

  const categoryOptions = computed(() =>
    CATEGORY_LIST.map((value) => ({ label: t(`inventory.category.${value}`), value }))
  );
  const statusOptions = computed(() => STATUS_LIST.map((value) => ({ label: t(`inventory.status.${value}`), value })));
  const gradeOptions = CONDITION_GRADES.map((value) => ({ label: value, value }));
  const currencyOptions = [
    { label: 'AUD', value: 'AUD' },
    { label: 'CNY', value: 'CNY' },
  ];

  function filterSuggestions(list: string[], input?: string) {
    const keyword = (input || '').toLowerCase();
    return list.filter((item) => item.toLowerCase().includes(keyword));
  }
  const sourceOptions = computed(() => filterSuggestions(SOURCE_SUGGESTIONS, form.value.purchaseSource));
  const channelOptions = computed(() => filterSuggestions(CHANNEL_SUGGESTIONS, form.value.saleChannel));

  const totalCost = computed(
    () => Number(form.value.purchasePrice || 0) + Number(form.value.partsCost || 0) + Number(form.value.otherCost || 0)
  );

  const isSold = computed(() => form.value.status === 'SOLD');

  // 已卖出显示利润；没卖出按挂牌价显示预计利润
  const profitValue = computed<number | null>(() => {
    if (isSold.value) {
      return form.value.salePrice === null || form.value.salePrice === undefined
        ? null
        : Number(form.value.salePrice) - totalCost.value;
    }
    return form.value.listPrice === null || form.value.listPrice === undefined
      ? null
      : Number(form.value.listPrice) - totalCost.value;
  });
  const profitLabel = computed(() =>
    isSold.value ? t('inventory.field.profit') : t('inventory.field.expectedProfit')
  );

  const rules = computed<FormRules>(() => ({
    category: [{ required: true, message: t('common.notNull', { value: t('inventory.field.category') }) }],
    status: [{ required: true, message: t('common.notNull', { value: t('inventory.field.status') }) }],
    model: [
      {
        required: true,
        trigger: ['blur', 'input'],
        message: t('common.notNull', { value: t('inventory.field.model') }),
      },
    ],
    purchasePrice: [
      {
        required: true,
        type: 'number',
        trigger: ['blur', 'change'],
        message: t('common.notNull', { value: t('inventory.field.purchasePrice') }),
      },
    ],
    salePrice: [
      {
        trigger: ['blur', 'change'],
        validator: () => {
          if (isSold.value && (form.value.salePrice === null || form.value.salePrice === undefined)) {
            return new Error(t('inventory.salePriceRequired'));
          }
          return true;
        },
      },
    ],
  }));

  function toParams(item: InventoryDeviceItem): InventoryDeviceParams {
    return {
      id: item.id,
      deviceNo: item.deviceNo,
      category: item.category,
      brand: item.brand,
      model: item.model,
      serialNumber: item.serialNumber,
      spec: item.spec,
      conditionGrade: item.conditionGrade,
      batteryHealth: item.batteryHealth ?? null,
      testNotes: item.testNotes,
      status: item.status,
      currency: item.currency,
      purchaseSource: item.purchaseSource,
      purchaseDate: item.purchaseDate ?? null,
      purchasePrice: Number(item.purchasePrice ?? 0),
      partsCost: item.partsCost ?? null,
      otherCost: item.otherCost ?? null,
      listPrice: item.listPrice ?? null,
      listingUrl: item.listingUrl,
      saleDate: item.saleDate ?? null,
      salePrice: item.salePrice ?? null,
      saleChannel: item.saleChannel,
      customerId: item.customerId,
      buyerName: item.buyerName,
      hoursSpent: item.hoursSpent ?? null,
      remark: item.remark,
    };
  }

  async function init() {
    if (!props.deviceId) {
      form.value = emptyForm();
      return;
    }
    try {
      const detail = await getInventoryDevice(props.deviceId);
      form.value = toParams(detail);
    } catch (error) {
      // eslint-disable-next-line no-console
      console.log(error);
    }
  }

  watch(visible, (val) => {
    if (val) {
      formRef.value?.restoreValidation();
      init();
    }
  });

  function handleSave() {
    formRef.value?.validate(async (errors) => {
      if (errors) return;
      saving.value = true;
      try {
        if (form.value.id) {
          await updateInventoryDevice(form.value);
        } else {
          await addInventoryDevice(form.value);
        }
        message.success(t('common.saveSuccess'));
        visible.value = false;
        emit('saved');
      } catch (error) {
        // eslint-disable-next-line no-console
        console.log(error);
      } finally {
        saving.value = false;
      }
    });
  }
</script>
