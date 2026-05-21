package service;

import adapter.DatabaseStorage;
import domain.Product;

public class ProductService extends BaseService {
    public ProductService() {
        this.armazenamento = new DatabaseStorage<>(Product.class);
    }

    @SuppressWarnings("unchecked")
    public java.util.List<Product> getAll() {
        return (java.util.List<Product>) (java.util.List<?>) this.armazenamento.listAll();
    }
}
