package com.stockpilot.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "stock_adjustment_items")
public class StockAdjustmentItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "adjustment_id", nullable = false)
    private StockAdjustment adjustment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "quantity_change", nullable = false)
    private Integer quantityChange;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public StockAdjustment getAdjustment() { return adjustment; }
    public void setAdjustment(StockAdjustment adjustment) { this.adjustment = adjustment; }
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
    public Integer getQuantityChange() { return quantityChange; }
    public void setQuantityChange(Integer quantityChange) { this.quantityChange = quantityChange; }
}
