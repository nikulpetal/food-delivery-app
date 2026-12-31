package com.fooddelivery.config;
import com.fooddelivery.entity.*;
import com.fooddelivery.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
@Component @RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final UserRepository users;
    private final RestaurantRepository restaurants;
    private final MenuItemRepository menu;
    private final DeliveryPersonRepository persons;
    private final PasswordEncoder encoder;

    public void run(String... args) {
        if (users.count() == 0) {
            user("admin", "admin123", "Admin", User.Role.ADMIN);
            user("user", "user123", "Sample Customer", User.Role.USER);
        }
        if (restaurants.count() == 0) seedRestaurants();
        if (persons.count() == 0) {
            person("Ramesh Patel", "9000000001", "Bike");
            person("Suresh Kumar", "9000000002", "Scooter");
            person("Imran Shaikh", "9000000003", "Bike");
        }
    }

    private void seedRestaurants() {
        String[][] data = {
            {"Punjabi Tadka", "North Indian", "Paneer Tikka:220", "Butter Chicken:320", "Sweet Lassi:90", "Gulab Jamun:80"},
            {"Dosa Corner", "South Indian", "Medu Vada:90", "Masala Dosa:130", "Filter Coffee:60", "Rava Kesari:85"},
            {"Gujarati Rasoi", "Gujarati", "Khaman Dhokla:80", "Gujarati Thali:240", "Masala Chaas:40", "Shrikhand:90"},
            {"Biryani House", "Hyderabadi", "Chicken 65:210", "Veg Dum Biryani:230", "Jaljeera:50", "Double Ka Meetha:110"},
            {"Mumbai Chaat", "Street Food", "Pani Puri:50", "Pav Bhaji:140", "Nimbu Soda:45", "Kulfi:70"}
        };
        String[] categories = {"Starters", "Main Course", "Drinks", "Desserts"};
        for (String[] d : data) {
            Restaurant r = new Restaurant();
            r.setName(d[0]); r.setCuisine(d[1]); r.setDescription("Fresh " + d[1] + " food");
            r.setAddress("Station Road"); r.setPhone("9876543210"); r.setRating(4.2);
            restaurants.save(r);
            for (int i = 0; i < 4; i++) {
                String[] parts = d[i + 2].split(":");
                MenuItem m = new MenuItem();
                m.setRestaurant(r); m.setName(parts[0]); m.setPrice(new BigDecimal(parts[1]));
                m.setCategory(categories[i]); m.setDescription("Freshly prepared " + parts[0]);
                menu.save(m);
            }
        }
    }

    private void user(String username, String password, String name, User.Role role) {
        User u = new User();
        u.setUsername(username); u.setEmail(username + "@food.local"); u.setPassword(encoder.encode(password));
        u.setName(name); u.setPhone("9999999999"); u.setAddress("Visnagar, Gujarat"); u.setRole(role);
        users.save(u);
    }

    private void person(String name, String phone, String vehicle) {
        DeliveryPerson p = new DeliveryPerson();
        p.setName(name); p.setPhone(phone); p.setVehicleType(vehicle);
        persons.save(p);
    }
}
