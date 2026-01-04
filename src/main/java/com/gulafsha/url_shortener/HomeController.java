package com.gulafsha.url_shortener;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    @GetMapping("/")
    public String index(){
        return "index.html";
    }

    @GetMapping("dynamicRender")
    public String renderPageDynamically(Model model){
        model.addAttribute("title", "URL Shortener from Controller");
        return "dynamicThyme";
    }

    @GetMapping("layout")
    public String layout()
    {
        return "layout.html";
    }
}
