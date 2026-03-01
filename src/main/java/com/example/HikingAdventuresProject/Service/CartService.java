package com.example.HikingAdventuresProject.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;


import java.util.List;


import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;

import com.example.HikingAdventuresProject.Entity.Booking;
import com.example.HikingAdventuresProject.Entity.BookingForm;
import com.example.HikingAdventuresProject.Entity.BookingItem;
import com.example.HikingAdventuresProject.Entity.CartItem;
import com.example.HikingAdventuresProject.Entity.TopDestination;
import com.example.HikingAdventuresProject.Entity.Trail;
import com.example.HikingAdventuresProject.Entity.User;
import com.example.HikingAdventuresProject.Repository.BookingItemRepository;
import com.example.HikingAdventuresProject.Repository.BookingRepository;
import com.example.HikingAdventuresProject.Repository.CartItemRepository;
import com.example.HikingAdventuresProject.Entity.BookingFormDTO;
import com.example.HikingAdventuresProject.Entity.PersonDetailDTO;
import com.example.HikingAdventuresProject.Entity.BookingPersonDetails;

import jakarta.transaction.Transactional;



@Service
@SessionScope
public class CartService {
	 
	  @Autowired private CartItemRepository cartItemRepo;
	  @Autowired private TrailService trailService;
    @Autowired
    private BookingRepository bookingRepo;
    
    @Autowired
    private BookingItemRepository bookingItemRepo;
    
    @Autowired
    private CartItemRepository cartItemRepository;
   
    @Autowired  private TopDestinationService topService;
    
    
    public void addToCart(User user, int trailId, int quantity) {
        Trail trail = trailService.getSingleTrail(trailId);
        CartItem item = cartItemRepo.findByUserAndTrail(user, trail).orElse(null);

        if (item != null) {
            item.setQuantity(item.getQuantity() + quantity);
        } else {
            item = new CartItem();
            item.setUser(user);
            item.setTrail(trail);
            item.setQuantity(quantity);
        }

        cartItemRepo.save(item);
    }
    
    public void addTopDestinationToCart(User user, TopDestination dest) {
        CartItem item = new CartItem();
        item.setUser(user);
        item.setTopDestination(dest);
        item.setQuantity(1);
        item.setPrice(dest.getPrice());
        cartItemRepo.save(item);
    }


//    public void addToCart(Trail trail) {
//        Integer trailId = trail.getId();
//        if (cart.containsKey(trailId)) {
//            cart.get(trailId).incrementQuantity();
//        } else {
//            cart.put(trailId, new CartItem(trail));
//        }
//    }
    

    public List<CartItem> getCartItems(User user) {
        return cartItemRepo.findByUser(user);
    }

   /* public double getTotalPrice() {
        return cart.values().stream()
                .mapToDouble(CartItem::getTotalPrice)
                .sum();
    } */

    
    public double getTotalPrice(User user) {
        List<CartItem> items = cartItemRepository.findByUser(user);
        System.out.println("🛒 Cart Items count: " + items.size());
    
        double total = items.stream()
            .mapToDouble(item -> {
                double pricePerUnit = 0.0;
    
                if (item.getTrail() != null) {
                    pricePerUnit = item.getTrail().getPrice();
                } else if (item.getTopDestination() != null) {
                    pricePerUnit = item.getTopDestination().getPrice();
                }
                int people = item.getNumberOfPeople();
                System.out.println("👉 Trail: " + (item.getTrail() != null ? item.getTrail().getName() : "Top Destination")
                                   + " | People: " + people + " | Price per person: ₹" + pricePerUnit);
    
                return pricePerUnit * item.getNumberOfPeople();
            })
            .sum();
    
        // ✅ Remove fractional paise issue
        long roundedTotal = Math.round(total);
        System.out.println("💰 Final total amount calculated (rounded): ₹" + roundedTotal);
    
        return roundedTotal; // always whole number in rupees
    }
    
