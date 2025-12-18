package com.gemstone.gemstone_api.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.LinkedHashMap;
import java.util.Map;

@Entity
@Table(name = "attributes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Attribute {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column
    private String label1;

    @Column
    private String label2;

    @Column
    private String label3;

    @Column
    private String label4;

    @Column(nullable = false)
    private String status = "Active";

    @ElementCollection
    @CollectionTable(name = "attribute_key_values", joinColumns = @JoinColumn(name = "attribute_id"))
    @MapKeyColumn(name = "kv_key")
    @Column(name = "kv_value")
    private Map<String, String> keyValues = new LinkedHashMap<>();
}


