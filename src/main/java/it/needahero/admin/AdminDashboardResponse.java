package it.needahero.admin;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class AdminDashboardResponse {
    private long totalUsers;
    private long totalHeroes;
    private long totalCustomers;
    private long totalJobs;
    private long openJobs;
    private long inProgressJobs;
    private long completedJobs;
    private long totalPayments;
    private BigDecimal totalRevenue;
    private BigDecimal totalPlatformFees;
}
