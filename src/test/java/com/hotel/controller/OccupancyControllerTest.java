package com.hotel.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotel.dto.OccupancyRequest;
import com.hotel.dto.OccupancyResponse;
import com.hotel.service.RoomAllocationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WebMvcTest(OccupancyController.class)
class OccupancyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RoomAllocationService roomAllocationService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testOccupancyEndpoint() throws Exception {
        OccupancyRequest request = new OccupancyRequest(
            7,
            5,
            Arrays.asList(23.0, 45.0, 155.0, 374.0, 22.0, 99.99, 100.0, 101.0, 115.0, 209.0)
        );

        OccupancyResponse mockResponse = new OccupancyResponse(6, 1054.0, 4, 189.99);
        when(roomAllocationService.calculateOccupancy(any(OccupancyRequest.class)))
            .thenReturn(mockResponse);

        mockMvc.perform(post("/occupancy")
            .contentType("application/json")
            .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.usagePremium").value(6))
            .andExpect(jsonPath("$.revenuePremium").value(1054.0))
            .andExpect(jsonPath("$.usageEconomy").value(4))
            .andExpect(jsonPath("$.revenueEconomy").value(189.99));
    }

    @Test
    void testOccupancyEndpointWithValidInput() throws Exception {
        OccupancyRequest request = new OccupancyRequest(
            3,
            3,
            Arrays.asList(23.0, 45.0, 155.0, 374.0, 22.0, 99.99, 100.0, 101.0, 115.0, 209.0)
        );

        OccupancyResponse mockResponse = new OccupancyResponse(3, 738.0, 3, 167.99);
        when(roomAllocationService.calculateOccupancy(any(OccupancyRequest.class)))
            .thenReturn(mockResponse);

        mockMvc.perform(post("/occupancy")
            .contentType("application/json")
            .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.usagePremium").isNumber())
            .andExpect(jsonPath("$.revenuePremium").isNumber())
            .andExpect(jsonPath("$.usageEconomy").isNumber())
            .andExpect(jsonPath("$.revenueEconomy").isNumber());
    }
}
