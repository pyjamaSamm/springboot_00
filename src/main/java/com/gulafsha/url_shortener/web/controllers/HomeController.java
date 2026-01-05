package com.gulafsha.url_shortener.web.controllers;

import com.gulafsha.url_shortener.domain.models.ShortUrlDto;
import com.gulafsha.url_shortener.domain.services.ShortUrlService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {
    private final ShortUrlService shortUrlService;
    public HomeController(ShortUrlService shortUrlService)
    {
        this.shortUrlService = shortUrlService;
    }

    @GetMapping("/")
    public String index(){
        return "index.html";
    }

    @GetMapping("dynamicRender")
    public String renderPageDynamically(Model model){
        List<ShortUrlDto> shortUrls = shortUrlService.findAllPublicShortUrls();
        model.addAttribute("title", "URL Shortener from Controller");
        model.addAttribute("shortUrls", shortUrls);
        model.addAttribute("baseUrl", "http://localhost:8080/");
        return "dynamicThyme";
    }

    @GetMapping("layout")
    public String layout()
    {
        return "layout.html";
    }
}
