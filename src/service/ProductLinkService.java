package service;

import adapter.DatabaseStorage;
import domain.ProductLink;

public class ProductLinkService extends BaseService {
    public ProductLinkService() {
        this.armazenamento = new DatabaseStorage<>(ProductLink.class);
    }

    @SuppressWarnings("unchecked")
    public java.util.List<ProductLink> getAll() {
        return (java.util.List<ProductLink>) (java.util.List<?>) this.armazenamento.listAll();
    }
}
