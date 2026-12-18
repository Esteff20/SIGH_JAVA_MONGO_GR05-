package edu.ec.monster.LOGIN_JAVA_MONGO_GR05.controlador;

import edu.ec.monster.LOGIN_JAVA_MONGO_GR05.servicio.RecuperacionPasswordServicio;
import edu.ec.monster.LOGIN_JAVA_MONGO_GR05.utils.SeguridadUtil;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RecuperacionPasswordControlador {

    private final RecuperacionPasswordServicio recuperacionPasswordServicio;

    public RecuperacionPasswordControlador(RecuperacionPasswordServicio recuperacionPasswordServicio) {
        this.recuperacionPasswordServicio = recuperacionPasswordServicio;
    }

    @GetMapping("/recuperar-password")
    public String mostrarRecuperacion() {
        return "recuperar-password";
    }

    @PostMapping("/recuperar-password")
    public String solicitarRecuperacion(@RequestParam("correo") String correo, Model model) {
        if (recuperacionPasswordServicio.solicitarRecuperacion(correo)) {
            model.addAttribute("mensaje", "Si el correo está registrado, enviaremos las instrucciones para restablecer tu contraseña.");
        } else {
            model.addAttribute("error", "Se han solicitado demasiados enlaces. Intenta nuevamente más tarde.");
        }
        return "recuperar-password";
    }

    @GetMapping("/restablecer-password")
    public String mostrarRestablecer(@RequestParam(name = "token", required = false) String token, Model model) {
        model.addAttribute("token", token);
        model.addAttribute("tokenValido", recuperacionPasswordServicio.tokenValido(token));
        model.addAttribute("requisitos", SeguridadUtil.REQUISITOS_PASSWORD);
        return "restablecer-password";
    }

    @PostMapping("/restablecer-password")
    public String restablecer(@RequestParam("token") String token,
            @RequestParam("password") String password,
            @RequestParam("confirmacion") String confirmacion,
            Model model) {
        boolean restablecido = recuperacionPasswordServicio.restablecerPassword(token, password, confirmacion);
        model.addAttribute("token", token);
        model.addAttribute("tokenValido", !restablecido && recuperacionPasswordServicio.tokenValido(token));
        model.addAttribute("requisitos", SeguridadUtil.REQUISITOS_PASSWORD);
        if (restablecido) {
            model.addAttribute("mensaje", "Tu contraseña fue actualizada. Ya puedes iniciar sesión.");
        } else {
            model.addAttribute("error", "No se pudo restablecer la contraseña. Revisa que coincidan, que el enlace siga vigente y que cumpla los requisitos.");
        }
        return "restablecer-password";
    }
}
