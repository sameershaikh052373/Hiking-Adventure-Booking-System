package com.example.HikingAdventuresProject.Service;




import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.example.HikingAdventuresProject.Entity.Trail;
import com.example.HikingAdventuresProject.Repository.BookingItemRepository;
import com.example.HikingAdventuresProject.Repository.TrailRepository;

@Service
public class TrailService {

    @Value("${app.upload.dir:uploads}")
    private String uploadDirectory;

    @Autowired
    private TrailRepository repo;

    @Autowired
    private BookingItemRepository bookingItemRepository;

    public List<Trail> getAllTrails() {
        return repo.findAll();
    }

    public void addTrail(Trail newtrail) {
    }

    public void deleteTrail(int id) {
        repo.deleteById(id);
    }

    public Trail getSingleTrail(int id) {
        return repo.findById(id).get();
    }

    public void updateTrail(int id, Trail uptrail) {
        uptrail.setId(id);
        repo.save(uptrail);
    }

    public Trail getTrailById(int id) {
        return repo.findById(id).orElse(null);
    }

    public void saveTrail(Trail trail) {
        repo.save(trail);
    }

    public void deleteTrailById(int id) {
        repo.deleteById(id);
    }

    public List<Trail> searchTrails(String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            return repo.findAll();
        }
        return repo.findByNameContainingIgnoreCaseOrLocationContainingIgnoreCase(keyword, keyword);
    }

    public List<Trail> getSortedTrails(String sortOption, List<Trail> trails) {
        switch (sortOption) {
            case "lowestPrice":
                return trails.stream()
                        .sorted(Comparator.comparingDouble(Trail::getPrice))
                        .collect(Collectors.toList());
            case "highestPrice":
                return trails.stream()
                        .sorted(Comparator.comparingDouble(Trail::getPrice).reversed())
                        .collect(Collectors.toList());
            case "nameAsc":
                return trails.stream()
                        .sorted(Comparator.comparing(Trail::getName, String.CASE_INSENSITIVE_ORDER))
                        .collect(Collectors.toList());
            case "nameDesc":
                return trails.stream()
                        .sorted(Comparator.comparing(Trail::getName, String.CASE_INSENSITIVE_ORDER).reversed())
                        .collect(Collectors.toList());
            default:
                return trails;
        }
    }

    
    public List<Trail> getFilteredAndSortedTrails(String keyword, String sortOption) {
        List<Trail> filteredTrails = searchTrails(keyword);
        return sortOption == null || sortOption.isEmpty()
                ? filteredTrails
                : getSortedTrails(sortOption, filteredTrails);
    }
    
    
    
    
}
