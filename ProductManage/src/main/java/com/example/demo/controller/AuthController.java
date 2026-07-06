package com.example.demo.controller;

import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage() { return "login"; }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/doRegister")
    public String doRegister(@ModelAttribute User user,
                             @RequestParam("rawPassword") String rawPassword,
                             Model model) {
        if (userService.findByUsername(user.getUsername()) != null) {
            model.addAttribute("error","用户名已存在");
            return "register";
        }
        userService.register(user, rawPassword);
        return "redirect:/login?registerSuccess=true";
    }
}
