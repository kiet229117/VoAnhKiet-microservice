import { inventoryApi } from "./api";

export const inventoryService = {
  getAll: async () => (await inventoryApi.get("/inventories")).data,
  getLowStock: async () => (await inventoryApi.get("/inventories/low-stock")).data,
  getTransactions: async () => (await inventoryApi.get("/inventories/transactions")).data,
  create: async (data) => (await inventoryApi.post("/inventories", data)).data,
  update: async (id, data) => (await inventoryApi.put(`/inventories/${id}`, data)).data,
  delete: async (id) => (await inventoryApi.delete(`/inventories/${id}`)).data,
  inbound: async (data) => (await inventoryApi.post("/inventories/inbound", data)).data,
  adjust: async (data) => (await inventoryApi.post("/inventories/adjust", data)).data
};
