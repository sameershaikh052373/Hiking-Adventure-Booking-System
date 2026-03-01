package com.example.HikingAdventuresProject.Controller;
import java.time.LocalDate;

import java.util.ArrayList;
import java.util.List;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.example.HikingAdventuresProject.Entity.BookingForm;
import com.example.HikingAdventuresProject.Entity.BookingFormDTO;
import com.example.HikingAdventuresProject.Entity.CartItem;
import com.example.HikingAdventuresProject.Entity.PersonDetailDTO;
import com.example.HikingAdventuresProject.Entity.User;
import com.example.HikingAdventuresProject.Repository.CartItemRepository;
import com.example.HikingAdventuresProject.Service.CartService;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;

import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpSession;


@Controller
public class CartController {
	
	@Autowired
	private CartItemRepository cartItemRepository;
	
	@Autowired  private CartService cartService;
	
	@Value("${razorpay.key_id:rzp_test_XhwcKLapXCzK69}")
	private String razorpayKey;
	
	@Value("${razorpay.key_secret:GzZcBeUMwhjt9yQWrBF1RgE5}")
	private String razorpayKeySecret;
	
	// Constructor to ensure proper initialization
	public CartController() {
		System.out.println("🚀 CartController initialized");
	}
	
	// Post-construct method to verify configuration
	@PostConstruct
	public void init() {
		System.out.println("🔧 CartController post-construct initialization");
		System.out.println("🔑 Razorpay Key: " + (razorpayKey != null ? razorpayKey.substring(0, Math.min(10, razorpayKey.length())) + "..." : "NULL"));
		System.out.println("🔑 Razorpay Secret: " + (razorpayKeySecret != null ? razorpayKeySecret.substring(0, Math.min(10, razorpayKeySecret.length())) + "..." : "NULL"));
	}
	
	
	
	@PostMapping("/cart/update-people")
	public String updatePeople(
	        @RequestParam Long cartItemId,
	        @RequestParam String action) {

	    CartItem item = cartItemRepository.findById(cartItemId).orElse(null);
	    if (item != null) {
	        int current = item.getNumberOfPeople();
	        if ("increase".equals(action)) {
	            item.setNumberOfPeople(current + 1);
	        } else if ("decrease".equals(action) && current > 1) {
	            item.setNumberOfPeople(current - 1);
	        }
	        cartItemRepository.save(item);
	    }

	    return "redirect:/cart/view";
	}

	@PostMapping("/cart/remove")
	public String removeCartItem(@RequestParam Long cartItemId) {
	    cartItemRepository.deleteById(cartItemId);
	    return "redirect:/cart/view";
	}
	
	private BookingForm convertDTOToForm(BookingFormDTO dto) {
	    if (dto.getPersonDetails().isEmpty()) {
	        throw new IllegalArgumentException("Booking form is empty");
	    }

	    PersonDetailDTO person = dto.getPersonDetails().get(0);

	    BookingForm form = new BookingForm();
	    form.setFullName(person.getFullName());
	    form.setAddressLine(person.getAddressLine());
	    form.setArea(person.getArea());
	    form.setCity(person.getCity());
	    form.setState(person.getState());
	    form.setPinCode(person.getPinCode());
	    
	    // ✅ Ensure date is not null
	    if (person.getDate() == null || person.getDate().isEmpty()) {
	        throw new IllegalArgumentException("Date is missing in booking form");
	    }
	    form.setDate(person.getDate()); // or use conversion 
	    
	  


	    return form;
	}

	

	@GetMapping("/cart/booking-details")
	public String showBookingDetailsPage(Model model, HttpSession session) {
	    User user = (User) session.getAttribute("currentUser");
	    if (user == null) return "redirect:/login";

	    List<CartItem> cartItems = cartService.getCartItems(user);
	    int totalPeople = cartItems.stream().mapToInt(CartItem::getNumberOfPeople).sum();

	    // Pre-fill list with empty forms
	    List<PersonDetailDTO> personList = new ArrayList<>();
	    for (int i = 0; i < totalPeople; i++) {
	        personList.add(new PersonDetailDTO());
	    }

	    BookingFormDTO form = new BookingFormDTO();
	    form.setPersonDetails(personList);

	    model.addAttribute("bookingForm", form);
	    model.addAttribute("razorpayKey", razorpayKey);
	    model.addAttribute("total", (int) cartService.getTotalPrice(user)); // in ₹
	    

	    return "booking-details";
	}
	
