<template>
  <el-button-group>
    <el-button :type="locale === 'zh' ? 'primary' : 'default'" size="small" @click="setLocale('zh')">
      {{ t('common.languageZh') }}
    </el-button>
    <el-button :type="locale === 'en' ? 'primary' : 'default'" size="small" @click="setLocale('en')">
      {{ t('common.languageEn') }}
    </el-button>
  </el-button-group>
</template>

<script setup>
import { useLocale } from '../composables/useLocale'

const { locale, setLocale, t } = useLocale()
</script>
