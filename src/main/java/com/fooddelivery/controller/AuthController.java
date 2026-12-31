package com.fooddelivery.controller;
import com.fooddelivery.entity.*;
import com.fooddelivery.repository.*;
import com.fooddelivery.service.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;
import java.security.Principal;
import java.util.*;
import java.util.stream.Collectors;
@Controller @RequiredArgsConstructor
public class AuthController {
    private final UserRepository users;
    private final PasswordEncoder encoder;

    @Getter @Setter
    public static class RegisterForm {
        @NotBlank @Size(min = 3, max = 30) private String username;
        @NotBlank @Email private String email;
        @NotBlank @Size(min = 6, max = 60) private String password;
        @NotBlank private String name;
        @Pattern(regexp = "\\d{10}", message = "Enter 10 digits") private String phone;
        @NotBlank @Size(max = 255) private String address;
    }

    @GetMapping("/login") public String login() { return "login"; }

    @GetMapping("/register")
    public String form(@ModelAttribute("form") RegisterForm form) { return "register"; }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm f, BindingResult br, RedirectAttributes ra) {
        if (users.existsByUsername(f.getUsername())) br.rejectValue("username", "dup", "Username already taken");
        if (users.existsByEmail(f.getEmail())) br.rejectValue("email", "dup", "Email already registered");
        if (br.hasErrors()) return "register";
        User u = new User();
        BeanUtils.copyProperties(f, u, "password");
        u.setPassword(encoder.encode(f.getPassword()));
        users.save(u);
        ra.addFlashAttribute("msg", "Account created. Please log in.");
        return "redirect:/login";
    }
}
