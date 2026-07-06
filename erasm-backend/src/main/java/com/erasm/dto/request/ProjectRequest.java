package com.erasm.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProjectRequest {

    @NotBlank
    private String projectName;

    @NotBlank
    private String clientName;

    private LocalDate startDate;
    private LocalDate endDate;
    private String technologyStack;
    private BigDecimal budget;
}
