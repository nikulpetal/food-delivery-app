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
public class CartController {
    private final CartService cart;

    @GetMapping("/cart")
    public String view(Principal who, Model m) {
        var items = cart.items(who.getName());
        m.addAttribute("cart", items);
        m.addAttribute("total", CartService.total(items));
        return "cart";
    }

    @PostMapping("/cart/add")
    public String add(@RequestParam Long menuItemId, @RequestParam Long restaurantId, Principal who, RedirectAttributes ra) {
        try {
            cart.add(who.getName(), menuItemId);
            ra.addFlashAttribute("msg", "Added to cart.");
        } catch (IllegalArgumentException | IllegalStateException e) { ra.addFlashAttribute("err", e.getMessage()); }
        return "redirect:/restaurants/" + restaurantId;
    }

    @PostMapping("/cart/{id}")
    public String update(@PathVariable Long id, @RequestParam int quantity, Principal who) {
        cart.update(who.getName(), id, quantity);
        return "redirect:/cart";
    }
}
