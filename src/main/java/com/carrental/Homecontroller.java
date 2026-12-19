package com.carrental;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AnonymousAuthenticationToken;

@Controller
public class Homecontroller {

    private final UserRepository userRepository;

    public Homecontroller(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/")
    public String home(Model model, Authentication authentication) {

        boolean loggedIn = authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);

        model.addAttribute("loggedIn", loggedIn);

        if (loggedIn && authentication!=null) {
            user user = userRepository.findByEmail(authentication.getName())
                    .orElse(null);

            if (user != null) {
                model.addAttribute("customerName", user.getName());
            }
        }

        return "index";
    }
}