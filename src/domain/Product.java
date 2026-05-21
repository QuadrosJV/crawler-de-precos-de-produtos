package domain;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "product")
public class Product implements EntityInterface {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "uuid", length = 36)
    private UUID uuid;

    @Column(name = "nome", nullable = false)
    private String nome;

    @OneToMany(
            mappedBy = "product",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY)
    private List<ProductLink> links = new ArrayList<>();

    @OneToMany(
            mappedBy = "product",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY)
    private List<PriceHistory> historicoPrecos = new ArrayList<>();

    public Product() {
    }

    public Product(String nome) {
        this.nome = nome;
    }

    public Product(UUID uuid, String nome) {
        this.uuid = uuid;
        this.nome = nome;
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

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public List<ProductLink> getLinks() {
        return links;
    }

    public void setLinks(List<ProductLink> links) {
        this.links = links;
    }

    public List<PriceHistory> getHistoricoPrecos() {
        return historicoPrecos;
    }

    public void setHistoricoPrecos(List<PriceHistory> historicoPrecos) {
        this.historicoPrecos = historicoPrecos;
    }

    // Bidirectional helper methods to manage state integrity
    public void addLink(ProductLink link) {
        if (this.links == null) {
            this.links = new ArrayList<>();
        }
        this.links.add(link);
        link.setProduct(this);
    }

    public void removeLink(ProductLink link) {
        if (this.links != null) {
            this.links.remove(link);
            link.setProduct(null);
        }
    }

    public void addPriceHistory(PriceHistory priceHistory) {
        if (this.historicoPrecos == null) {
            this.historicoPrecos = new ArrayList<>();
        }
        this.historicoPrecos.add(priceHistory);
        priceHistory.setProduct(this);
    }

    public void removePriceHistory(PriceHistory priceHistory) {
        if (this.historicoPrecos != null) {
            this.historicoPrecos.remove(priceHistory);
            priceHistory.setProduct(null);
        }
    }

    @Override
    public String toString() {
        return "Product{" +
                "uuid=" + uuid +
                ", nome='" + nome + '\'' +
                ", links=" + links +
                ", historicoPrecos=" + historicoPrecos +
                '}';
    }
}
