package com.hotel.controller;

import com.hotel.dto.OccupancyRequest;
import com.hotel.dto.OccupancyResponse;
import com.hotel.service.RoomAllocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OccupancyController {

    @Autowired
    private RoomAllocationService roomAllocationService;

    /**
     * POST endpoint for room occupancy calculation.
     * 
     * @param request OccupancyRequest containing available rooms and potential guests
     * @return OccupancyResponse with usage and revenue information
     */
    @PostMapping("/occupancy")
    public ResponseEntity<OccupancyResponse> calculateOccupancy(@RequestBody OccupancyRequest request) {
        OccupancyResponse response = roomAllocationService.calculateOccupancy(request);
        return ResponseEntity.ok(response);
    }
}
