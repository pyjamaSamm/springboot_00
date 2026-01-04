package com.gulafsha.url_shortener;

import com.gulafsha.url_shortener.domain.entities.ShortUrl;
import com.gulafsha.url_shortener.domain.repositories.ShortUrlRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {
    private ShortUrlRepository shortUrlRepository;

    public HomeController(ShortUrlRepository shortUrlRepository)
    {
        this.shortUrlRepository = shortUrlRepository;
    }

    @GetMapping("/")
    public String index(){
        return "index.html";
    }

    @GetMapping("dynamicRender")
    public String renderPageDynamically(Model model){
        List<ShortUrl> shortUrls = shortUrlRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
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
