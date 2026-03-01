package com.example.HikingAdventuresProject.Controller;



import java.util.Collection;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;


import com.example.HikingAdventuresProject.Entity.Booking;
import com.example.HikingAdventuresProject.Entity.TopDestination;
import com.example.HikingAdventuresProject.Entity.Trail;
import com.example.HikingAdventuresProject.Entity.User;
import com.example.HikingAdventuresProject.Repository.BookingRepository;
import com.example.HikingAdventuresProject.Repository.UserRepository;
import com.example.HikingAdventuresProject.Service.CartService;
import com.example.HikingAdventuresProject.Service.TopDestinationService;
import com.example.HikingAdventuresProject.Service.TrailService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
;

@Controller
public class UserController {
	
	 @Autowired private BookingRepository bookingRepository;
    @Autowired private UserRepository repo;
    @Autowired  private TrailService service;
    @Autowired  private CartService cartService;
    @Autowired  private TopDestinationService topService;
   
    
    // ✅ Shared data to views (like cart count if needed)
    @ModelAttribute
    public void commonData(Model model, HttpSession session) {
    	 User currentUser = (User) session.getAttribute("currentUser");
         if (currentUser != null) {
             int cartCount = cartService.getCartItems(currentUser).size();
             model.addAttribute("cartCount", cartCount);
         } else {
             model.addAttribute("cartCount", 0);
         }
     }
   
   

    @GetMapping("/")
    public String showHomePage(Model m) {
    	Collection<Trail> trails = service.getAllTrails(); // Fetching all trails
    	List<TopDestination> topDestinations = topService.getAll(); 
        m.addAttribute("trails", trails); 
        m.addAttribute("topDestinations", topDestinations); // ✅ Add this
        return "index";  // Home page for all users
    }


    @GetMapping("/admin/")
    public String showAdminDashboard(Model m) {
    	Collection<Trail> trails = service.getAllTrails(); // Fetching all trails
	    m.addAttribute("trails", trails); 
        return "admin/index"; // Admin dashboard view
    }

    @GetMapping("/registration")
    public String showRegistrationForm(Model m) {
    	User u=new User();
        m.addAttribute("user", u);
        return "register"; // Template: register.html
    }
    
   

    @PostMapping("/registeruser")
    public String getRegisterData(@ModelAttribute @Valid User user, BindingResult result, Model m) {
        user.setRole("user");

        if (result.hasErrors()) {
            return "register";
        }

        repo.save(user);
        m.addAttribute("msg", "User Registration done Successfully");
        return "login";
    }

    @GetMapping("/login")
    public String showLoginPage(Model m) {
    	User u=new User();
        m.addAttribute("user",u);
        return "login"; // Template: login.html
    }


    @PostMapping("/getlogin")
    public String getUserLogin(@ModelAttribute User user, Model model, HttpSession session) {
        if (user.getUsername() == null || user.getUsername().isEmpty() ||
            user.getPassword() == null || user.getPassword().isEmpty()) {
            return "fail";
        }

        User u = repo.findByUsernameAndPassword(user.getUsername(), user.getPassword());
        if (u == null) return "fail";

        session.setAttribute("currentUser", u);

        if ("admin".equalsIgnoreCase(u.getRole())) {
            return "redirect:/admin/";
        } else if ("user".equalsIgnoreCase(u.getRole())) {
            return "redirect:/";
        }

        return "fail";
    }
    @GetMapping("/trail/{id}")
    public String getTourDetails(@PathVariable int id, Model m) {
    	  Trail trail = service.getTrailById(id);
        m.addAttribute("trail", trail);
        return "trail_detail";
        
    }
    @GetMapping("/my-booking")
    public String viewUserBooking(Model model, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) return "redirect:/login";

        List<Booking> booking = bookingRepository.findByUser(currentUser);
        model.addAttribute("bookings", booking);
        model.addAttribute("cartCount", cartService.getCartItems(currentUser).size());
        return "booking_history"; // your Thymeleaf HTML file
    }

    @GetMapping("/logout")
    public String logout(HttpSession session, Model model) {
        session.invalidate();
        model.addAttribute("message", "You have been logged out successfully");
        return "logout"; // or redirect:/login
    }
    
    @GetMapping("/top-destinations")
    public String showUserTopDestinations(Model model) {
        model.addAttribute("topDestinations", topService.getAll());
        return "index"; // optional detailed page
    }
    @GetMapping("/top-destination/details/{id}")
    public String showTopDestinationDetails(@PathVariable int id, Model model, HttpSession session) {
        TopDestination dest = topService.getById(id);
        model.addAttribute("dest", dest);

        // Show user-specific info like cart
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser != null) {
            model.addAttribute("cartCount", cartService.getCartItems(currentUser).size());
        }

        return "destination_detail";
    }

    @GetMapping("/blog-1")
    public String showBlog1Page() {
        return "blog-1";  // Agar file templates//blog-1.html me hai
    }
    @GetMapping("/blog-2")
    public String showBlog2Page() {
        return "blog-2";  // Agar file templates//blog-2.html me hai
    }
    
    @GetMapping("/blog-3")
    public String showBlo3Page() {
        return "blog-3";  // Agar file templates//blog-3.html me hai
    }
    }


