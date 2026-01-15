package com.gulafsha.url_shortener.web.controllers;

import com.gulafsha.url_shortener.ApplicationProperties;
import com.gulafsha.url_shortener.domain.entities.User;
import com.gulafsha.url_shortener.domain.exceptions.ShortUrlNotFoundException;
import com.gulafsha.url_shortener.domain.models.CreateShortUrlCmd;
import com.gulafsha.url_shortener.domain.models.PagedResult;
import com.gulafsha.url_shortener.domain.models.ShortUrlDto;
import com.gulafsha.url_shortener.domain.services.ShortUrlService;
import com.gulafsha.url_shortener.web.dtos.CreateShortUrlForm;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
public class HomeController {
    private final ShortUrlService shortUrlService;
    private final ApplicationProperties properties;
    private final SecurityUtils securityUtils;

    public HomeController(ShortUrlService shortUrlService,
                          ApplicationProperties properties, SecurityUtils securityUtils)
    {
        this.shortUrlService = shortUrlService;
        this.properties = properties;
        this.securityUtils = securityUtils;
    }

    @GetMapping("/")
    public String index(){
        return "index.html";
    }

    // for request parameter, in the browser type: "http://localhost:8080/dynamicRender?page=2"
    // pageable obj will directly extract when query is like: GET/?page=0&size=10&sort=createdAt
    @GetMapping("dynamicRender")
    public String renderPageDynamically(
            @RequestParam(defaultValue = "1") Integer page,
            //Pageable pageable,
            Model model){
        User currentUser = securityUtils.getCurrentUser();
        String currentUsername = "";

        if(currentUser != null){
            currentUsername = currentUser.getName();
        }

        List<ShortUrlDto> privateShortUrls = shortUrlService.findAllPrivateShortUrlsForUser(currentUser);
        List<ShortUrlDto> userPublicShortUrls = shortUrlService.findAllPublicShortUrlsForUser(currentUser);

        model.addAttribute("username", currentUsername);
        model.addAttribute("privateShortUrls", privateShortUrls);
        model.addAttribute("userPublicShortUrls", userPublicShortUrls);
        model.addAttribute("paginationUrls", "/dynamicRender");
        model.addAttribute("createShortUrlForm", new CreateShortUrlForm("", false,null));
        addShortUrlsDataToModel(model, page);
        return "dynamicThyme";
    }

    // @Valid to perform validation when form is submitted based on the annotations defined in CreateShortUrlForm dto
    // binding result attribute should come right after the form dto - ORDER MATTERS!
    @PostMapping("/short-urls")
    public String createShortUrl(@ModelAttribute("createShortUrlForm")  @Valid CreateShortUrlForm form,
                                 BindingResult bindingResult, RedirectAttributes redirectAttributes,
                                 Model model)
    {
        model.addAttribute("paginationUrl", "/short-urls");
        if(bindingResult.hasErrors())
        {
            // page no hard coded as 1 here so that if there is any error, it shows from first page
            addShortUrlsDataToModel(model, 1);
            // re-render the same page
            return "dynamicThyme";
        }

        try{
            Long userId = securityUtils.getCurrentUserId();
            CreateShortUrlCmd cmd = new CreateShortUrlCmd(form.originalUrl(), form.isPrivate(),
                    form.expirationInDays(), userId);
            var shortUrlDto = shortUrlService.createShortUrl(cmd);
            redirectAttributes.addFlashAttribute("successMessage", "Short URL created successfully: " +
                    properties.baseUrl() + shortUrlDto.shortKey());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to create Short URL. "+e.getMessage());
        }
        return "redirect:/dynamicRender";
    }

    @PostMapping("/delete-urls")
    public String deleteUrls(
            @RequestParam(value = "urlIds", required = false) List<Long> urlIds,
            Authentication authentication, RedirectAttributes redirectAttributes){

        if (urlIds == null || urlIds.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please select at least one URL to delete.");
            return "redirect:/dynamicRender";
        }

        try {
            String email = authentication.getName();
            shortUrlService.deleteUserUrls(urlIds, email);

            redirectAttributes.addFlashAttribute("successMessage", "Selected URLs deleted.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to delete URL(s). Check error" + e.getMessage());
        }

        return "redirect:/dynamicRender";
    }

    @GetMapping("/s/{shortKey}")
    String redirectToOriginalUrl(@PathVariable String shortKey)
    {
        Long userId = securityUtils.getCurrentUserId();
        Optional<ShortUrlDto> shortUrlDtoOptional = shortUrlService.accessShortUrl(shortKey, userId);
        if(shortUrlDtoOptional.isEmpty()){
            throw new ShortUrlNotFoundException("Invalid short key: "+shortKey);
        }
        ShortUrlDto shortUrlDto = shortUrlDtoOptional.get();
        return "redirect:"+shortUrlDto.originalUrl();
    }

    @GetMapping("/login")
    String loginForm(){
        return "login";
    }

    @GetMapping("layout")
    public String layout()
    {
        return "layout.html";
    }

    private void addShortUrlsDataToModel(Model model, int pageNo)
    {
        PagedResult<ShortUrlDto> shortUrls = shortUrlService.findAllPublicShortUrls(pageNo, properties.pageSize());
        model.addAttribute("title", "URL Shortener from Controller");
        model.addAttribute("shortUrls", shortUrls);
        model.addAttribute("baseUrl", properties.baseUrl());
    }
}
