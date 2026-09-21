package com.springboot.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CurrentUser {

    private Long userId;
    private Long employeeId;
    private Long organizationId;
    private Long branchId;
    private Long userTypeId;
    private String emailId;
}
