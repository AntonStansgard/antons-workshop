package se.gritacademy.antonsworkshop.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import se.gritacademy.antonsworkshop.model.Waitlist;
import se.gritacademy.antonsworkshop.service.EquipmentService;
import se.gritacademy.antonsworkshop.service.UserService;
import se.gritacademy.antonsworkshop.service.WaitlistService;

import java.security.Principal;
import java.time.LocalDateTime;

@Controller
@RequiredArgsConstructor
@RequestMapping("/waitlist")
public class WaitlistController {

    private final WaitlistService waitlistService;
    private final UserService userService;
    private final EquipmentService equipmentService;


    @GetMapping("/equipment/{equipmentId}")
    public String viewWaitlist(@PathVariable Long equipmentId, Model model) {
        model.addAttribute("waitlist", waitlistService.getWaitlistForEquipment(equipmentId));
        model.addAttribute("equipmentId", equipmentId);
        return "waitlist/list";
    }

    @GetMapping("/add/{equipmentId}")
    public String showAddForm(@PathVariable Long equipmentId, Model model) {

        Waitlist w = new Waitlist();
        w.setRequestedStart(LocalDateTime.now());
        w.setRequestedEnd(LocalDateTime.now().plusHours(1));

        model.addAttribute("waitlist", w);
        model.addAttribute("equipmentId", equipmentId);

        return "waitlist/add";
    }

    @PostMapping("/add")
    public String addFromDetailPage(
            @RequestParam Long equipmentId,
            @RequestParam String requestedStart,
            @RequestParam String requestedEnd,
            Principal principal,
            Model model
    ) {
        try {
            Long userId = userService.findByUsername(principal.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"))
                    .getId();

            waitlistService.addToWaitlist(
                    userId,
                    equipmentId,
                    LocalDateTime.parse(requestedStart),
                    LocalDateTime.parse(requestedEnd)
            );

            return "redirect:/equipment/" + equipmentId + "?waitlist=true";
        }
        catch (Exception ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("equipment", equipmentService.getEquipmentById(equipmentId));
            model.addAttribute("waitlist", waitlistService.getWaitlistForEquipment(equipmentId));
            return "equipment/detail";
        }
    }


    @PostMapping("/{id}/remove")
    public String remove(@PathVariable Long id, @RequestParam Long equipmentId) {
        waitlistService.removeFromWaitlist(id);
        return "redirect:/waitlist/equipment/" + equipmentId;
    }
}