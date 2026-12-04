import { userApi } from "./api";

export const userService = {
  getAll: async () => (await userApi.get("/users")).data,
  create: async (data) => (await userApi.post("/users", data)).data,
  update: async (id, data) => (await userApi.put(`/users/${id}`, data)).data,
  updateStatus: async (id, status) => (await userApi.put(`/users/${id}/status`, { status })).data,
  delete: async (id) => (await userApi.delete(`/users/${id}`)).data
};
