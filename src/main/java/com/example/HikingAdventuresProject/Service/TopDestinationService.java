package com.example.HikingAdventuresProject.Service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.HikingAdventuresProject.Entity.TopDestination;
import com.example.HikingAdventuresProject.Repository.TopDestinationRepository;

@Service
public class TopDestinationService {

    @Autowired
    private TopDestinationRepository repo;

    public List<TopDestination> getAll() {
        return repo.findAll();
    }

    public TopDestination getById(int id) {
        return repo.findById(id).orElse(null);
    }

    public void save(TopDestination dest) {
        repo.save(dest);
    }

    public void deleteById(int id) {
        repo.deleteById(id);
    }
}