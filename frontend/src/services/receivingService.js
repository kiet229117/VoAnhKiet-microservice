import { receivingApi } from "./api";

export const receivingService = {
  getAll: async () => (await receivingApi.get("/receipts")).data,
  create: async (data) => (await receivingApi.post("/receipts", data)).data,
  inspect: async (id, data) => (await receivingApi.put(`/receipts/${id}/inspect`, data)).data,
  complete: async (id) => (await receivingApi.put(`/receipts/${id}/complete`)).data,
  cancel: async (id) => (await receivingApi.put(`/receipts/${id}/cancel`)).data,
  delete: async (id) => (await receivingApi.delete(`/receipts/${id}`)).data
};