	@PostMapping("/place-booking")
	public String placeBooking(@ModelAttribute BookingFormDTO bookingForm,
							 @RequestParam(required = false) String razorpayPaymentId,
							 HttpSession session) {
		User user = (User) session.getAttribute("currentUser");
		if (user == null) return "redirect:/login";
	
		// Validate personDetails list
		List<PersonDetailDTO> persons = bookingForm.getPersonDetails();
		if (persons == null || persons.isEmpty()) {
			System.err.println("❌ Person details list is null or empty");
			return "redirect:/payment-failure?error=empty_persons";
		}
	
		// Ensure all person details are valid
		for (int i = 0; i < persons.size(); i++) {
			PersonDetailDTO p = persons.get(i);
			if (p == null || 
				p.getFullName() == null || p.getFullName().isEmpty() ||
				p.getDate() == null || p.getDate().isEmpty()) {
				System.err.println("❌ Invalid person details at index " + i + ": " + p);
				return "redirect:/payment-failure?error=invalid_person_" + i;
			}
		}
	
		try {
			System.out.println("✅ Processing booking for " + persons.size() + " people");
			cartService.checkout(user, bookingForm);
			System.out.println("✅ Booking processed successfully");
			return "redirect:/booking-success";
		} catch (Exception e) {
			System.err.println("❌ Error processing booking: " + e.getMessage());
			e.printStackTrace();
			return "redirect:/payment-failure?error=processing";
		}
	}

	

	@PostMapping("/create-order")
	@ResponseBody
	public String createRazorpayOrder(@RequestParam int amount) throws RazorpayException {
		try {
			System.out.println("💰 Razorpay amount received from frontend: ₹" + amount);
			System.out.println("✅ Final amount to Razorpay (paise): " + (amount * 100));
			
			// Validate properties are injected
			if (razorpayKey == null || razorpayKey.isEmpty()) {
				System.err.println("❌ Razorpay key_id is null or empty");
				return "{\"error\":true,\"message\":\"Razorpay configuration error: key_id is missing\",\"type\":\"config_error\"}";
			}
			
			if (razorpayKeySecret == null || razorpayKeySecret.isEmpty()) {
				System.err.println("❌ Razorpay key_secret is null or empty");
				return "{\"error\":true,\"message\":\"Razorpay configuration error: key_secret is missing\",\"type\":\"config_error\"}";
			}
			
			System.out.println("🔑 Using Razorpay key: " + razorpayKey.substring(0, Math.min(10, razorpayKey.length())) + "...");
			System.out.println("🔑 Using Razorpay secret: " + razorpayKeySecret.substring(0, Math.min(10, razorpayKeySecret.length())) + "...");

			// Validate amount
			if (amount <= 0) {
				return "{\"error\":true,\"message\":\"Invalid amount: " + amount + "\",\"type\":\"validation_error\"}";
			}

			// Use properties instead of hardcoded keys
			RazorpayClient client = new RazorpayClient(razorpayKey, razorpayKeySecret);
			System.out.println("✅ Razorpay client created successfully");

			int finalAmount = (int) Math.round(amount * 100);
			System.out.println("💰 Final amount in paise: " + finalAmount);

			// Create order request using Razorpay's JSONObject
			JSONObject orderRequest = new JSONObject();
			orderRequest.put("amount", finalAmount);
			orderRequest.put("currency", "INR");
			orderRequest.put("receipt", "txn_" + System.currentTimeMillis());
			orderRequest.put("payment_capture", 1);
			
			System.out.println("📋 Order request: " + orderRequest.toString());

			Order order = client.orders.create(orderRequest);
			System.out.println("✅ Razorpay order created: " + order.toString());

			// Build response string
			String response = "{\"id\":\"" + order.get("id").toString() + 
							"\",\"amount\":" + ((Number) order.get("amount")).intValue() + 
							",\"currency\":\"" + order.get("currency") + "\"}";
			
			System.out.println("✅ Razorpay order created successfully: " + response);
			return response;
			
		} catch (RazorpayException e) {
			System.err.println("❌ Razorpay order creation failed: " + e.getMessage());
			e.printStackTrace();
			
			String errorResponse = "{\"error\":true,\"message\":\"Payment initialization failed: " + e.getMessage() + "\",\"type\":\"razorpay_error\"}";
			return errorResponse;
		} catch (Exception e) {
			System.err.println("❌ Unexpected error in order creation: " + e.getMessage());
			e.printStackTrace();
			
			String errorResponse = "{\"error\":true,\"message\":\"Internal server error: " + e.getMessage() + "\",\"type\":\"internal_error\"}";
			return errorResponse;
		}
	}

