<script setup>
import { ref, computed } from 'vue'
import UserAvatar from './UserAvatar.vue'

const props = defineProps({
  user: { type: Object, required: true },
})
const emit = defineEmits(['submit'])

const MAX_LENGTH = 280
const text = ref('')
const remaining = computed(() => MAX_LENGTH - text.value.length)
const canPost = computed(() => text.value.trim().length > 0 && remaining.value >= 0)

function submit() {
  if (!canPost.value) return
  emit('submit', text.value.trim())
  text.value = ''
}
</script>

<template>
  <form class="composer" @submit.prevent="submit">
    <UserAvatar :user="props.user" />
    <div class="composer-main">
      <textarea
        v-model="text"
        rows="2"
        placeholder="What's happening?"
        @keydown.ctrl.enter="submit"
      ></textarea>
      <div class="composer-footer">
        <span class="counter" :class="{ over: remaining < 0 }">{{ remaining }}</span>
        <button type="submit" :disabled="!canPost">Post</button>
      </div>
    </div>
  </form>
</template>

<style scoped>
.composer {
  display: flex;
  gap: 12px;
  padding: 16px;
  border-bottom: 1px solid var(--border);
}
.composer-main {
  flex: 1;
  min-width: 0;
}
textarea {
  width: 100%;
  border: none;
  outline: none;
  resize: vertical;
  font: inherit;
  font-size: 1.15em;
  background: transparent;
  color: var(--text);
  padding: 8px 0;
}
textarea::placeholder {
  color: var(--muted);
}
.composer-footer {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 12px;
  border-top: 1px solid var(--border);
  padding-top: 10px;
}
.counter {
  color: var(--muted);
  font-size: 0.88em;
}
.counter.over {
  color: #f4212e;
  font-weight: 700;
}
button {
  background: var(--accent);
  color: #fff;
  border: none;
  border-radius: 999px;
  padding: 8px 20px;
  font-weight: 700;
  font-size: 0.95em;
  cursor: pointer;
}
button:disabled {
  opacity: 0.5;
  cursor: default;
}
button:not(:disabled):hover {
  filter: brightness(0.92);
}
</style>
