package com.hotel.service;

import com.hotel.dto.OccupancyRequest;
import com.hotel.dto.OccupancyResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class RoomAllocationService {

    private static final double PREMIUM_THRESHOLD = 100.0;

    /**
     * Calculates the optimal room allocation and revenue based on available rooms and potential guests.
     *
     * Algorithm:
     * 1. Separate guests into premium (>= 100) and economy (< 100)
     * 2. Sort both groups in descending order
     * 3. Allocate premium guests to premium rooms (highest payers first)
     * 4. Allocate economy guests to economy rooms (highest payers first)
     * 5. If premium rooms are empty and economy rooms are full, upgrade highest-paying economy guests to premium rooms
     * 6. Calculate total revenue and usage
     *
     * @param request OccupancyRequest containing available rooms and potential guests
     * @return OccupancyResponse with usage and revenue information
     */
    public OccupancyResponse calculateOccupancy(OccupancyRequest request) {
        List<Double> guests = request.getPotentialGuests();
        int premiumRooms = request.getPremiumRooms();
        int economyRooms = request.getEconomyRooms();

        if (guests == null || guests.isEmpty()) {
            return new OccupancyResponse(0, 0, 0, 0);
        }

        // Separate guests into premium and economy
        List<Double> premiumGuests = new ArrayList<>();
        List<Double> economyGuests = new ArrayList<>();

        for (Double guestBid : guests) {
            if (guestBid >= PREMIUM_THRESHOLD) {
                premiumGuests.add(guestBid);
            } else {
                economyGuests.add(guestBid);
            }
        }

        // Sort in descending order (highest payers first)
        premiumGuests.sort(Collections.reverseOrder());
        economyGuests.sort(Collections.reverseOrder());

        int premiumUsage = 0;
        double premiumRevenue = 0;
        int economyUsage = 0;
        double economyRevenue = 0;

        // Allocate premium guests to premium rooms
        for (int i = 0; i < Math.min(premiumGuests.size(), premiumRooms); i++) {
            premiumRevenue += premiumGuests.get(i);
            premiumUsage++;
        }

        // Allocate economy guests to economy rooms
        for (int i = 0; i < Math.min(economyGuests.size(), economyRooms); i++) {
            economyRevenue += economyGuests.get(i);
            economyUsage++;
        }

        // Smart upgrade: If premium rooms are empty and economy rooms are full,
        // upgrade the highest-paying unallocated economy guests to premium rooms
        // (instead of leaving them without a room)
        int remainingPremiumRooms = premiumRooms - premiumUsage;
        int unallocatedEconomyGuests = economyGuests.size() - economyUsage;

        if (remainingPremiumRooms > 0 && economyUsage == economyRooms && unallocatedEconomyGuests > 0) {
            // Find how many economy guests we can upgrade
            int upgradableCount = Math.min(remainingPremiumRooms, unallocatedEconomyGuests);

            // Upgrade the highest-paying unallocated economy guests to premium rooms
            // (they come right after the allocated ones in the sorted list)
            for (int i = 0; i < upgradableCount; i++) {
                Double guestBid = economyGuests.get(economyUsage + i);
                premiumRevenue += guestBid;
                premiumUsage++;
            }
        }

        return new OccupancyResponse(premiumUsage, premiumRevenue, economyUsage, economyRevenue);
    }
}