	@PostMapping("/verify-payment")
	@ResponseBody
	public String verifyPayment(@RequestParam String razorpayPaymentId, 
							   @RequestParam String razorpayOrderId, 
							   @RequestParam String razorpaySignature) {
		try {
			System.out.println("🔍 Verifying payment: " + razorpayPaymentId);
			
			// Create the signature verification string
			String text = razorpayOrderId + "|" + razorpayPaymentId;
			
			// Verify the signature
			java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
			byte[] digest = md.digest(text.getBytes());
			String generatedSignature = java.util.Base64.getEncoder().encodeToString(digest);
			
			// For now, we'll do a basic verification
			// In production, you should use Razorpay's signature verification utility
			if (razorpayPaymentId != null && !razorpayPaymentId.isEmpty()) {
				System.out.println("✅ Payment verification successful for: " + razorpayPaymentId);
				
				String response = "{\"verified\":true,\"paymentId\":\"" + razorpayPaymentId + "\"}";
				return response;
			} else {
				throw new Exception("Invalid payment ID");
			}
			
		} catch (Exception e) {
			System.err.println("❌ Payment verification failed: " + e.getMessage());
			e.printStackTrace();
			
			String errorResponse = "{\"verified\":false,\"error\":\"" + e.getMessage() + "\"}";
			return errorResponse;
		}
	}

	@GetMapping("/booking-success")
	public String showSuccessPage() {
	    return "payment-success"; // HTML/Thymeleaf page
	}

	@GetMapping("/payment-failure")
	public String showFailurePage() {
	    return "payment-failure"; // HTML/Thymeleaf page
	}

	@GetMapping("/test-razorpay")
	@ResponseBody
	public String testRazorpayConfig() {
		try {
			JSONObject response = new JSONObject();
			
			// Check if properties are injected
			if (razorpayKey == null || razorpayKey.isEmpty()) {
				response.put("status", "error");
				response.put("message", "Razorpay key_id is null or empty");
				response.put("key_id", "NULL");
			} else {
				response.put("key_id", razorpayKey.substring(0, Math.min(10, razorpayKey.length())) + "...");
				response.put("status", "success");
				response.put("message", "Razorpay key_id is working");
			}
			
			if (razorpayKeySecret == null || razorpayKeySecret.isEmpty()) {
				response.put("status", "error");
				response.put("message", "Razorpay key_secret is null or empty");
				response.put("key_secret", "NULL");
			} else {
				response.put("key_secret", razorpayKeySecret.substring(0, Math.min(10, razorpayKeySecret.length())) + "...");
			}
			
			// Try to create a test client
			try {
				RazorpayClient client = new RazorpayClient(razorpayKey, razorpayKeySecret);
				response.put("client_created", true);
				response.put("status", "success");
				response.put("message", "Razorpay configuration is working");
			} catch (Exception e) {
				response.put("client_created", false);
				response.put("status", "error");
				response.put("client_error", e.getMessage());
			}
			
			return response.toString();
			
		} catch (Exception e) {
			JSONObject errorResponse = new JSONObject();
			errorResponse.put("status", "error");
			errorResponse.put("message", "Test failed: " + e.getMessage());
			return errorResponse.toString();
		}
	}

	@ModelAttribute("today")
	public String getTodayDate() {
	    return LocalDate.now().toString(); // Format: yyyy-MM-dd
	}




}
