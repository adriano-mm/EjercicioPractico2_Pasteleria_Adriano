package com.Caso02.pasteleria.controller;

import com.Caso02.pasteleria.domain.Usuario;
import com.Caso02.pasteleria.domain.Rol;
import com.Caso02.pasteleria.service.UsuarioService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Collections;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;
    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/listado")
    public String listado(Model model) {
        var usuarios = usuarioService.getUsuarios();
        model.addAttribute("usuarios", usuarios);
        model.addAttribute("totalUsuarios", usuarios.size());
        return "usuario/listado";
    }

    @GetMapping("/modificar/{idUsuario}")
    public String modificar(
            @PathVariable("idUsuario") Integer idUsuario,
            Model model,
            RedirectAttributes redirectAttributes) {
        Optional<Usuario> usuarioOpt =
                usuarioService.getUsuario(idUsuario);

        if (usuarioOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "El usuario no fue encontrado.");
            return "redirect:/usuarios/listado";
        }

        Usuario usuario = usuarioOpt.get();
        usuario.setPassword("");
        List<Integer> rolesSeleccionados = usuario.getRoles()
                .stream()
                .map(Rol::getIdRol)
                .toList();
        model.addAttribute("usuario", usuario);
        model.addAttribute("roles", usuarioService.getRoles());
        model.addAttribute("rolesSeleccionados", rolesSeleccionados);
        return "usuario/modifica";
    }

    @PostMapping("/guardar")
    public String guardar(
            @Valid Usuario usuario,
            BindingResult bindingResult,
            @RequestParam(value = "idRoles", required = false)
            List<Integer> idRoles,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("roles", usuarioService.getRoles());
            model.addAttribute(
                    "rolesSeleccionados",
                    idRoles != null ? idRoles : Collections.emptyList());
            return "usuario/modifica";
        }

        try {
            usuarioService.save(usuario, idRoles);
            redirectAttributes.addFlashAttribute(
                    "todoOk",
                    "Los datos del usuario fueron actualizados correctamente.");
            return "redirect:/usuarios/listado";

        } catch (IllegalArgumentException e) {
            model.addAttribute("roles", usuarioService.getRoles());
            model.addAttribute(
                    "rolesSeleccionados",
                    idRoles != null ? idRoles : Collections.emptyList());
            model.addAttribute("error", e.getMessage());
            return "usuario/modifica";
        }
    }

    @PostMapping("/estado")
    public String cambiarEstado(
            @RequestParam Integer idUsuario,
            RedirectAttributes redirectAttributes) {
        try {
            usuarioService.cambiarEstado(idUsuario);
            redirectAttributes.addFlashAttribute(
                    "todoOk",
                    "El estado del usuario fue actualizado.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage());
        }
        return "redirect:/usuarios/listado";
    }
    @PostMapping("/eliminar")
    public String eliminar(
            @RequestParam Integer idUsuario,
            RedirectAttributes redirectAttributes) {
        try {
            usuarioService.delete(idUsuario);
            redirectAttributes.addFlashAttribute(
                    "todoOk",
                    "El usuario fue eliminado correctamente.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage());
        }
        return "redirect:/usuarios/listado";
    }
}