package com.kodnest.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "sales")
public class Sale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false, length = 120)
    private String note;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected Sale() {
    }

    public Sale(Item item, int quantity, String note) {
        this.item = item;
        this.quantity = quantity;
        this.note = note;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public Item getItem() { return item; }
    public int getQuantity() { return quantity; }
    public String getNote() { return note; }
    public Instant getCreatedAt() { return createdAt; }
}
