package fr.amu.univ.miage.m1.glq.mrs.bbom.order.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class Order {

    private Long id;
    private OrderStatus status = OrderStatus.DRAFT;
    private List<OrderLine> lines = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public List<OrderLine> getLines() {
        return lines;
    }

    public void setLines(List<OrderLine> lines) {
        this.lines = lines;
    }

    public BigDecimal getTotalPrice() {
        BigDecimal total = BigDecimal.ZERO;
        for (OrderLine line : lines) {
            if (line.getLinePrice() != null) {
                total = total.add(line.getLinePrice());
            }
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}