    public void checkout(User user, BookingForm form) {
        BookingFormDTO dto = new BookingFormDTO();
        List<PersonDetailDTO> persons = new ArrayList<>();
        
        PersonDetailDTO person = new PersonDetailDTO();
        person.setFullName(form.getFullName());
        person.setAddressLine(form.getAddressLine());
        person.setArea(form.getArea());
        person.setCity(form.getCity());
        person.setState(form.getState());
        person.setPinCode(form.getPinCode());
        person.setDate(form.getDate());
        
        persons.add(person);
        dto.setPersonDetails(persons);
    
        checkout(user, dto); // Existing method call
    }
    
    
    public void updateQuantity(User user, int trailId, int quantity) {
        Trail trail = trailService.getSingleTrail(trailId);
        CartItem item = cartItemRepo.findByUserAndTrail(user, trail).orElse(null);
        if (item != null) {
            item.setQuantity(quantity);
            cartItemRepo.save(item);
        }
    }
    @Transactional
    public void removeItem(User user, int trailId) {
    	Trail trail = trailService.getSingleTrail(trailId);
        cartItemRepo.deleteByUserAndTrail(user, trail);
    }

    @Transactional
    public void clearCart(User user) {
        cartItemRepo.deleteByUser(user);
    }

        // 🔽 Checkout logic (equivalent to reference Order Checkout)
    @Transactional
    public void checkout(User user, BookingFormDTO bookingFormDTO) {
        List<CartItem> cartItems = getCartItems(user);
        System.out.println("✅ Checkout Items:");
        for (CartItem item : cartItems) {
            System.out.println("👉 Trail: " + (item.getTrail() != null ? item.getTrail().getName() : "Top Destination"));
            System.out.println("   People: " + item.getNumberOfPeople());
            System.out.println("   Price: ₹" + item.getPrice());
            System.out.println("   Total: ₹" + item.getTotalPrice());
        }
        if (cartItems.isEmpty()) return;

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setBookingDate(LocalDateTime.now());
        // Use the first person's details for the main booking info (for summary)
        PersonDetailDTO firstPerson = bookingFormDTO.getPersonDetails().get(0);
        booking.setFullName(firstPerson.getFullName());
        booking.setAddressLine(firstPerson.getAddressLine());
        booking.setArea(firstPerson.getArea());
        booking.setCity(firstPerson.getCity());
        booking.setState(firstPerson.getState());
        booking.setPinCode(firstPerson.getPinCode());
        booking.setDate(firstPerson.getDate());

        // Save all person details
        List<BookingPersonDetails> personDetails = new ArrayList<>();
        for (PersonDetailDTO dto : bookingFormDTO.getPersonDetails()) {
            BookingPersonDetails pd = new BookingPersonDetails();
            pd.setFullName(dto.getFullName());
            pd.setAddressLine(dto.getAddressLine());
            pd.setArea(dto.getArea());
            pd.setCity(dto.getCity());
            pd.setState(dto.getState());
            pd.setPinCode(dto.getPinCode());
            pd.setDate(dto.getDate());
            pd.setBooking(booking);
            personDetails.add(pd);
        }
        booking.setPersonDetails(personDetails);

        List<BookingItem> bookingItems = new ArrayList<>();
        double total = 0;

        for (CartItem cartItem : cartItems) {
            BookingItem bookingItem = new BookingItem();
            bookingItem.setBooking(booking);
            bookingItem.setQuantity(cartItem.getQuantity());
            bookingItem.setTotalPrice(cartItem.getTotalPrice());

            if (cartItem.getTrail() != null) {
                bookingItem.setTrail(cartItem.getTrail());
                bookingItem.setPrice(cartItem.getTrail().getPrice());
            } else if (cartItem.getTopDestination() != null) {
                bookingItem.setTopDestination(cartItem.getTopDestination());
                bookingItem.setPrice(cartItem.getTopDestination().getPrice());
            } else {
                continue;
            }

            bookingItems.add(bookingItem);
            total += bookingItem.getTotalPrice();
        }

        booking.setItems(bookingItems);
        booking.setTotalAmount(total);

        bookingRepo.save(booking);
        bookingItemRepo.saveAll(bookingItems);
        // BookingPersonDetails will be saved via cascade
        cartItemRepository.deleteAll(cartItems);
    }
    }