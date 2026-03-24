package fr.amu.univ.miage.m1.glq.mrs.bbom.domaine.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private fr.amu.univ.miage.m1.glq.mrs.bbom.domaine.model.OrderStatus status = fr.amu.univ.miage.m1.glq.mrs.bbom.domaine.model.OrderStatus.DRAFT;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<fr.amu.univ.miage.m1.glq.mrs.bbom.domaine.model.OrderLine> lines = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public fr.amu.univ.miage.m1.glq.mrs.bbom.domaine.model.OrderStatus getStatus() {
        return status;
    }

    public void setStatus(fr.amu.univ.miage.m1.glq.mrs.bbom.domaine.model.OrderStatus status) {
        this.status = status;
    }

    public List<fr.amu.univ.miage.m1.glq.mrs.bbom.domaine.model.OrderLine> getLines() {
        return lines;
    }

    public void setLines(List<fr.amu.univ.miage.m1.glq.mrs.bbom.domaine.model.OrderLine> lines) {
        this.lines = lines;
    }

    public BigDecimal getTotalPrice() {
        BigDecimal total = BigDecimal.ZERO;
        for (fr.amu.univ.miage.m1.glq.mrs.bbom.domaine.model.OrderLine line : lines) {
            if (line.getLinePrice() != null) {
                total = total.add(line.getLinePrice());
            }
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}


