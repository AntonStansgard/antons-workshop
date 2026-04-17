package se.gritacademy.antonsworkshop.controller;


import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.ui.Model;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import se.gritacademy.antonsworkshop.model.Equipment;
import se.gritacademy.antonsworkshop.service.BookingService;
import se.gritacademy.antonsworkshop.service.EquipmentService;
import se.gritacademy.antonsworkshop.service.WaitlistService;
import se.gritacademy.antonsworkshop.service.impl.CertificateServiceImpl;

@Controller
@RequiredArgsConstructor
@RequestMapping("/equipment")
public class EquipmentController {

    private final EquipmentService equipmentService;
    private final BookingService bookingService;
    private final WaitlistService waitlistService;
    private final CertificateServiceImpl certificateServiceImpl;


    @GetMapping
    public String list(
            @RequestParam(required = false) String type,
            Model model) {

        model.addAttribute("types", equipmentService.getAllTypes());

        if (type != null && !type.isEmpty()) {
            model.addAttribute("equipmentList", equipmentService.getByType(type));
            model.addAttribute("selectedType", type);
        } else {
            model.addAttribute("equipmentList", equipmentService.getAllEquipment());
            model.addAttribute("selectedType", "");
        }

        return "equipment/list";
    }


    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {

        Equipment equipment = equipmentService.getEquipmentById(id);

        model.addAttribute("equipment", equipment);
        model.addAttribute("activeBookings",
                bookingService.findActiveBookingsForEquipment(id));

        // Alltid visa hela väntelistan
        model.addAttribute("waitlist",
                waitlistService.getWaitlistForEquipment(id));

        return "equipment/detail";
    }


    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("equipment", new Equipment());
        model.addAttribute("certificates", certificateServiceImpl.findAll());
        return "equipment/create";
    }


    @PostMapping("/create")
    public String create(@ModelAttribute Equipment equipment) {
        equipmentService.createEquipment(equipment);
        return "redirect:/equipment";
    }


    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("equipment", equipmentService.getEquipmentById(id));
        model.addAttribute("certificates", certificateServiceImpl.findAll());
        return "equipment/edit";
    }


    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id, @ModelAttribute Equipment equipment) {
        equipmentService.updateEquipment(id, equipment);
        return "redirect:/equipment/" + id;
    }


    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        equipmentService.deleteEquipment(id);
        return "redirect:/equipment";
    }


    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{id}/availability")
    public String toggleAvailability(@PathVariable Long id) {
        Equipment eq = equipmentService.getEquipmentById(id);
        equipmentService.setAvailability(id, !eq.isAvailable());
        return "redirect:/equipment/" + id;
    }
}




