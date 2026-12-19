
package com.sample.foodbridge.dto;

public class DashboardResponse {

    private long totalUsers;
    private long totalOrganizations;

    private long totalDonations;
    private long availableDonations;

    private long totalReservations;
    private long confirmedReservations;
    private long pendingReservations;

    private long totalPickups;
    private long assignedPickups;
    private long completedPickups;

    public long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public long getTotalOrganizations() {
        return totalOrganizations;
    }

    public void setTotalOrganizations(long totalOrganizations) {
        this.totalOrganizations = totalOrganizations;
    }

    public long getTotalDonations() {
        return totalDonations;
    }

    public void setTotalDonations(long totalDonations) {
        this.totalDonations = totalDonations;
    }

    public long getAvailableDonations() {
        return availableDonations;
    }

    public void setAvailableDonations(long availableDonations) {
        this.availableDonations = availableDonations;
    }

    public long getTotalReservations() {
        return totalReservations;
    }

    public void setTotalReservations(long totalReservations) {
        this.totalReservations = totalReservations;
    }

    public long getConfirmedReservations() {
        return confirmedReservations;
    }

    public void setConfirmedReservations(long confirmedReservations) {
        this.confirmedReservations = confirmedReservations;
    }

    public long getPendingReservations() {
        return pendingReservations;
    }

    public void setPendingReservations(long pendingReservations) {
        this.pendingReservations = pendingReservations;
    }

    public long getTotalPickups() {
        return totalPickups;
    }

    public void setTotalPickups(long totalPickups) {
        this.totalPickups = totalPickups;
    }

    public long getAssignedPickups() {
        return assignedPickups;
    }

    public void setAssignedPickups(long assignedPickups) {
        this.assignedPickups = assignedPickups;
    }

    public long getCompletedPickups() {
        return completedPickups;
    }

    public void setCompletedPickups(long completedPickups) {
        this.completedPickups = completedPickups;
    }
}
