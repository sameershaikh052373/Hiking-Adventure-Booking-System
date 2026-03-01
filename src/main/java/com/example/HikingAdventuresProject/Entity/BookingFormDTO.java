package com.example.HikingAdventuresProject.Entity;

import java.util.List;

public class BookingFormDTO {

    private List<PersonDetailDTO> personDetails;

    public List<PersonDetailDTO> getPersonDetails() {
        return personDetails;
    }

    public void setPersonDetails(List<PersonDetailDTO> personDetails) {
        this.personDetails = personDetails;
    }
}
