package com.example.HikingAdventuresProject.Repository;

import com.example.HikingAdventuresProject.Entity.BookingPersonDetails;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingPersonDetailsRepository extends JpaRepository<BookingPersonDetails, Long> {
} 