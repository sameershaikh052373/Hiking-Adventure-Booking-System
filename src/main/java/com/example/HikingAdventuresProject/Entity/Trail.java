package com.example.HikingAdventuresProject.Entity;




import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import jakarta.validation.constraints.Min;


@Entity
public class Trail {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private int id;
    @Column(length = 2048) 
    private String image;
    private String name;
    private String location;
    private String description;
    @Min(value = 1000, message = "Price must be at least ₹1000")
    private double price;
    
	@ManyToOne
	@JoinColumn(name="category_id")
	private Category category;
 
    
	public Trail() {
		super();
	}
	public Trail(int id,String image ,String name,String location,String description ,double price) {
		super();
		this.id = id;
		this.image = image;
		this.name = name;
		this.location=location;
		this.description = description;
		this.price=price;
		  
		
	}

	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getImage() {
		return image;
	}
	public void setImage(String image) {
		this.image = image;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	
	public String getLocation() {
		return location;
	}
	public void setLocation(String location) {
		this.location = location;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	} 
	public double getPrice() {
	    return price;
	}

	public void setPrice(double price) {
	    this.price = price;
	}
}
