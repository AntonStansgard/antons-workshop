package se.gritacademy.antonsworkshop.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import se.gritacademy.antonsworkshop.model.User;
import se.gritacademy.antonsworkshop.service.UserService;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {

    private final UserService userService;


    @GetMapping
    public String listUsers(Model model) {
        List<User> users = userService.findAllUsers();
        model.addAttribute("users", users);
        return "users/list";
    }


    @GetMapping("/{id}")
    public String getUser(@PathVariable Long id, Model model) {
        User user = userService.findUser(id);
        model.addAttribute("user", user);
        return "users/detail";
    }


    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("user", new User());
        return "users/create";
    }


    @PostMapping("/create")
    public String createUser(@ModelAttribute User user) {


        if (user.getRole() == null) {
            user.setRole(User.Role.USER);
        }


        user.setEnabled(true);

        userService.createUser(user);
        return "redirect:/users";
    }


    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id,
                               @AuthenticationPrincipal UserDetails userDetails,
                               Model model) {

        User loggedIn = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // USER may only edit themselves
        if (!loggedIn.getRole().equals(User.Role.ADMIN) && !loggedIn.getId().equals(id)) {
            return "error/403";
        }

        User user = userService.findUser(id);
        model.addAttribute("user", user);
        return "users/edit";
    }

    // UPDATE USER
    @PostMapping("/{id}/edit")
    public String updateUser(@PathVariable Long id,
                             @AuthenticationPrincipal UserDetails userDetails,
                             @ModelAttribute User user) {

        User loggedIn = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));


        if (!loggedIn.getRole().equals(User.Role.ADMIN) && !loggedIn.getId().equals(id)) {
            return "error/403";
        }

        if (!loggedIn.getRole().equals(User.Role.ADMIN)) {
            user.setRole(User.Role.USER);
        }

        userService.updateUser(id, user);

        if (loggedIn.getId().equals(id)) {
            return "redirect:/logout";
        }

        return "redirect:/equipment";
    }


    @PostMapping("/{id}/delete")
    public String deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return "redirect:/users";
    }


    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("user", new User());
        return "users/register";
    }


    @PostMapping("/register")
    public String register(@ModelAttribute User user, Model model) {

        try {
            System.out.println("Registering user: " + user.getUsername());

            user.setRole(User.Role.USER);
            user.setEnabled(true);

            userService.registerUser(user);

            System.out.println("Registration succeeded.");
            return "redirect:/login";

        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", e.getMessage());
            return "users/register";
        }
    }
    @GetMapping("/edit")
    public String redirectToOwnEdit(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        return "redirect:/users/" + user.getId() + "/edit";
    }

}