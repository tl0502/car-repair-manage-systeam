import { computed } from 'vue'
import { useLocaleStore } from '../stores/locale'
import { messages } from '../i18n/messages'

export const useLocale = () => {
  const localeStore = useLocaleStore()
  const locale = computed(() => localeStore.locale)

  const t = (key) => {
    const current = messages[locale.value] || messages.zh
    return current[key] || messages.zh[key] || key
  }

  return {
    locale,
    t,
    setLocale: localeStore.setLocale,
    toggleLocale: localeStore.toggleLocale
  }
}
