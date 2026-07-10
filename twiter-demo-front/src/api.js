// API client for the Spring Boot backend (port 8081).
// In dev, requests go through the Vite proxy (see vite.config.js) to avoid CORS.

const BASE = '/api'

async function request(path, options) {
  const response = await fetch(`${BASE}${path}`, options)
  if (!response.ok) {
    throw new Error(`${options?.method ?? 'GET'} ${path} failed: ${response.status}`)
  }
  return response.json()
}

// → [{ id, screenName, profileImage }]
export function getUsers() {
  return request('/users')
}

// → { id, screenName, profileImage }
export function getUser(userId) {
  return request(`/users/${userId}`)
}

// → [{ id, senderId, text, timestamp }] newest first
export function getTimeline(userId) {
  return request(`/users/${userId}/timeline`)
}

// → { id, senderId, text, timestamp }
export function createPost(userId, text) {
  return request(`/users/${userId}/tweets`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ message: text }),
  })
}

// → 201, no body
export async function followUser(userId, followeeId) {
  const response = await fetch(`${BASE}/users/${userId}/follow/${followeeId}`, {
    method: 'POST',
  })
  if (!response.ok) {
    const body = await response.json().catch(() => null)
    throw new Error(body?.error ?? `POST follow failed: ${response.status}`)
  }
}

// → [followeeId, ...]
export function getFollowing(userId) {
  return request(`/users/${userId}/following`)
}
