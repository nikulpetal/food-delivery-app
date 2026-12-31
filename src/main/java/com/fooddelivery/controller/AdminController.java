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
public class AdminController {
    private final RestaurantRepository restaurants;
    private final MenuItemRepository menu;
    private final OrderRepository orders;
    private final UserRepository users;
    private final CartItemRepository carts;
    private final DeliveryPersonRepository persons;
    private final DeliveryAssignmentRepository assignments;
    private final OrderService orderService;

    @Getter @Setter
    public static class MenuForm {
        private Long id;
        @NotNull private Long restaurantId;
        @NotBlank private String name;
        @Size(max = 255) private String description;
        @NotNull @DecimalMin("1") private BigDecimal price;
        @NotBlank private String category;
        private String imageUrl;
        private boolean available = true;
    }

    @GetMapping("/admin")
    public String dashboard(Model m) {
        m.addAttribute("restaurantCount", restaurants.findByActiveTrue().size());
        m.addAttribute("orderCount", orders.count());
        m.addAttribute("userCount", users.count());
        m.addAttribute("deliveryCount", assignments.count());
        return "admin/dashboard";
    }

    @GetMapping("/admin/restaurants")
    public String restaurantPage(@RequestParam(required = false) Long edit, Model m) {
        m.addAttribute("form", edit == null ? new Restaurant() : restaurants.findById(edit).orElseThrow());
        m.addAttribute("restaurants", restaurants.findByActiveTrue());
        return "admin/restaurants";
    }

    @PostMapping("/admin/restaurants")
    public String saveRestaurant(@Valid @ModelAttribute("form") Restaurant f, BindingResult br, Model m) {
        if (br.hasErrors()) {
            m.addAttribute("restaurants", restaurants.findByActiveTrue());
            return "admin/restaurants";
        }
        Restaurant r = f.getId() == null ? new Restaurant() : restaurants.findById(f.getId()).orElseThrow();
        BeanUtils.copyProperties(f, r, "id", "rating", "active");
        restaurants.save(r);
        return "redirect:/admin/restaurants";
    }

    @PostMapping("/admin/restaurants/{id}/delete") @Transactional
    public String deleteRestaurant(@PathVariable Long id) {
        restaurants.findById(id).orElseThrow().setActive(false);
        carts.deleteByRestaurantId(id);
        return "redirect:/admin/restaurants";
    }

    private String menuView(Model m) {
        m.addAttribute("restaurants", restaurants.findByActiveTrue());
        m.addAttribute("items", menu.findByDeletedFalseAndRestaurantActiveTrue());
        return "admin/menu";
    }

    @GetMapping("/admin/menu")
    public String menuPage(@RequestParam(required = false) Long edit, Model m) {
        MenuForm f = new MenuForm();
        if (edit != null) {
            MenuItem i = menu.findById(edit).orElseThrow();
            BeanUtils.copyProperties(i, f);
            f.setRestaurantId(i.getRestaurant().getId());
        }
        m.addAttribute("form", f);
        return menuView(m);
    }

    @PostMapping("/admin/menu")
    public String saveItem(@Valid @ModelAttribute("form") MenuForm f, BindingResult br, Model m) {
        if (br.hasErrors()) return menuView(m);
        MenuItem i = f.getId() == null ? new MenuItem() : menu.findById(f.getId()).orElseThrow();
        BeanUtils.copyProperties(f, i, "id");
        i.setRestaurant(restaurants.findById(f.getRestaurantId()).orElseThrow());
        menu.save(i);
        return "redirect:/admin/menu";
    }

    @PostMapping("/admin/menu/{id}/toggle") @Transactional
    public String toggle(@PathVariable Long id) {
        MenuItem i = menu.findById(id).orElseThrow();
        i.setAvailable(!i.isAvailable());
        return "redirect:/admin/menu";
    }

    @PostMapping("/admin/menu/{id}/delete") @Transactional
    public String deleteItem(@PathVariable Long id) {
        menu.findById(id).orElseThrow().setDeleted(true);
        carts.deleteByMenuItemId(id);
        return "redirect:/admin/menu";
    }

    @GetMapping("/admin/deliveries")
    public String deliveries(Model m) {
        m.addAttribute("orders", orders.findAllByOrderByOrderDateDesc());
        m.addAttribute("persons", persons.findAll());
        m.addAttribute("assigned", assignments.findAll().stream()
                .collect(Collectors.toMap(a -> a.getOrder().getId(), a -> a.getDeliveryPerson().getName())));
        return "admin/deliveries";
    }

    @PostMapping("/admin/orders/{id}/assign")
    public String assign(@PathVariable Long id, @RequestParam Long personId, RedirectAttributes ra) {
        try { orderService.assign(id, personId); }
        catch (IllegalStateException e) { ra.addFlashAttribute("err", e.getMessage()); }
        return "redirect:/admin/deliveries";
    }

    @PostMapping("/admin/orders/{id}/advance")
    public String advance(@PathVariable Long id, RedirectAttributes ra) {
        try { orderService.advance(id); }
        catch (IllegalStateException e) { ra.addFlashAttribute("err", e.getMessage()); }
        return "redirect:/admin/deliveries";
    }
}
