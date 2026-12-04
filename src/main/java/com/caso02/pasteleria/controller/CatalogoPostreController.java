package com.Caso02.pasteleria.controller;

import com.Caso02.pasteleria.service.PostreService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class CatalogoPostreController {
    
    private final PostreService postreService;
    public CatalogoPostreController(PostreService postreService) {
        this.postreService = postreService;
    }

    @GetMapping("/postres/catalogo")
    public String catalogo(Model model) {
        var postres = postreService.getPostres(true);
        model.addAttribute("postres", postres);
        return "postre/catalogo";
    }
}