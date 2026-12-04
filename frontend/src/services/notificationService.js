import { notificationApi } from "./api";

export const notificationService = {
  getAll: async () => (await notificationApi.get("/notifications")).data,
  getUnread: async () => (await notificationApi.get("/notifications/unread")).data,
  send: async (data) => (await notificationApi.post("/notifications/send", data)).data,
  markRead: async (id) => (await notificationApi.put(`/notifications/${id}/read`)).data,
  markAllRead: async () => (await notificationApi.put("/notifications/read-all")).data,
  delete: async (id) => (await notificationApi.delete(`/notifications/${id}`)).data
};
