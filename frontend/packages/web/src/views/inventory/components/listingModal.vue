<template>
  <n-modal v-model:show="visible" preset="card" :title="t('inventory.listing.title')" class="max-w-[560px]">
    <n-tabs v-model:value="lang" type="segment" class="mb-[12px]">
      <n-tab name="zh">{{ t('inventory.listing.zh') }}</n-tab>
      <n-tab name="en">{{ t('inventory.listing.en') }}</n-tab>
    </n-tabs>
    <n-spin :show="loading">
      <n-input v-model:value="text" type="textarea" :autosize="{ minRows: 8, maxRows: 16 }" />
    </n-spin>
    <div class="mt-[8px] text-[12px] text-[var(--text-n4)]">{{ t('inventory.listing.tip') }}</div>
    <template #footer>
      <div class="flex justify-end gap-[12px]">
        <n-button @click="visible = false">{{ t('common.close') }}</n-button>
        <n-button type="primary" :disabled="!text" @click="handleCopy">{{ t('inventory.listing.copy') }}</n-button>
      </div>
    </template>
  </n-modal>
</template>

<script setup lang="ts">
  import { NButton, NInput, NModal, NSpin, NTab, NTabs, useMessage } from 'naive-ui';

  import { useI18n } from '@lib/shared/hooks/useI18n';

  import { getInventoryListing } from '@/api/modules';

  const props = defineProps<{
    deviceId?: string;
  }>();

  const visible = defineModel<boolean>('visible', { required: true });

  const { t } = useI18n();
  const message = useMessage();

  const lang = ref<'zh' | 'en'>('zh');
  const text = ref('');
  const loading = ref(false);

  async function load() {
    if (!props.deviceId) return;
    loading.value = true;
    try {
      const res = await getInventoryListing(props.deviceId, lang.value);
      text.value = res.text;
    } catch (error) {
      // eslint-disable-next-line no-console
      console.log(error);
    } finally {
      loading.value = false;
    }
  }

  watch(visible, (val) => {
    if (val) load();
  });
  watch(lang, () => {
    if (visible.value) load();
  });

  async function handleCopy() {
    try {
      await navigator.clipboard.writeText(text.value);
      message.success(t('inventory.listing.copied'));
    } catch (error) {
      // eslint-disable-next-line no-console
      console.log(error);
    }
  }
</script>
