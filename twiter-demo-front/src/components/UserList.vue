<script setup>
import { ref } from 'vue'
import UserAvatar from './UserAvatar.vue'

const props = defineProps({
  users: { type: Array, required: true },
  followingIds: { type: Array, default: () => [] },
})
const emit = defineEmits(['select', 'follow'])

const followId = ref('')

function isFollowing(id) {
  return props.followingIds.includes(id)
}

function submitFollowById() {
  const id = Number(followId.value)
  if (!Number.isInteger(id) || id <= 0) return
  emit('follow', id)
  followId.value = ''
}
</script>

<template>
  <section class="panel">
    <h2>Follow by ID</h2>
    <form class="follow-form" @submit.prevent="submitFollowById">
      <input
        v-model="followId"
        type="number"
        min="1"
        placeholder="User ID…"
        aria-label="User ID to follow"
      />
      <button type="submit" class="primary" :disabled="!followId">Follow</button>
    </form>

    <h2>Users</h2>
    <div v-for="user in users" :key="user.id" class="row">
      <UserAvatar :user="user" :size="36" />
      <div class="info">
        <span class="name">{{ user.screenName }} <span class="id">#{{ user.id }}</span></span>
        <span class="handle">@{{ user.screenName }}</span>
      </div>
      <button
        v-if="!isFollowing(user.id)"
        class="primary"
        @click="$emit('follow', user.id)"
      >
        Follow
      </button>
      <button v-else class="following" disabled>Following</button>
      <button @click="$emit('select', user.id)">Log in</button>
    </div>
  </section>
</template>

<style scoped>
.panel {
  background: var(--panel);
  border: 1px solid var(--border);
  border-radius: 16px;
  padding: 12px 16px;
}
h2 {
  font-size: 1.15em;
  margin: 4px 0 10px;
  color: var(--text);
}
.follow-form {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
}
.follow-form input {
  flex: 1;
  min-width: 0;
  font: inherit;
  color: var(--text);
  background: transparent;
  border: 1px solid var(--border);
  border-radius: 999px;
  padding: 6px 12px;
}
.follow-form input:focus {
  outline: none;
  border-color: var(--accent);
}
.row {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 0;
}
.info {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
  line-height: 1.3;
}
.name {
  font-weight: 700;
  color: var(--text);
}
.id {
  color: var(--muted);
  font-weight: 400;
  font-size: 0.85em;
}
.handle {
  color: var(--muted);
  font-size: 0.88em;
}
button {
  border: 1px solid var(--border);
  border-radius: 999px;
  padding: 6px 14px;
  font-weight: 700;
  font-size: 0.85em;
  cursor: pointer;
  background: transparent;
  color: var(--text);
  white-space: nowrap;
}
button:hover:not(:disabled) {
  border-color: var(--accent);
  color: var(--accent);
}
button.primary {
  background: var(--accent);
  border-color: var(--accent);
  color: #fff;
}
button.primary:hover:not(:disabled) {
  opacity: 0.85;
  color: #fff;
}
button.primary:disabled {
  opacity: 0.5;
  cursor: default;
}
button.following {
  color: var(--muted);
  cursor: default;
}
</style>
