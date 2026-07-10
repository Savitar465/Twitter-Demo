<script setup>
import UserAvatar from './UserAvatar.vue'

defineProps({
  post: { type: Object, required: true },
})

function formatTime(unixSeconds) {
  const date = new Date(unixSeconds * 1000)
  const diff = Date.now() - date.getTime()
  const minutes = Math.floor(diff / 60000)
  if (minutes < 1) return 'now'
  if (minutes < 60) return `${minutes}m`
  const hours = Math.floor(minutes / 60)
  if (hours < 24) return `${hours}h`
  return date.toLocaleDateString(undefined, { month: 'short', day: 'numeric', year: 'numeric' })
}
</script>

<template>
  <article class="post">
    <UserAvatar :user="post.sender" />
    <div class="post-body">
      <header class="post-header">
        <span class="name">{{ post.sender.screenName }}</span>
        <span class="handle">@{{ post.sender.screenName }}</span>
        <span class="dot">·</span>
        <time class="time">{{ formatTime(post.timestamp) }}</time>
      </header>
      <p class="text">{{ post.text }}</p>
    </div>
  </article>
</template>

<style scoped>
.post {
  display: flex;
  gap: 12px;
  padding: 14px 16px;
  border-bottom: 1px solid var(--border);
  transition: background 0.15s;
}
.post:hover {
  background: var(--hover);
}
.post-body {
  min-width: 0;
}
.post-header {
  display: flex;
  gap: 5px;
  align-items: baseline;
  flex-wrap: wrap;
}
.name {
  font-weight: 700;
  color: var(--text);
}
.handle,
.dot,
.time {
  color: var(--muted);
  font-size: 0.92em;
}
.text {
  margin: 3px 0 0;
  color: var(--text);
  white-space: pre-wrap;
  overflow-wrap: break-word;
}
</style>
