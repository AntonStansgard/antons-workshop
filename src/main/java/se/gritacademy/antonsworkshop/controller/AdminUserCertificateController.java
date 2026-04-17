package se.gritacademy.antonsworkshop.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import se.gritacademy.antonsworkshop.service.CertificateService;
import se.gritacademy.antonsworkshop.service.UserCertificateService;
import se.gritacademy.antonsworkshop.service.UserService;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/certificates")
public class AdminUserCertificateController {

    private final UserService userService;
    private final CertificateService certificateService;
    private final UserCertificateService userCertificateService;


    @GetMapping("/assign")
    public String showAssignForm(Model model) {

        model.addAttribute("users", userService.findAllUsers());
        model.addAttribute("certificates", certificateService.findAll());

        return "admin/assign-certificate";
    }


    @PostMapping("/assign")
    public String assignCertificate(
            @RequestParam Long userId,
            @RequestParam Long certificateId
    ) {

        userCertificateService.assignCertificateToUser(userId, certificateId);

        return "redirect:/users/" + userId;
    }


    @PostMapping("/{userCertificateId}/remove")
    public String removeCertificate(@PathVariable Long userCertificateId, @RequestParam Long userId) {

        userCertificateService.removeCertificateFromUser(userCertificateId);
        return "redirect:/users/" + userId;
    }


}
