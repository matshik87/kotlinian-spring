package com.taxi.repository

import com.taxi.entity.TaxiBooking
import org.springframework.data.repository.reactive.ReactiveCrudRepository
import org.springframework.stereotype.Repository

@Repository
interface TaxiRepository : ReactiveCrudRepository<TaxiBooking, String>