package com.example.HikingAdventuresProject.Controller;


import java.util.Collection;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import com.example.HikingAdventuresProject.Entity.Booking;
import com.example.HikingAdventuresProject.Entity.TopDestination;
import com.example.HikingAdventuresProject.Entity.Trail;
import com.example.HikingAdventuresProject.Repository.BookingRepository;
import com.example.HikingAdventuresProject.Service.TopDestinationService;
import com.example.HikingAdventuresProject.Service.TrailService;

import jakarta.validation.Valid;


@Controller
public class AdminController {
	  @Autowired
	  private BookingRepository bookingRepository;

    @Autowired
    private TrailService service;
    @Autowired
    private TopDestinationService topService;

    // Admin dashboard home
    @GetMapping("/admin/home")
    public String showAdminHomePage(Model model) {
        Collection<Trail> trails = service.getAllTrails();
        model.addAttribute("trails", trails); // For admin/index.html

        List<TopDestination> topDestinations = topService.getAll();
        model.addAttribute("topDestinations", topDestinations); 
        return "admin/index";
    }
    
    

    @GetMapping("/admin/add")
    public String showAddTourForm(@Valid Model model) {
    	
        model.addAttribute("trail", new Trail());
        return "admin/addTour";
    }

  

    // Save new or updated tour
    @PostMapping("/admin/add")
    public String addTour(
            @Valid @ModelAttribute("trail") Trail newtrail,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("trail", newtrail);
            return "admin/addTour";
        }

        service.saveTrail(newtrail);
        return "redirect:/admin/home";
    }


    // Show form to edit existing tour
    @GetMapping("/admin/update/{id}")
    public String showEditForm(@Valid @PathVariable int id, Model model) {
        Trail newtrail = service.getSingleTrail(id);
        model.addAttribute("trail", newtrail);
        return "admin/updateTour";
    }
    
    @PostMapping("/admin/update/{id}")
    public String UpdateTrail(
            @PathVariable Integer id,
            @Valid @ModelAttribute("trail") Trail uptrail,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("trail", uptrail);
            return "admin/updateTour";
        }

        service.updateTrail(id, uptrail);
        return "redirect:/admin/home";
    }


    // Delete a tour
    @GetMapping("/admin/delete/{id}")
    public String deleteTour(@PathVariable int id) {
        service.deleteTrailById(id);
        return "redirect:/admin/home";
    }
    @GetMapping("/admin/all-booking")
    public String viewAllBookings(Model model) {
        List<Booking> allBookings = bookingRepository.findAll();
        model.addAttribute("bookings", allBookings);
        return "admin/admin_bookings";
    }
    @GetMapping("/admin/top-destination/add")
    public String showAddTopDestinationForm(@Valid Model model) {
        model.addAttribute("destination", new TopDestination());
        return "admin/add_top_destination";
    }
    @PostMapping("/admin/top-destination/add")
    public String addTopDestination(
            @Valid @ModelAttribute("destination") TopDestination destination,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("destination", destination);
            return "admin/add_top_destination";
        }

        topService.save(destination);
        return "redirect:/admin/home";
    }



    @GetMapping("/admin/top-destination/delete/{id}")
    public String deleteTopDestination(@PathVariable int id) {
        topService.deleteById(id);
        return "redirect:/admin/home";
    }
    
    @GetMapping("/admin/top-destination/edit/{id}")
    public String editTopDestinationForm(  @Valid @PathVariable int id, Model model) {
        TopDestination dest = topService.getById(id);
        model.addAttribute("destination", dest);
        return "admin/edit_top_destination";
    }
    
    
    @PostMapping("/admin/top-destination/edit/{id}")
    public String updateTopDestination(
            @PathVariable int id,
            @Valid @ModelAttribute("destination") TopDestination dest,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            dest.setId(id);
            model.addAttribute("destination", dest);
            return "admin/edit_top_destination"; 
        }

        dest.setId(id);
        topService.save(dest);
        return "redirect:/admin/home";
    }


}
