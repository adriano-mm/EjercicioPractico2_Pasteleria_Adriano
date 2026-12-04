package com.Caso02.pasteleria.controller;

import com.Caso02.pasteleria.domain.Postre;
import com.Caso02.pasteleria.service.CategoriaPostreService;
import com.Caso02.pasteleria.service.PostreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/postres")
@RequiredArgsConstructor
public class PostreController {

    private final PostreService postreService;
    private final CategoriaPostreService categoriaPostreService;

    @GetMapping("/listado")
    public String listado(Model model) {
        var postres = postreService.getPostres(false);
        model.addAttribute("postres", postres);
        return "postre/listado";
    }
    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("postre", new Postre());
        model.addAttribute("categorias",
                categoriaPostreService.getCategorias(false));
        model.addAttribute("idCategoriaSeleccionada", null);
        return "postre/modifica";
    }
    @GetMapping("/modificar/{idPostre}")
    public String modificar(
            @PathVariable Integer idPostre,
            Model model,
            RedirectAttributes redirectAttributes) {
        var postreOptional = postreService.getPostre(idPostre);
        if (postreOptional.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "error", "El postre no existe."
            );
            return "redirect:/postres/listado";
        }
        var postre = postreOptional.get();
        model.addAttribute("postre", postre);
        model.addAttribute("categorias",
                categoriaPostreService.getCategorias(false));
        model.addAttribute("idCategoriaSeleccionada",
                postre.getCategoriaPostre().getIdCategoria());
        return "postre/modifica";
    }
    @PostMapping("/guardar")
    public String guardar(
            @Valid Postre postre,
            BindingResult bindingResult,
            @RequestParam(value = "idCategoria", required = false)
            Integer idCategoria,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (idCategoria == null) {
            bindingResult.reject(
                    "categoria.invalida",
                    "Debe seleccionar una categoría."
            );
        } else {
            var categoriaOptional =
                    categoriaPostreService.getCategoria(idCategoria);
            if (categoriaOptional.isEmpty()) {
                bindingResult.reject(
                        "categoria.invalida",
                        "La categoría seleccionada no existe."
                );
            } else {
                postre.setCategoriaPostre(categoriaOptional.get());
            }
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("categorias",
                    categoriaPostreService.getCategorias(false));
            model.addAttribute("idCategoriaSeleccionada", idCategoria);
            return "postre/modifica";
        }
        postreService.save(postre);
        redirectAttributes.addFlashAttribute(
                "success", "El postre se guardó correctamente."
        );
        return "redirect:/postres/listado";
    }
    @PostMapping("/eliminar/{idPostre}")
    public String eliminar(
            @PathVariable Integer idPostre,
            RedirectAttributes redirectAttributes) {
        try {
            postreService.delete(idPostre);
            redirectAttributes.addFlashAttribute(
                    "success", "El postre se eliminó correctamente."
            );
        } catch (IllegalStateException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage()
            );
        }
        return "redirect:/postres/listado";
    }
}