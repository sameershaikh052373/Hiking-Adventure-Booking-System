package com.example.HikingAdventuresProject.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.HikingAdventuresProject.Entity.Category;
import com.example.HikingAdventuresProject.Entity.Trail;

@Repository
public interface TrailRepository  extends JpaRepository<Trail,Integer>{
	
		
		 @Query("SELECT p FROM Trail p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
		    List<Trail> searchByKeyword(@Param("keyword") String keyword);
		
		Optional<Trail> findById(Integer id);
		List<Trail> findByCategory(Category category);
		List<Trail> findByNameContainingIgnoreCaseOrLocationContainingIgnoreCase(String name, String location);	
		
		 List<Trail> findAllByOrderByNameAsc();
		    List<Trail> findAllByOrderByNameDesc();
		    List<Trail> findAllByOrderByPriceAsc();   
		    List<Trail> findAllByOrderByPriceDesc();
	

}
