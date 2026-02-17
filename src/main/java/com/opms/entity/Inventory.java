package com.opms.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "inventory")
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer stock;

    @OneToOne
    @JoinColumn(name = "product_id", nullable = false, unique = true)
    private Product product;

    public Inventory() {}

    public Long getId() { return id; }
    public Integer getStock() { return stock; }
    public Product getProduct() { return product; }

    public void setId(Long id) { this.id = id; }
    public void setStock(Integer stock) { this.stock = stock; }
    public void setProduct(Product product) { this.product = product; }
}
