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
public class RestaurantController {
    private final RestaurantRepository restaurants;
    private final MenuItemRepository menu;
    private final ReviewRepository reviews;
    private final ReviewService reviewService;

    @GetMapping("/")
    public String home(Model m) {
        m.addAttribute("restaurants", restaurants.search("", "").stream().limit(3).toList());
        return "index";
    }

    @GetMapping("/restaurants")
    public String list(@RequestParam(defaultValue = "") String q, @RequestParam(defaultValue = "") String cuisine, Model m) {
        m.addAttribute("restaurants", restaurants.search(q.trim(), cuisine));
        m.addAttribute("cuisines", restaurants.cuisines());
        m.addAttribute("q", q);
        m.addAttribute("cuisine", cuisine);
        return "restaurants";
    }

    @GetMapping("/restaurants/{id}")
    public String detail(@PathVariable Long id, Model m) {
        Restaurant r = restaurants.findById(id).filter(Restaurant::isActive)
                .orElseThrow(() -> new IllegalArgumentException("Restaurant not found."));
        List<String> order = List.of("Starters", "Main Course", "Drinks", "Desserts");
        m.addAttribute("r", r);
        m.addAttribute("menu", menu.findByRestaurantIdAndDeletedFalse(id).stream()
                .sorted(Comparator.comparingInt((MenuItem i) -> order.indexOf(i.getCategory())))
                .collect(Collectors.groupingBy(MenuItem::getCategory, LinkedHashMap::new, Collectors.toList())));
        m.addAttribute("reviews", reviews.findByRestaurantIdOrderByCreatedAtDesc(id));
        return "restaurant-detail";
    }

    @PostMapping("/restaurants/{id}/reviews")
    public String review(@PathVariable Long id, @RequestParam int rating, @RequestParam String comment,
                         Principal who, RedirectAttributes ra) {
        try {
            reviewService.add(who.getName(), id, rating, comment);
            ra.addFlashAttribute("msg", "Review added.");
        } catch (IllegalArgumentException | IllegalStateException e) { ra.addFlashAttribute("err", e.getMessage()); }
        return "redirect:/restaurants/" + id;
    }
}
