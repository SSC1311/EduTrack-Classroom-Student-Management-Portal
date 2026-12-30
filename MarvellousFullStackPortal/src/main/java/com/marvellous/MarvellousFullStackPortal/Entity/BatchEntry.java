package com.marvellous.MarvellousFullStackPortal.Entity;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "BatchDetails")
public class BatchEntry {
    @Id private String id;
    @NotBlank private String name;
    @Min(0) private int fees;
    @NotBlank private String schedule;
    @NotBlank private String duration;
    @NotBlank private String trainer;

    public String getId(){return id;} public void setId(String id){this.id=id;}
    public String getName(){return name;} public void setName(String name){this.name=name;}
    public int getFees(){return fees;} public void setFees(int fees){this.fees=fees;}
    public String getSchedule(){return schedule;} public void setSchedule(String schedule){this.schedule=schedule;}
    public String getDuration(){return duration;} public void setDuration(String duration){this.duration=duration;}
    public String getTrainer(){return trainer;} public void setTrainer(String trainer){this.trainer=trainer;}
}
