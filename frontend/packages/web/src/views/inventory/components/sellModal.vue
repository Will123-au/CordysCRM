<template>
  <n-modal
    v-model:show="visible"
    preset="card"
    :title="t('inventory.sell.title')"
    class="max-w-[480px]"
    :mask-closable="false"
  >
    <div v-if="device" class="mb-[12px] text-[var(--text-n2)]">
      {{ [device.brand, device.model, device.deviceNo].filter(Boolean).join(' · ') }}
    </div>
    <n-form ref="formRef" :model="form" :rules="rules" label-placement="top">
      <n-grid :cols="2" :x-gap="12">
        <n-form-item-gi :label="t('inventory.field.salePrice')" path="salePrice">
          <n-input-number v-model:value="form.salePrice" :min="0" :precision="2" class="w-full" />
        </n-form-item-gi>
        <n-form-item-gi :label="t('inventory.field.saleDate')" path="saleDate">
          <n-date-picker v-model:value="form.saleDate" type="date" class="w-full" />
        </n-form-item-gi>
        <n-form-item-gi :label="t('inventory.field.saleChannel')" path="saleChannel">
          <n-auto-complete v-model:value="form.saleChannel" :options="channelOptions" :maxlength="64" />
        </n-form-item-gi>
        <n-form-item-gi :label="t('inventory.field.buyerName')" path="buyerName">
          <n-input v-model:value="form.buyerName" :maxlength="128" />
        </n-form-item-gi>
      </n-grid>
      <div v-if="profit !== null" class="text-[14px]">
        {{ t('inventory.field.profit') }}：
        <span class="font-medium" :class="profit < 0 ? 'text-[var(--error-red)]' : 'text-[var(--success-green)]'">
          {{ formatMoney(profit, device?.currency) }}
        </span>
      </div>
    </n-form>
    <template #footer>
      <div class="flex justify-end gap-[12px]">
        <n-button @click="visible = false">{{ t('common.cancel') }}</n-button>
        <n-button type="primary" :loading="saving" @click="handleConfirm">{{ t('common.confirm') }}</n-button>
      </div>
    </template>
  </n-modal>
</template>

<script setup lang="ts">
  import {
    FormInst,
    FormRules,
    NAutoComplete,
    NButton,
    NDatePicker,
    NForm,
    NFormItemGi,
    NGrid,
    NInput,
    NInputNumber,
    NModal,
    useMessage,
  } from 'naive-ui';

  import { useI18n } from '@lib/shared/hooks/useI18n';
  import type { InventoryDeviceItem } from '@lib/shared/models/inventory';

  import { updateInventoryDeviceStatus } from '@/api/modules';

  import { CHANNEL_SUGGESTIONS, formatMoney } from '../options';

  const props = defineProps<{
    device?: InventoryDeviceItem;
  }>();

  const emit = defineEmits<{
    (e: 'saved'): void;
  }>();

  const visible = defineModel<boolean>('visible', { required: true });

  const { t } = useI18n();
  const message = useMessage();
  const formRef = ref<FormInst | null>(null);
  const saving = ref(false);

  const form = ref<{ salePrice: number | null; saleDate: number; saleChannel?: string; buyerName?: string }>({
    salePrice: null,
    saleDate: Date.now(),
  });

  const channelOptions = computed(() => {
    const keyword = (form.value.saleChannel || '').toLowerCase();
    return CHANNEL_SUGGESTIONS.filter((item) => item.toLowerCase().includes(keyword));
  });

  const profit = computed(() => {
    if (!props.device || form.value.salePrice === null) return null;
    return Number(form.value.salePrice) - Number(props.device.totalCost ?? 0);
  });

  const rules = computed<FormRules>(() => ({
    salePrice: [
      {
        required: true,
        type: 'number',
        trigger: ['blur', 'change'],
        message: t('inventory.salePriceRequired'),
      },
    ],
  }));

  watch(visible, (val) => {
    if (val && props.device) {
      formRef.value?.restoreValidation();
      form.value = {
        salePrice: props.device.listPrice ?? null,
        saleDate: Date.now(),
        saleChannel: props.device.saleChannel,
        buyerName: props.device.buyerName,
      };
    }
  });

  function handleConfirm() {
    formRef.value?.validate(async (errors) => {
      if (errors || !props.device) return;
      saving.value = true;
      try {
        await updateInventoryDeviceStatus({
          id: props.device.id,
          status: 'SOLD',
          salePrice: form.value.salePrice,
          saleDate: form.value.saleDate,
          saleChannel: form.value.saleChannel,
          buyerName: form.value.buyerName,
        });
        message.success(t('common.updateSuccess'));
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
