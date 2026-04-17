package se.gritacademy.antonsworkshop.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import se.gritacademy.antonsworkshop.model.User;
import se.gritacademy.antonsworkshop.service.BookingService;
import se.gritacademy.antonsworkshop.service.EquipmentService;
import se.gritacademy.antonsworkshop.service.UserService;
import se.gritacademy.antonsworkshop.service.WaitlistService;

import java.security.Principal;
import java.time.LocalDateTime;

@Controller
@RequiredArgsConstructor
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final EquipmentService equipmentService;
    private final WaitlistService waitlistService;
    private final UserService userService;


    @GetMapping("/user")
    public String myBookings(Principal principal, Model model) {

        User user = userService.findByUsername(principal.getName())
                .orElseThrow();

        model.addAttribute("bookings", bookingService.findBookingsForUser(user.getId()));
        model.addAttribute("user", user);

        return "bookings/user-bookings";
    }




    @PostMapping("/create")
    public String createBooking(
            @RequestParam Long equipmentId,
            @RequestParam String start,
            @RequestParam String end,
            Principal principal,
            Model model) {

        User user = userService.findByUsername(principal.getName())
                .orElseThrow();

        LocalDateTime startTime = LocalDateTime.parse(start);
        LocalDateTime endTime = LocalDateTime.parse(end);

        try {
            bookingService.createBooking(user.getId(), equipmentId, startTime, endTime);
            return "redirect:/equipment/" + equipmentId + "?success=true";
        }
        catch (RuntimeException ex) {

            String msg = ex.getMessage();


            // Blockera bokning i dåtid

            if (msg.contains("past") || msg.contains("Invalid booking time")) {
                return returnDetailWithError(model, equipmentId,
                        "Du kan inte boka i dåtid.");
            }


            //Blockera om certifikat saknas

            if (msg.contains("certificate")) {
                return returnDetailWithError(model, equipmentId,
                        "Du saknar certifikatet som krävs för detta verktyg.");
            }

            if (msg.contains("already booked") || msg.contains("equipment-unavailable")) {

                try {
                    waitlistService.addToWaitlist(user.getId(), equipmentId, startTime, endTime);
                    return returnDetailWithError(model, equipmentId,
                            "Verktyget är upptaget – du har lagts i väntelistan.");
                }
                catch (RuntimeException ex2) {
                    return returnDetailWithError(model, equipmentId, ex2.getMessage());
                }
            }


            // Annat fel → visa direkt

            return returnDetailWithError(model, equipmentId, msg);
        }
    }


    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable long id) {
        bookingService.cancelBooking(id);
        return "redirect:/bookings/user";
    }


    @PostMapping("/{id}/complete")
    public String complete(@PathVariable long id) {
        bookingService.completeBooking(id);
        return "redirect:/bookings/user";
    }


    private String returnDetailWithError(Model model, Long equipmentId, String errorMessage) {

        model.addAttribute("error", errorMessage);
        model.addAttribute("equipment", equipmentService.getEquipmentById(equipmentId));
        model.addAttribute("waitlist", waitlistService.getWaitlistForEquipment(equipmentId));

        return "equipment/detail";
    }
}