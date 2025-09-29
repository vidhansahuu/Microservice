package com.example.bookingService.Controller;

import com.example.bookingService.Entity.BookingDate;
import com.example.bookingService.Entity.Bookings;
import com.example.bookingService.Repository.BookingRepository;
import com.example.bookingService.Repository.BookingsDateRepository;
import com.example.bookingService.client.PaymentClient;
import com.example.bookingService.client.PropertyClient;
import com.example.bookingService.dto.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/booking")
public class BookingController {


    @Autowired
    private PropertyClient propertyClient;
    @Autowired
    private PaymentClient paymentClient;

    Optional<RoomAvailability> availableRoomOptional;

    @Autowired
    private BookingRepository bookingRepository;
    @Autowired
    private BookingsDateRepository bookingDateRepository;

    @PostMapping("/add-to-cart")
    public APIResponse<List<String>> cart(@RequestBody BookingDto bookingDto) {


        APIResponse<List<String>> apiResponse = new APIResponse<>();

        List<String> messages = new ArrayList<>();

        APIResponse<PropertyDto> response = propertyClient.getPropertyById(bookingDto.getPropertyId());

        APIResponse<Rooms> roomType = propertyClient.getRoomType(bookingDto.getRoomId());

        APIResponse<List<RoomAvailability>> totalRoomsAvailable = propertyClient.getTotalRoomsAvailable(bookingDto.getRoomId());

        List<RoomAvailability> availableRooms = totalRoomsAvailable.getData();

        //Logic to check available rooms based on date and count
        for (LocalDate date : bookingDto.getDate()) {
            boolean isAvailable = availableRooms.stream()
                    .anyMatch(ra -> ra.getAvailableDate().equals(date) && ra.getAvailableCount() > 0);  // COUNT OF ROOM SHOULD BE GREATER THAN ZERO TO BOOK ROOM


            System.out.println("Date " + date + " available: " + isAvailable);

            if (!isAvailable) {
                messages.add("Room not available on: " + date);
                apiResponse.setMessage("Sold Out");
                apiResponse.setStatus(500);
                apiResponse.setData(messages);
                return apiResponse;
            }

            availableRoomOptional=  availableRooms.stream()
                    .filter(ra -> ra.getAvailableDate().equals(date) && ra.getAvailableCount() > 0)
                    .findFirst();
             if(availableRoomOptional.isPresent()){

                 Long id =  availableRoomOptional.get().getId();
             }



        }
        //Save it to Booking Table with status pending
        Bookings bookings = new Bookings();
        bookings.setName(bookingDto.getName());
        bookings.setEmail(bookingDto.getEmail());
        bookings.setMobile(bookingDto.getMobile());
        bookings.setPropertyName(response.getData().getName());
        bookings.setStatus("pending");
        bookings.setTotalPrice(roomType.getData().getBasePrice() * bookingDto.getTotalNigths());
        Bookings savedBooking = bookingRepository.save(bookings);

        for (LocalDate date : bookingDto.getDate()) {
            BookingDate bookingDate = new BookingDate();
            bookingDate.setDate(date);      // BOOKING FOR THIS DATE
            bookingDate.setBookings(savedBooking);  // BOOKING SAVED FOR THIS PROPERTY FOREIGN KEY.
            BookingDate saveBookinDate = bookingDateRepository.save(bookingDate);

            if(saveBookinDate!=null){
                propertyClient.updateRoomCount(availableRoomOptional.get().getId(),date);

            }

        }



        return null;
    }

    @PostMapping("/proceed-payment")
    public StripeResponse proceedpayment(@RequestBody ProductRequest productRequest){
       StripeResponse stripeResponse = paymentClient.checkoutProducts(productRequest);
       return stripeResponse;

   }
   @PutMapping("/update-status-booking")
   public  boolean updateBooking(@RequestParam long id) {
       Optional<Bookings> Optional = bookingRepository.findById(id);
       if (Optional.isPresent()) {
           Bookings bookings = Optional.get();
           bookings.setStatus("confirmed");

           Bookings savedBooking = bookingRepository.save(bookings);
            if(savedBooking!=null){
                return  true;
            }

       }

       return false;
   }



}