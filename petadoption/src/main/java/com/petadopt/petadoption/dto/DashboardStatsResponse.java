package com.petadopt.petadoption.dto;

// Admin Dashboard ke boxes ke numbers
public class DashboardStatsResponse {

    private long totalPets;
    private long totalAdoptionRequests;
    private long pendingAdoptionRequests;
    private long totalProducts;
    private long totalProductRequests;
    private long pendingProductRequests;
    private long totalSurrenderRequests;
    private long pendingSurrenderRequests;
    private long totalVaccinationRequests;
    private long pendingVaccinationRequests;

    public DashboardStatsResponse(long totalPets,
                                  long totalAdoptionRequests,
                                  long pendingAdoptionRequests,
                                  long totalProducts,
                                  long totalProductRequests,
                                  long pendingProductRequests,
                                  long totalSurrenderRequests,
                                  long pendingSurrenderRequests,
                                  long totalVaccinationRequests,
                                  long pendingVaccinationRequests) {
        this.totalPets = totalPets;
        this.totalAdoptionRequests = totalAdoptionRequests;
        this.pendingAdoptionRequests = pendingAdoptionRequests;
        this.totalProducts = totalProducts;
        this.totalProductRequests = totalProductRequests;
        this.pendingProductRequests = pendingProductRequests;
        this.totalSurrenderRequests = totalSurrenderRequests;
        this.pendingSurrenderRequests = pendingSurrenderRequests;
        this.totalVaccinationRequests = totalVaccinationRequests;
        this.pendingVaccinationRequests = pendingVaccinationRequests;
    }

    public long getTotalPets() {
        return totalPets;
    }

    public long getTotalAdoptionRequests() {
        return totalAdoptionRequests;
    }

    public long getPendingAdoptionRequests() {
        return pendingAdoptionRequests;
    }

    public long getTotalProducts() {
        return totalProducts;
    }

    public long getTotalProductRequests() {
        return totalProductRequests;
    }

    public long getPendingProductRequests() {
        return pendingProductRequests;
    }

    public long getTotalSurrenderRequests() {
        return totalSurrenderRequests;
    }

    public long getPendingSurrenderRequests() {
        return pendingSurrenderRequests;
    }

    public long getTotalVaccinationRequests() {
        return totalVaccinationRequests;
    }

    public long getPendingVaccinationRequests() {
        return pendingVaccinationRequests;
    }
}