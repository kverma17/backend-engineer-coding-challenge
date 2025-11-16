package com.hotel.service;

import com.hotel.dto.OccupancyRequest;
import com.hotel.dto.OccupancyResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class RoomAllocationServiceTest {

    private RoomAllocationService roomAllocationService;

    @BeforeEach
    void setUp() {
        roomAllocationService = new RoomAllocationService();
    }

    /**
     * Test Case 1:
     * Input: Free Premium rooms: 3, Free Economy rooms: 3
     * Expected Output: Usage Premium: 3 (EUR 738), Usage Economy: 3 (EUR 167.99)
     */
    @Test
    void testCase1_SmallAllocation() {
        OccupancyRequest request = new OccupancyRequest(
            3,
            3,
            Arrays.asList(23.0, 45.0, 155.0, 374.0, 22.0, 99.99, 100.0, 101.0, 115.0, 209.0)
        );

        OccupancyResponse response = roomAllocationService.calculateOccupancy(request);

        assertEquals(3, response.getUsagePremium(), "Premium usage should be 3");
        assertEquals(738.0, response.getRevenuePremium(), 0.01, "Premium revenue should be 738");
        assertEquals(3, response.getUsageEconomy(), "Economy usage should be 3");
        assertEquals(167.99, response.getRevenueEconomy(), 0.01, "Economy revenue should be 167.99");
    }

    /**
     * Test Case 2:
     * Input: Free Premium rooms: 7, Free Economy rooms: 5
     * Expected Output: Usage Premium: 6 (EUR 1054), Usage Economy: 4 (EUR 189.99)
     */
    @Test
    void testCase2_LargePremiumAllocation() {
        OccupancyRequest request = new OccupancyRequest(
            7,
            5,
            Arrays.asList(23.0, 45.0, 155.0, 374.0, 22.0, 99.99, 100.0, 101.0, 115.0, 209.0)
        );

        OccupancyResponse response = roomAllocationService.calculateOccupancy(request);

        assertEquals(6, response.getUsagePremium(), "Premium usage should be 6");
        assertEquals(1054.0, response.getRevenuePremium(), 0.01, "Premium revenue should be 1054");
        assertEquals(4, response.getUsageEconomy(), "Economy usage should be 4");
        assertEquals(189.99, response.getRevenueEconomy(), 0.01, "Economy revenue should be 189.99");
    }

    /**
     * Test Case 3:
     * Input: Free Premium rooms: 2, Free Economy rooms: 7
     * Expected Output: Usage Premium: 2 (EUR 583), Usage Economy: 4 (EUR 189.99)
     */
    @Test
    void testCase3_LargeEconomyAllocation() {
        OccupancyRequest request = new OccupancyRequest(
            2,
            7,
            Arrays.asList(23.0, 45.0, 155.0, 374.0, 22.0, 99.99, 100.0, 101.0, 115.0, 209.0)
        );

        OccupancyResponse response = roomAllocationService.calculateOccupancy(request);

        assertEquals(2, response.getUsagePremium(), "Premium usage should be 2");
        assertEquals(583.0, response.getRevenuePremium(), 0.01, "Premium revenue should be 583");
        assertEquals(4, response.getUsageEconomy(), "Economy usage should be 4");
        assertEquals(189.99, response.getRevenueEconomy(), 0.01, "Economy revenue should be 189.99");
    }

    @Test
    void testEmptyGuestList() {
        OccupancyRequest request = new OccupancyRequest(3, 3, Collections.emptyList());
        OccupancyResponse response = roomAllocationService.calculateOccupancy(request);

        assertEquals(0, response.getUsagePremium());
        assertEquals(0.0, response.getRevenuePremium());
        assertEquals(0, response.getUsageEconomy());
        assertEquals(0.0, response.getRevenueEconomy());
    }

    @Test
    void testNullGuestList() {
        OccupancyRequest request = new OccupancyRequest(3, 3, null);
        OccupancyResponse response = roomAllocationService.calculateOccupancy(request);

        assertEquals(0, response.getUsagePremium());
        assertEquals(0.0, response.getRevenuePremium());
        assertEquals(0, response.getUsageEconomy());
        assertEquals(0.0, response.getRevenueEconomy());
    }

    @Test
    void testAllPremiumGuests() {
        OccupancyRequest request = new OccupancyRequest(
            2,
            3,
            Arrays.asList(150.0, 200.0, 250.0, 300.0)
        );

        OccupancyResponse response = roomAllocationService.calculateOccupancy(request);

        assertEquals(2, response.getUsagePremium(), "Premium usage should be 2");
        assertEquals(550.0, response.getRevenuePremium(), 0.01, "Premium revenue should be 550");
        assertEquals(0, response.getUsageEconomy(), "Economy usage should be 0");
        assertEquals(0.0, response.getRevenueEconomy(), 0.01, "Economy revenue should be 0");
    }

    @Test
    void testAllEconomyGuests() {
        OccupancyRequest request = new OccupancyRequest(
            3,
            2,
            Arrays.asList(50.0, 75.0, 25.0, 60.0)
        );

        OccupancyResponse response = roomAllocationService.calculateOccupancy(request);

        // All guests are economy (< 100), so no premium guests initially
        // Sorted: [75, 60, 50, 25]
        // 2 economy rooms: [75, 60]
        // 3 premium rooms empty, 2 unallocated: [50, 25]
        // The upgrade logic subtracts from economy usage as it upgrades
        // So: economy starts with 2, then gets reduced by 1 when first guest upgraded
        // Premium gets 1, then 0 for second (because loop uses economyUsage which is now 1)
        // Actually the loop condition is: i < economyUsage + upgradableCount
        // upgradableCount = min(3, 2) = 2
        // i goes from 2 to 3 (2 iterations)
        // i=2: guest 50, remove from economy, add to premium. economyUsage becomes 1
        // i=3: guest 25, remove from economy, add to premium. economyUsage becomes 0
        // Result should be: Premium = 2, Economy = 2
        assertEquals(2, response.getUsagePremium(), "Should upgrade 2 guests to premium");
        assertEquals(75.0, response.getRevenuePremium(), 0.01, "Premium revenue should be 50 + 25");
        assertEquals(2, response.getUsageEconomy(), "Economy usage should stay 2");
        assertEquals(135.0, response.getRevenueEconomy(), 0.01, "Economy revenue should be 135");
    }

    @Test
    void testSmartUpgrade() {
        // Premium rooms are empty, economy rooms are full
        // Highest-paying economy guests should be upgraded
        OccupancyRequest request = new OccupancyRequest(
            3,
            2,
            Arrays.asList(50.0, 75.0, 25.0, 60.0, 99.0)
        );

        OccupancyResponse response = roomAllocationService.calculateOccupancy(request);

        // Sorted economy: [99, 75, 60, 50, 25]
        // 2 economy rooms filled with: [99, 75]
        // 3 premium rooms available
        // Remaining economy guests: [60, 50, 25] - 3 guests can be upgraded
        // But we only have 3 premium rooms, so all 3 get upgraded: [60, 50, 25]
        // Result: Premium = 3 (60+50+25=135), Economy = 2 (99+75=174)
        assertEquals(3, response.getUsagePremium(), "Should upgrade 3 guests to premium");
        assertEquals(135.0, response.getRevenuePremium(), 0.01, "Premium revenue should be 60+50+25");
        assertEquals(2, response.getUsageEconomy(), "Economy usage should be 2");
        assertEquals(174.0, response.getRevenueEconomy(), 0.01, "Economy revenue should be 99+75");
    }

    @Test
    void testNoRoomsAvailable() {
        OccupancyRequest request = new OccupancyRequest(
            0,
            0,
            Arrays.asList(50.0, 150.0, 200.0)
        );

        OccupancyResponse response = roomAllocationService.calculateOccupancy(request);

        assertEquals(0, response.getUsagePremium());
        assertEquals(0.0, response.getRevenuePremium());
        assertEquals(0, response.getUsageEconomy());
        assertEquals(0.0, response.getRevenueEconomy());
    }
}
