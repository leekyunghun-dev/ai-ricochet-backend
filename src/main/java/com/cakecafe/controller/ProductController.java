package com.cakecafe.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ProductController {

    @GetMapping("/reddot")
    public String reddotProductPage() {
        return "reddot";
    }
}
