package com.Caso02.pasteleria.controller;

import com.Caso02.pasteleria.domain.Usuario;
import com.Caso02.pasteleria.service.RegistroService;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/registro")
public class RegistroController {

    private final RegistroService registroService;

    public RegistroController(RegistroService registroService) {
        this.registroService = registroService;
    }

    @GetMapping({"", "/", "/nuevo"})
    public String nuevo(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "registro/nuevo";
    }

    @PostMapping("/crearUsuario")
    public String crearUsuario(
            @Valid Usuario usuario,
            BindingResult bindingResult,
            Model model) {

        if (usuario.getPassword() == null
                || usuario.getPassword().isBlank()) {
            bindingResult.rejectValue(
                    "password",
                    "NotBlank",
                    "La contraseña es obligatoria.");
        }
        if (bindingResult.hasErrors()) {
            return "registro/nuevo";
        }
        try {
            registroService.crearUsuario(usuario);

            model.addAttribute(
                    "titulo",
                    "Registro completado");

            model.addAttribute(
                    "mensaje",
                    "Se envió un correo con el enlace para activar tu cuenta.");

        } catch (IllegalArgumentException | IllegalStateException e) {

            model.addAttribute(
                    "titulo",
                    "Error en el registro");

            model.addAttribute(
                    "mensaje",
                    e.getMessage());

        } catch (MessagingException e) {

            model.addAttribute(
                    "titulo",
                    "Error al enviar el correo");

            model.addAttribute(
                    "mensaje",
                    "No fue posible enviar el correo de activación. Intenta nuevamente.");
        }
        return "registro/salida";
    }
    @GetMapping("/activar")
    public String activar(
            @RequestParam("token") String token,
            Model model) {

        boolean activado =
                registroService.activarUsuario(token);

        model.addAttribute(
                "titulo",
                "Activación de cuenta");

        if (activado) {

            model.addAttribute(
                    "mensaje",
                    "Tu cuenta fue activada correctamente. Ya puedes iniciar sesión.");
        } else {

            model.addAttribute(
                    "mensaje",
                    "El enlace no es válido o la cuenta ya fue activada.");
        }
        return "registro/salida";
    }
}