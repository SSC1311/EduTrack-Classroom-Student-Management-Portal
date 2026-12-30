package com.marvellous.MarvellousFullStackPortal.Entity;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDate;

@Document(collection = "StudentDetails")
public class Student {
    @Id private String id;
    @NotBlank private String name;
    @NotBlank @Pattern(regexp = "^[0-9+() -]{7,20}$", message = "must be a valid phone number") private String contact;
    @Email private String email;
    @NotNull private LocalDate enrollmentDate;
    @NotBlank private String batchId;

    public String getId(){return id;} public void setId(String id){this.id=id;}
    public String getName(){return name;} public void setName(String name){this.name=name;}
    public String getContact(){return contact;} public void setContact(String contact){this.contact=contact;}
    public String getEmail(){return email;} public void setEmail(String email){this.email=email;}
    public LocalDate getEnrollmentDate(){return enrollmentDate;} public void setEnrollmentDate(LocalDate enrollmentDate){this.enrollmentDate=enrollmentDate;}
    public String getBatchId(){return batchId;} public void setBatchId(String batchId){this.batchId=batchId;}
}
