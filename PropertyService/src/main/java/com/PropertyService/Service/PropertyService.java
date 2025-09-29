package com.PropertyService.Service;

import com.PropertyService.Dto.APIResponse;
import com.PropertyService.Dto.PropertyDto;
import com.PropertyService.Dto.RoomsDto;
import com.PropertyService.Entity.*;
import com.PropertyService.Repository.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cglib.core.Local;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


@Service
public class PropertyService {

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private AreaRepository areaRepository;

    @Autowired
    private CityRepository cityRepository;

    @Autowired
    private StateRepository stateRepository;

    @Autowired
    private RoomsRepository roomRepository;

    @Autowired
    private S3Service s3Service;

    @Autowired
    private PropertyPhotosRepo propertyPhotosRepo;

    @Autowired
    private RoomAvailabilityRepository availabilityRepository;

    @Autowired
    private EmailSender emailSender;

    public Property addProperty(PropertyDto dto, MultipartFile[] files) {
        Area area = areaRepository.findByName(dto.getArea());
        City city = cityRepository.findByName(dto.getCity());
        State state = stateRepository.findByName(dto.getState());

        Property property = new Property();
        property.setName(dto.getName());
        property.setNumberOfBathrooms(dto.getNumberOfBathrooms());
        property.setNumberOfBeds(dto.getNumberOfBeds());
        property.setNumberOfRooms(dto.getNumberOfRooms());
        property.setNumberOfGuestAllowed(dto.getNumberOfGuestAllowed());
        property.setArea(area);
        property.setCity(city);
        property.setState(state);

        Property savedProperty = propertyRepository.save(property);

        for (RoomsDto roomsDto : dto.getRooms()) {
            Rooms rooms = new Rooms();
            rooms.setProperty(savedProperty);
            rooms.setRoomType(roomsDto.getRoomType());
            rooms.setBasePrice(roomsDto.getBasePrice());
            roomRepository.save(rooms);
        }

        // Upload files to S3
        List<String> fileUrls = s3Service.uploadFiles(files);

        // Optionally store file URLs in database or DTO
        dto.setImageUrls(fileUrls); // Ensure PropertyDto has `List<String> imageUrls;`

        for (String url : fileUrls) { // CAN BE MULTIPLE IMAGES FOR ONE PROPERTY...
            PropertyPhotos propertyPhotos = new PropertyPhotos();
            propertyPhotos.setUrl(url);
            propertyPhotos.setProperty(savedProperty);
            propertyPhotosRepo.save(propertyPhotos); // save the url to db
        }

        emailSender.sendEmail(
                "vidhansahuuu@gmail.com",
                "Property Uploaded",
                "YOUR PROPERTY IS IN VERIFICATION PROCESS"
        );

        return savedProperty;
    }

    public APIResponse getpropertydetails(String name, LocalDate date) {
        List<Property> properties = propertyRepository.searchProperty(name, date);

        APIResponse response = new APIResponse();
        response.setMessage("Search result");
        response.setStatus(200);
        response.setData(properties);

        return response;
    }

    public APIResponse<PropertyDto> findPropertyById(long id) {
        APIResponse<PropertyDto> response = new APIResponse<>();
        PropertyDto dto = new PropertyDto();
        Optional<Property> opProp = propertyRepository.findById(id);

        if (opProp.isPresent()) {
            Property property = opProp.get(); // FIRST GET THE PROPERTY OBJECT
            dto.setArea(property.getArea().getName());
            dto.setCity(property.getCity().getName());
            dto.setState(property.getState().getName());

            List<Rooms> rooms = property.getRooms();
            List<RoomsDto> roomsDto = new ArrayList<>();

            for (Rooms room : rooms) { // NOW EACH OBJECT WILL GO TO THE ROOM OBJECT ONE BY ONE
                RoomsDto roomDto = new RoomsDto();
                BeanUtils.copyProperties(room, roomDto); // COPY ROOM OBJECT INTO ROOM DTO OBJECT
                roomsDto.add(roomDto);                   // NOW ADD TO LIST OF ROOM DTO OBJECT.
            }

            dto.setRooms(roomsDto);
            BeanUtils.copyProperties(property, dto);
            response.setMessage("Matching Record");
            response.setStatus(200);
            response.setData(dto);

            return response;
        }

        return null;
    }

    public List<RoomAvailability> getTotalRoomsAvailable(long id) {
        return availabilityRepository.findByRoomId(id); // HERE WEE WILL FIND AVAILABILITY OF ROOM BY ROOM ID IN ROOM AVAILABILITY ENTITY.
    }

    public Rooms getRoomById(long id) {
        return roomRepository.findById(id).get();
    }
}
