package com.PropertyService.Controller;

import com.PropertyService.Dto.APIResponse;
import com.PropertyService.Dto.PropertyDto;
import com.PropertyService.Entity.Property;
import com.PropertyService.Entity.RoomAvailability;
import com.PropertyService.Entity.Rooms;
import com.PropertyService.Repository.RoomAvailabilityRepository;
import com.PropertyService.Service.PropertyService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/property")
public class PropertyController {

    @Autowired
    private PropertyService propertyService;

    @Autowired
    private RoomAvailabilityRepository roomAvailabilityRepository;

    @PostMapping(
            value = "/add-property",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,  // Ensures the endpoint accepts multipart/form-data
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<APIResponse> addProperty(
            @RequestParam("property") String propertyJson,  // Use RequestParam to get the property as a raw JSON string
            @RequestParam("files") MultipartFile[] files) {  // Use RequestParam to handle files

        // Parse the property JSON into PropertyDto
        ObjectMapper objectMapper = new ObjectMapper();
        PropertyDto dto = null;

        try {
            dto = objectMapper.readValue(propertyJson, PropertyDto.class);  // Convert JSON string to PropertyDto
        } catch (JsonProcessingException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);  // Handle bad JSON
        }

        // Process the property and files
        Property property = propertyService.addProperty(dto, files);

        // Create response object
        APIResponse<Property> response = new APIResponse<>();
        response.setMessage("Property added");
        response.setStatus(201);
        response.setData(property);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // THOSE METHODS INTERACTING WITH FEIGN CLIENT FROM OTHER SERVICE CAN NOT INTERACT WITH RESPONSE ENTITY
    // CLASS THATS IS WHY NORMAL RESPONSE IS RETURNED..
    @GetMapping("/search-property")
    public APIResponse getpropertydetails(
            @RequestParam String name,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        // is used to receive a date parameter from the HTTP request in a specific ISO format (like 2025-07-26) and convert it into a LocalDate object automatically.

        APIResponse response = propertyService.getpropertydetails(name, date);
        return response;
    }

    @GetMapping("/property-id")
    public APIResponse<PropertyDto> getPropertyById(@RequestParam long id) {
        APIResponse<PropertyDto> response = propertyService.findPropertyById(id);
        return response;
    }

    @GetMapping("/room-available-room-id")
    public APIResponse<List<RoomAvailability>> getTotalRoomsAvailable(@RequestParam long id) {
        List<RoomAvailability> totalRooms = propertyService.getTotalRoomsAvailable(id);

        APIResponse<List<RoomAvailability>> response = new APIResponse<>();
        response.setMessage("Total rooms");
        response.setStatus(200);
        response.setData(totalRooms);

        return response;
    }

    @GetMapping("/room-id")
    public APIResponse<Rooms> getRoomType(@RequestParam long id) {
        Rooms room = propertyService.getRoomById(id);

        APIResponse<Rooms> response = new APIResponse<>();
        response.setMessage("Total rooms");
        response.setStatus(200);
        response.setData(room);

        return response;
    }

    @PutMapping("/updateRoomCount")
    public APIResponse<Boolean> updateRoomCount(@RequestParam long id, @RequestParam LocalDate date) {
        RoomAvailability roomAvailable = roomAvailabilityRepository.getRooms(id, date);
        int availableCount = roomAvailable.getAvailableCount();

        if(availableCount>0) {

            roomAvailable.setAvailableCount(availableCount - 1);
            roomAvailabilityRepository.save(roomAvailable);


            APIResponse<Boolean> response = new APIResponse<>();
            response.setMessage("Room count updated");
            response.setStatus(200);
            response.setData(true);

            return response;
        }else{

            APIResponse<Boolean> response = new APIResponse<>();
            response.setMessage("No Availability");
            response.setStatus(500);
            response.setData(false);
            return response;

        }
    }
}
