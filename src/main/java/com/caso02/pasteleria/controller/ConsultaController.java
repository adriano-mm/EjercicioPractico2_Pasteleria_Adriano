package com.Caso02.pasteleria.controller;

import com.Caso02.pasteleria.service.CategoriaPostreService;
import com.Caso02.pasteleria.service.PostreService;
import java.math.BigDecimal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/consultas")
public class ConsultaController {

    private final CategoriaPostreService categoriaPostreService;
    private final PostreService postreService;
    public ConsultaController(
            CategoriaPostreService categoriaPostreService,
            PostreService postreService) {
        this.categoriaPostreService = categoriaPostreService;
        this.postreService = postreService;
    }

    @GetMapping("/postres")
    public String listado(Model model) {
        var categorias = categoriaPostreService.getCategorias(true);
        model.addAttribute("categorias", categorias);
        var postres = postreService.getPostres(true);
        model.addAttribute("postres", postres);
        return "/consultas/listado";
    }

    @PostMapping("/postres/consultaDerivada")
    public String consultaDerivada(
            @RequestParam Integer idCategoria,
            Model model) {
        var lista = postreService.consultaDerivada(idCategoria);
        model.addAttribute("postres", lista);
        model.addAttribute("categorias",
                categoriaPostreService.getCategorias(true));
        model.addAttribute("idCategoria", idCategoria);
        return "/consultas/listado";
    }

    @PostMapping("/postres/consultaJPQL")
    public String consultaJPQL(
            @RequestParam BigDecimal precioMinimo,
            @RequestParam BigDecimal precioMaximo,
            Model model) {
        var lista = postreService.consultaJPQL(
                precioMinimo, precioMaximo);
        model.addAttribute("postres", lista);
        model.addAttribute("categorias",
                categoriaPostreService.getCategorias(true));
        model.addAttribute("precioMinimo", precioMinimo);
        model.addAttribute("precioMaximo", precioMaximo);
        return "/consultas/listado";
    }

    @GetMapping("/reporte")
    public String reporte(Model model) {
        var lista = postreService.consultaSQL();
        model.addAttribute("reporteVentas", lista);
        return "/consultas/reporte";
    }
}