package com.Caso02.pasteleria.controller;

import com.Caso02.pasteleria.domain.CategoriaPostre;
import com.Caso02.pasteleria.service.CategoriaPostreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categorias")
@RequiredArgsConstructor
public class CategoriaPostreController {

    private final CategoriaPostreService categoriaPostreService;

    @GetMapping("/listado")
    public String listado(Model model) {
        var categorias = categoriaPostreService.getCategorias(false);
        model.addAttribute("categorias", categorias);
        return "categoria/listado";
    }
    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("categoriaPostre", new CategoriaPostre());
        return "categoria/modifica";
    }
    @GetMapping("/modificar/{idCategoria}")
    public String modificar(
            @PathVariable Integer idCategoria,
            Model model,
            RedirectAttributes redirectAttributes) {
        var categoriaOptional =
                categoriaPostreService.getCategoria(idCategoria);
        if (categoriaOptional.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "error", "La categoria no existe."
            );
            return "redirect:/categorias/listado";
        }
        model.addAttribute("categoriaPostre", categoriaOptional.get());
        return "categoria/modifica";
    }
    @PostMapping("/guardar")
    public String guardar(
            @Valid CategoriaPostre categoriaPostre,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "categoria/modifica";
        }
        categoriaPostreService.save(categoriaPostre);
        redirectAttributes.addFlashAttribute(
                "success", "La categoria se guardo correctamente."
        );
        return "redirect:/categorias/listado";
    }
    @PostMapping("/eliminar/{idCategoria}")
    public String eliminar(
            @PathVariable Integer idCategoria,
            RedirectAttributes redirectAttributes) {
        try {
            categoriaPostreService.delete(idCategoria);
            redirectAttributes.addFlashAttribute(
                    "success", "La categoria se elimino correctamente."
            );
        } catch (IllegalStateException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage()
            );
        }
        return "redirect:/categorias/listado";
    }
}