package com.gemstone.gemstone_api.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "payment_methods")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentMethod {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false)
    private String status = "Active"; // Active/Inactive

    // Options
    @Column(nullable = false)
    private boolean card = false;

    @Column(nullable = false)
    private boolean upiId = false;

    @Column(nullable = false)
    private boolean qrCode = false;

    @Column(nullable = false)
    private boolean cashOnDelivery = false;
}


