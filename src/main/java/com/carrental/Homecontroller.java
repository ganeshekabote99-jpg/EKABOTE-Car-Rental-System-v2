package com.carrental;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AnonymousAuthenticationToken;

@Controller
public class Homecontroller {
    private final UserRepository users;
    private final CarRepository cars;
    public Homecontroller(UserRepository users, CarRepository cars) { this.users = users; this.cars = cars; }

    @GetMapping("/")
    public String home(Model model, Authentication auth) {
        boolean loggedIn = auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken);
        model.addAttribute("loggedIn", loggedIn);
        model.addAttribute("admin", loggedIn && auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
        model.addAttribute("cars", cars.findAllByOrderByIdAsc());
        if (loggedIn) users.findByEmail(auth.getName()).ifPresent(u -> model.addAttribute("customerName", u.getName()));
        return "index";
    }
}