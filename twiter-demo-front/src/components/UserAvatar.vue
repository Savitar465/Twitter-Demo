<script setup>
import { computed } from 'vue'

const props = defineProps({
  user: { type: Object, required: true },
  size: { type: Number, default: 44 },
})

const COLORS = ['#1d9bf0', '#7856ff', '#f91880', '#ff7a00', '#00ba7c', '#ffd400']

const color = computed(() => COLORS[props.user.id % COLORS.length])
const initial = computed(() => props.user.screenName.charAt(0).toUpperCase())
</script>

<template>
  <div
    class="avatar"
    :style="{ width: size + 'px', height: size + 'px', background: color, fontSize: size * 0.45 + 'px' }"
    :title="user.profileImage"
  >
    {{ initial }}
  </div>
</template>

<style scoped>
.avatar {
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 700;
  flex-shrink: 0;
  user-select: none;
}
</style>
