<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import * as api from './api.js'
import PostComposer from './components/PostComposer.vue'
import PostItem from './components/PostItem.vue'
import UserList from './components/UserList.vue'
import UserAvatar from './components/UserAvatar.vue'

const currentUserId = ref(Number(localStorage.getItem('currentUserId')) || null)
const timeline = ref([])
const allUsers = ref([])
const following = ref([])
const loading = ref(true)
const error = ref(null)

const usersById = computed(() =>
  Object.fromEntries(allUsers.value.map((u) => [u.id, u])),
)
const currentUser = computed(() => usersById.value[currentUserId.value] ?? null)

// Join tweets with their sender's user row (the API returns senderId only)
const timelineWithSenders = computed(() =>
  timeline.value.map((post) => ({
    ...post,
    sender: usersById.value[post.senderId] ?? {
      id: post.senderId,
      screenName: `user ${post.senderId}`,
      profileImage: '',
    },
  })),
)

const otherUsers = computed(() =>
  allUsers.value.filter((u) => u.id !== currentUserId.value),
)

async function refresh() {
  const [posts, followeeIds] = await Promise.all([
    api.getTimeline(currentUserId.value),
    api.getFollowing(currentUserId.value),
  ])
  timeline.value = posts
  following.value = followeeIds
}

onMounted(async () => {
  try {
    allUsers.value = await api.getUsers()
    if (!usersById.value[currentUserId.value]) {
      currentUserId.value = allUsers.value[0]?.id ?? null
    }
    if (currentUserId.value) await refresh()
  } catch (e) {
    error.value = `Could not reach the backend: ${e.message}`
  } finally {
    loading.value = false
  }
})

watch(currentUserId, async (id) => {
  if (!id) return
  localStorage.setItem('currentUserId', id)
  error.value = null
  try {
    await refresh()
  } catch (e) {
    error.value = `Failed to load timeline: ${e.message}`
  }
})

async function handlePost(text) {
  try {
    await api.createPost(currentUserId.value, text)
    await refresh()
  } catch (e) {
    error.value = `Failed to post: ${e.message}`
  }
}

async function handleFollow(followeeId) {
  error.value = null
  try {
    await api.followUser(currentUserId.value, followeeId)
    // The backend evicted this user's timeline cache; refreshing
    // reloads it (once) from the DB including the new followee.
    await refresh()
  } catch (e) {
    error.value = `Failed to follow user ${followeeId}: ${e.message}`
  }
}
</script>

<template>
  <div class="layout">
    <header class="topbar">
      <span class="brand">🐦 twiter</span>
      <div v-if="currentUser" class="me">
        <label class="switch-label" for="user-switch">Logged in as</label>
        <select id="user-switch" v-model="currentUserId">
          <option v-for="user in allUsers" :key="user.id" :value="user.id">
            @{{ user.screenName }}
          </option>
        </select>
        <UserAvatar :user="currentUser" :size="34" />
      </div>
    </header>

    <div v-if="error" class="error">{{ error }}</div>

    <div v-if="loading" class="loading">Loading…</div>

    <div v-else-if="currentUser" class="content">
      <main class="feed">
        <PostComposer :user="currentUser" @submit="handlePost" />
        <PostItem v-for="post in timelineWithSenders" :key="post.id" :post="post" />
        <p v-if="timeline.length === 0" class="empty">
          Nothing here yet. Write your first post!
        </p>
      </main>

      <aside class="sidebar">
        <UserList
          :users="otherUsers"
          :following-ids="following"
          @select="currentUserId = $event"
          @follow="handleFollow"
        />
      </aside>
    </div>
  </div>
</template>

<style scoped>
.layout {
  max-width: 980px;
  margin: 0 auto;
  padding: 0 12px;
}
.topbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 4px;
  border-bottom: 1px solid var(--border);
  position: sticky;
  top: 0;
  background: var(--bg);
  z-index: 10;
}
.brand {
  font-size: 1.3em;
  font-weight: 800;
  color: var(--accent);
}
.me {
  display: flex;
  align-items: center;
  gap: 10px;
}
.switch-label {
  color: var(--muted);
  font-size: 0.9em;
}
select {
  font: inherit;
  font-weight: 600;
  color: var(--text);
  background: var(--panel);
  border: 1px solid var(--border);
  border-radius: 999px;
  padding: 6px 10px;
  cursor: pointer;
}
.loading {
  padding: 40px;
  text-align: center;
  color: var(--muted);
}
.error {
  margin: 16px 0;
  padding: 12px 16px;
  border: 1px solid #f4212e;
  border-radius: 12px;
  color: #f4212e;
  background: rgba(244, 33, 46, 0.06);
}
.content {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 300px;
  gap: 20px;
  align-items: start;
  padding-top: 16px;
}
.feed {
  border: 1px solid var(--border);
  border-radius: 16px;
  overflow: hidden;
  background: var(--panel);
}
.feed > :last-child {
  border-bottom: none;
}
.empty {
  padding: 32px 16px;
  text-align: center;
  color: var(--muted);
}
@media (max-width: 760px) {
  .content {
    grid-template-columns: 1fr;
  }
  .sidebar {
    order: -1;
  }
}
</style>
