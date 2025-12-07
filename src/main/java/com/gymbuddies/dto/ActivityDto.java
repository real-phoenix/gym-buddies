package com.gymbuddies.dto;
import lombok.Data;
@Data
public class ActivityDto {
    private Long machineId;
    private int setsCount;
    private int repsCount;
    private double weight;
    private String notes;
}
