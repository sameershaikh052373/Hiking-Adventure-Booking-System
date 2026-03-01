package com.example.HikingAdventuresProject.Repository;


import java.util.List;


import org.springframework.data.jpa.repository.JpaRepository;

import com.example.HikingAdventuresProject.Entity.BookingItem;
import com.example.HikingAdventuresProject.Entity.Trail;


public interface BookingItemRepository extends JpaRepository<BookingItem, Long> {
	 List<BookingItem> findByTrail(Trail trail);
	    
	}
	

