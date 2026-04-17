package se.gritacademy.antonsworkshop.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import se.gritacademy.antonsworkshop.model.Certificate;
import se.gritacademy.antonsworkshop.service.CertificateService;

@Controller
@RequestMapping("/certificates")
@RequiredArgsConstructor
public class CertificateController {

    private final CertificateService certificateService;

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("certificate", new Certificate());
        return "certificates/create";
    }

    @PostMapping("/create")
    public String create(@ModelAttribute Certificate certificate) {
        certificateService.createCertificate(certificate);
        return "redirect:/equipment"; // tillbaka till equipment-listan
    }
}
