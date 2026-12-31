package com.fooddelivery.controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@ControllerAdvice
public class ErrorAdvice {
    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public String handle(RuntimeException e, RedirectAttributes ra) {
        ra.addFlashAttribute("err", e.getMessage());
        return "redirect:/";
    }
}
