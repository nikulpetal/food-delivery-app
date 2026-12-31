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
public class OrderController {
    private final OrderService service;
    private final CartService cart;
    private final OrderRepository orders;
    private final UserRepository users;
    private final DeliveryAssignmentRepository assignments;

    @GetMapping("/checkout")
    public String checkout(Principal who, Model m) {
        var items = cart.items(who.getName());
        if (items.isEmpty()) return "redirect:/cart";
        m.addAttribute("total", CartService.total(items));
        m.addAttribute("address", users.findByUsername(who.getName()).orElseThrow().getAddress());
        return "checkout";
    }

    @PostMapping("/checkout")
    public String place(@RequestParam String address, @RequestParam String method, Principal who, RedirectAttributes ra) {
        Order o = service.place(who.getName(), address, method);
        ra.addFlashAttribute("msg", "COD".equals(method) ? "Order placed. Pay on delivery." : "Simulated payment successful. Order placed.");
        return "redirect:/orders/" + o.getId();
    }

    @GetMapping("/orders")
    public String history(Principal who, Model m) {
        m.addAttribute("orders", orders.findByUserUsernameOrderByOrderDateDesc(who.getName()));
        return "orders";
    }

    @GetMapping("/orders/{id}")
    public String track(@PathVariable Long id, Principal who, Model m) {
        m.addAttribute("o", service.get(id, who.getName()));
        m.addAttribute("a", assignments.findByOrderId(id).orElse(null));
        m.addAttribute("steps", OrderService.STEPS);
        return "order-tracking";
    }
}
