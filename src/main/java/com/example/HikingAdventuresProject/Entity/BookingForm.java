package com.example.HikingAdventuresProject.Entity;


import jakarta.validation.constraints.NotBlank;

public class BookingForm {
	 @NotBlank (message = "Full name is required")
	 private String fullName;

	 @NotBlank(message = "Address is required")
	    private String addressLine;

	    @NotBlank(message = "Area is required")
	    private String area;

	    @NotBlank(message = "City is required")
	    private String city;

	    @NotBlank(message = "State is required")
	    private String state;

	    @NotBlank(message = "Pin Code is required")
	    private String pinCode;

	    
	    private String date;

		public BookingForm() {
			super();
		}


		public BookingForm(String fullName, String addressLine, String area, String city, String state, String pinCode,String date) {
			super();
			this.fullName = fullName;
			this.addressLine = addressLine;
			this.area = area;
			this.city = city;
			this.state = state;
			this.pinCode = pinCode;
			this.date=date;
		}


		public String getFullName() {
			return fullName;
		}


		public void setFullName(String fullName) {
			this.fullName = fullName;
		}


		public String getAddressLine() {
			return addressLine;
		}


		public void setAddressLine(String addressLine) {
			this.addressLine = addressLine;
		}


		public String getArea() {
			return area;
		}


		public void setArea(String area) {
			this.area = area;
		}


		public String getCity() {
			return city;
		}


		public void setCity(String city) {
			this.city = city;
		}


		public String getState() {
			return state;
		}


		public void setState(String state) {
			this.state = state;
		}


		public String getPinCode() {
			return pinCode;
		}


		public void setPinCode(String pinCode) {
			this.pinCode = pinCode;
		}


		public String getDate() {
			return date;
		}


		public void setDate(String date) {
			this.date = date;
		}

	}
