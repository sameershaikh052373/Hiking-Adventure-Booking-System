package com.example.HikingAdventuresProject.Repository;

import com.example.HikingAdventuresProject.Entity.BookingPersonDetails;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingPersonDetailRepository extends JpaRepository<BookingPersonDetails, Long> {}