package service;

import adapter.DatabaseStorage;
import domain.PriceHistory;

public class PriceHistoryService extends BaseService {
    public PriceHistoryService() {
        this.armazenamento = new DatabaseStorage<>(PriceHistory.class);
    }

    @SuppressWarnings("unchecked")
    public java.util.List<PriceHistory> getAll() {
        return (java.util.List<PriceHistory>) (java.util.List<?>) this.armazenamento.listAll();
    }
}
