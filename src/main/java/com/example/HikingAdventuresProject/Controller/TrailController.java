package com.example.HikingAdventuresProject.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.example.HikingAdventuresProject.Entity.BookingForm;

import com.example.HikingAdventuresProject.Entity.Category;
import com.example.HikingAdventuresProject.Entity.TopDestination;
import com.example.HikingAdventuresProject.Entity.Trail;
import com.example.HikingAdventuresProject.Entity.User;
import com.example.HikingAdventuresProject.Repository.CategoryRepository;
import com.example.HikingAdventuresProject.Repository.TrailRepository;
import com.example.HikingAdventuresProject.Repository.UserRepository;
import com.example.HikingAdventuresProject.Service.CartService;
import com.example.HikingAdventuresProject.Service.TopDestinationService;
import com.example.HikingAdventuresProject.Service.TrailService;

import jakarta.servlet.http.HttpSession;

@Controller
public class TrailController {

    @Autowired private TrailService service;
    @Autowired private TrailRepository trailRepo;
    @Autowired private CartService cartService;
    @Autowired private CategoryRepository categoryRepository;
    @Autowired private UserRepository userRepository;
    @Autowired  private TopDestinationService topService;
    
    
    @ModelAttribute
    public void commonData(Model model, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser != null) {
            int cartCount = cartService.getCartItems(currentUser).size();
            model.addAttribute("cartCount", cartCount);
        } else {
            model.addAttribute("cartCount", 0); // Prevent null in navbar
        }
    }
//    
  

    @GetMapping("/sort")
    public String viewHomePage(Model model,
                               @RequestParam(value = "keyword", required = false) String keyword,
                               @RequestParam(value = "sort", required = false) String sort) {
        List<Trail> trails = service.getFilteredAndSortedTrails(keyword, sort);
        model.addAttribute("trails", trails);
        model.addAttribute("keyword", keyword);
        model.addAttribute("sort", sort);
        
        // ✅ Corrected method name
        model.addAttribute("topDestinations", topService.getAll());

        return "index";
    }

    

    
    
 
    @PostMapping("/add-to-cart/{id}")
    public String addToCart(@PathVariable Integer id, HttpSession session) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null) {
            return "redirect:/login";
        }

        cartService.addToCart(user, id, 1); 
        return "redirect:/cart/view";
    }

   

   
    @GetMapping("/cart/view")
    public String viewCart(Model model, HttpSession session) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("cartItems", cartService.getCartItems(user));
        model.addAttribute("total", cartService.getTotalPrice(user));
        model.addAttribute("bookingForm", new BookingForm());
        return "cart";
    }

 
    @PostMapping("/cart/clear")
    public String clearCart(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser != null) 
        
            cartService.clearCart(currentUser);
            model.addAttribute("cartCount", 0);
        return "redirect:/cart/view";
    }
    
    @GetMapping("/trails-by-category")
    public String trailsByCategory(Model model) {
        List<Category> categories = categoryRepository.findAll();
        model.addAttribute("categories", categories);
        return "trails_by_category";
    }


    @GetMapping("/category/{id}")
    public String getTrailsByCategoryId(@PathVariable int id, Model model) {
        Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Invalid category Id: " + id));
        List<Trail> trails = category.getTrails();

        model.addAttribute("trails", trails);
        model.addAttribute("categoryName", category.getName());
        return "category_trails";
    }
    
    @PostMapping("/cart/add-destination/{id}")
    public String addTopDestinationToCart(@PathVariable int id, HttpSession session) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null) return "redirect:/login";

        TopDestination dest = topService.getById(id);
        cartService.addTopDestinationToCart(user, dest);
        return "redirect:/cart/view";
    }


  
    @GetMapping("/trail/search")
    public String searchTrails(@RequestParam("keyword") String keyword, Model model) {
        model.addAttribute("trails", service.searchTrails(keyword));
        model.addAttribute("keyword", keyword);
        return "index";
    }
}
