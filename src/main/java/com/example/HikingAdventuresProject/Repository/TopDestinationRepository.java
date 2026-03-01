package com.example.HikingAdventuresProject.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.HikingAdventuresProject.Entity.TopDestination;

public interface TopDestinationRepository extends JpaRepository <TopDestination, Integer> {
	
}