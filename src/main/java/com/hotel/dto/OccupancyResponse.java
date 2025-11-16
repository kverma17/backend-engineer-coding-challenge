package com.hotel.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class OccupancyResponse {
    @JsonProperty("usagePremium")
    private int usagePremium;

    @JsonProperty("revenuePremium")
    private double revenuePremium;

    @JsonProperty("usageEconomy")
    private int usageEconomy;

    @JsonProperty("revenueEconomy")
    private double revenueEconomy;

    public OccupancyResponse() {
    }

    public OccupancyResponse(int usagePremium, double revenuePremium, int usageEconomy, double revenueEconomy) {
        this.usagePremium = usagePremium;
        this.revenuePremium = revenuePremium;
        this.usageEconomy = usageEconomy;
        this.revenueEconomy = revenueEconomy;
    }

    public int getUsagePremium() {
        return usagePremium;
    }

    public void setUsagePremium(int usagePremium) {
        this.usagePremium = usagePremium;
    }

    public double getRevenuePremium() {
        return revenuePremium;
    }

    public void setRevenuePremium(double revenuePremium) {
        this.revenuePremium = revenuePremium;
    }

    public int getUsageEconomy() {
        return usageEconomy;
    }

    public void setUsageEconomy(int usageEconomy) {
        this.usageEconomy = usageEconomy;
    }

    public double getRevenueEconomy() {
        return revenueEconomy;
    }

    public void setRevenueEconomy(double revenueEconomy) {
        this.revenueEconomy = revenueEconomy;
    }
}
