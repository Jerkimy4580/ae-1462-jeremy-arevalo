package com.pucetec.ae1473exam1.entity

import jakarta.persistence.*

@Entity
@Table(name = "books")
class Book(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    
    @Column
    val title: String = "",
    
    @Column
    val author: String = "",
    
    @Column
    val priceUsd: Double = 0.0
)
