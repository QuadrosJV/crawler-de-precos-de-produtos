package domain;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "price_history")
public class PriceHistory implements EntityInterface {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "uuid", length = 36)
    private UUID uuid;

    @Column(name = "preco", nullable = false)
    private Double preco;

    @Column(name = "loja", nullable = false)
    private String loja;

    @Column(name = "data_coleta", nullable = false)
    private LocalDateTime dataColeta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_uuid", nullable = false)
    private Product product;

    public PriceHistory() {
    }

    public PriceHistory(Double preco, String loja, LocalDateTime dataColeta) {
        this.preco = preco;
        this.loja = loja;
        this.dataColeta = dataColeta;
    }

    public PriceHistory(Double preco, String loja, LocalDateTime dataColeta, Product product) {
        this.preco = preco;
        this.loja = loja;
        this.dataColeta = dataColeta;
        this.product = product;
    }

    public PriceHistory(UUID uuid, Double preco, String loja, LocalDateTime dataColeta, Product product) {
        this.uuid = uuid;
        this.preco = preco;
        this.loja = loja;
        this.dataColeta = dataColeta;
        this.product = product;
    }

    @Override
    public UUID getUUID() {
        return this.uuid;
    }

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public Double getPreco() {
        return preco;
    }

    public void setPreco(Double preco) {
        this.preco = preco;
    }

    public String getLoja() {
        return loja;
    }

    public void setLoja(String loja) {
        this.loja = loja;
    }

    public LocalDateTime getDataColeta() {
        return dataColeta;
    }

    public void setDataColeta(LocalDateTime dataColeta) {
        this.dataColeta = dataColeta;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    @Override
    public String toString() {
        return "PriceHistory{" +
                "uuid=" + uuid +
                ", preco=" + preco +
                ", loja='" + loja + '\'' +
                ", dataColeta=" + dataColeta +
                '}';
    }
}
