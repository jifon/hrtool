package com.example.hrtool.dto;


import com.example.hrtool.model.enums.*;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class EmployeeProfileDto {
    private Long id;
    private String firstName;
    private String lastName;
    private String gender;
    private String birthDate;
    private String residence;
    private String phonePrivate;
    private String degree;
    private String status;
    private String subStatus;
    private Long departmentId;
    private Long locationId;
    private Long createdById;
    private Long positionId;
    private List<Long> certificationIds;
}
