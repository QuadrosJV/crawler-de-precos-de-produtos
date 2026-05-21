package domain;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.util.UUID;

@Entity
@Table(name = "product_link")
public class ProductLink implements EntityInterface {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "uuid", length = 36)
    private UUID uuid;

    @Column(name = "nome_loja", nullable = false)
    private String nomeLoja;

    @Column(name = "url", nullable = false)
    private String url;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_uuid", nullable = false)
    private Product product;

    public ProductLink() {
    }

    public ProductLink(String nomeLoja, String url) {
        this.nomeLoja = nomeLoja;
        this.url = url;
    }

    public ProductLink(String nomeLoja, String url, Product product) {
        this.nomeLoja = nomeLoja;
        this.url = url;
        this.product = product;
    }

    public ProductLink(UUID uuid, String nomeLoja, String url, Product product) {
        this.uuid = uuid;
        this.nomeLoja = nomeLoja;
        this.url = url;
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

    public String getNomeLoja() {
        return nomeLoja;
    }

    public void setNomeLoja(String nomeLoja) {
        this.nomeLoja = nomeLoja;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    @Override
    public String toString() {
        return "ProductLink{" +
                "uuid=" + uuid +
                ", nomeLoja='" + nomeLoja + '\'' +
                ", url='" + url + '\'' +
                '}';
    }
}
