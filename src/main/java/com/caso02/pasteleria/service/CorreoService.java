package com.Caso02.pasteleria.service;

import com.Caso02.pasteleria.domain.Usuario;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class CorreoService {

    private final JavaMailSender mailSender;
    @Value("${spring.mail.username}")
    private String correoOrigen;
    @Value("${servidor.http}")
    private String servidor;
    public CorreoService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void enviarCorreoActivacion(Usuario usuario)
            throws MessagingException {
        String enlace = servidor
                + "/registro/activar?token="
                + usuario.getTokenActivacion();
        MimeMessage mensaje = mailSender.createMimeMessage();
        MimeMessageHelper helper =
                new MimeMessageHelper(mensaje, true, "UTF-8");
        helper.setFrom(correoOrigen);
        helper.setTo(usuario.getCorreo());
        helper.setSubject("Activación de cuenta - Dulce Antojo");
        String contenido = """
                <html>
                    <body>
                        <h2>Bienvenido a Dulce Antojo</h2>
                        <p>Hola, %s.</p>
                        <p>
                            Tu registro se realizó correctamente.
                            Para activar tu cuenta, presiona el siguiente enlace:
                        </p>
                        <p>
                            <a href="%s">
                                Activar mi cuenta
                            </a>
                        </p>
                        <p>
                            Una vez activada tu cuenta,
                            podrás iniciar sesión en nuestra pastelería.
                        </p>
                        <hr>
                        <p>Dulce Antojo</p>
                    </body>
                </html>
                """.formatted(usuario.getNombre(), enlace);
        helper.setText(contenido, true);
        mailSender.send(mensaje);
    }
}
