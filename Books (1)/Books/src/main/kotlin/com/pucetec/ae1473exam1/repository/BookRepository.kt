package com.pucetec.ae1473exam1.repository

import com.pucetec.ae1473exam1.entity.Book
import org.springframework.data.jpa.repository.JpaRepository

interface BookRepository : JpaRepository<Book, Long>
