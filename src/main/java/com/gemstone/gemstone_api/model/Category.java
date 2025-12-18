package com.gemstone.gemstone_api.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "categories")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column
    private String mainImage;
    
    @Column(nullable = false, unique = true)
    private String sku;
    
    @Column(nullable = false)
    private Integer quantity;
    
    @Column(nullable = false)
    private Double price;
    
    @Column
    private Double offeredPercentage;
    
    @Column
    private Double offeredPrice;
    
    @Column(nullable = false)
    private Boolean stockAvailability = true;
    
    @Column(nullable = false)
    private String status = "Active";
    
    // EAGER so edit form can reliably render selected attribute without relying on OpenEntityManagerInView
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "attribute_id")
    private Attribute attribute;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "category_images", joinColumns = @JoinColumn(name = "category_id"))
    @Column(name = "image_url")
    private List<String> images = new ArrayList<>();
    
    @Column
    private String video;
    
    @Column
    private Integer stock;
}

