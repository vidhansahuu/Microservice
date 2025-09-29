package com.example.bookingService.client;

import java.time.LocalDate;
import java.util.List;

import com.example.bookingService.dto.APIResponse;
import com.example.bookingService.dto.PropertyDto;
import com.example.bookingService.dto.RoomAvailability;
import com.example.bookingService.dto.Rooms;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Service
@FeignClient(name = "PROPERTYSERVICE")    // FEIGN CLIENT WILL EXECUTE PROPERTY SERVICE
public interface PropertyClient {
// DTOS ARE REQUIRED RO CAPTURE THE DATA RETURNED FROM OTHER SERVICE WITH HELP OF FEIGN CLIENT.
    @GetMapping("/api/v1/property/property-id")   // MAPPING SHOULD  BE SIMILAR AS OF PROPERTY SERVICE IN OTHER SERVICE.
    public APIResponse<PropertyDto> getPropertyById(@RequestParam long id);

    @GetMapping("/api/v1/property/room-available-room-id")
    public APIResponse<List<RoomAvailability>> getTotalRoomsAvailable(@RequestParam long id);   // IF WE USE FEIGN CLIENT IT CAN NOT CONSUME RESPONSE ENTITY


    @GetMapping("/api/v1/property/room-id")
    public APIResponse<Rooms> getRoomType(@RequestParam long id);


    @PutMapping("/api/v1/property/updateRoomCount")
    public APIResponse<Boolean> updateRoomCount(@RequestParam long id, @RequestParam LocalDate date);

}