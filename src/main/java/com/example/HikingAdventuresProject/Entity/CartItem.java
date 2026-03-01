package com.example.HikingAdventuresProject.Entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Entity

@NoArgsConstructor
@AllArgsConstructor

public class CartItem {
	
	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;
	
	 @ManyToOne
	 private TopDestination topDestination; 

	 @ManyToOne
	    private User user;
	
	 @ManyToOne
	 private Trail trail;
	 
	    private int quantity;

	    public CartItem(Trail trail) {
	        this.trail = trail;
	        this.quantity = 1;
	    }

	    public void incrementQuantity() {
	        this.quantity++;
	    }

	    public Trail getTrail() {
	        return trail;
	    }

	    public int getQuantity() {
	        return quantity;
	    }
	    
	    public Long getId() {
			return id;
		}

		public void setId(Long id) {
			this.id = id;
		}

		public User getUser() {
			return user;
		}

		public void setUser(User user) {
			this.user = user;
		}

		public void setTrail(Trail trail) {
			this.trail = trail;
		}

		public void setQuantity(int quantity) {
			this.quantity = quantity;
		}
	    
	    

	    
	    
	    private int numberOfPeople = 1;
	    private double price; 
	    
	
	    public TopDestination getTopDestination() {
	        return topDestination;
	    }

	    public void setTopDestination(TopDestination topDestination) {
	        this.topDestination = topDestination;
	    }

	    public double getPrice() {
	        return price;
	    }

	    public void setPrice(double price) {
	        this.price = price;
	    }

	    public int getNumberOfPeople() {
	        return numberOfPeople;
	    }

	    public void setNumberOfPeople(int numberOfPeople) {
	        this.numberOfPeople = (numberOfPeople > 0) ? numberOfPeople : 1;
	    }

	    public double getTotalPrice() {
	        if (trail != null) {
	            return trail.getPrice() * numberOfPeople;
	        } else if (topDestination != null) {
	            return topDestination.getPrice() * numberOfPeople;
	        } else {
	            return 0;
	        }
	    }


		
	}



