package edu.ec.monster.LOGIN_JAVA_MONGO_GR05.controlador;

import edu.ec.monster.LOGIN_JAVA_MONGO_GR05.modelo.Usuario;
import edu.ec.monster.LOGIN_JAVA_MONGO_GR05.servicio.CuentaNoDisponibleException;
import edu.ec.monster.LOGIN_JAVA_MONGO_GR05.servicio.UsuarioServicio;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginControlador {

    private final UsuarioServicio usuarioServicio;

    public LoginControlador(UsuarioServicio usuarioServicio) {
        this.usuarioServicio = usuarioServicio;
    }

    @GetMapping({"", "/", "/login"})
    public String mostrarLogin(HttpSession session) {
        return session.getAttribute("codigoUsuario") != null ? "redirect:/inicio" : "login";
    }

    @PostMapping("/login")
    public String iniciarSesion(@RequestParam("codigoUsuario") String codigoUsuario,
            @RequestParam("password") String password,
            HttpServletRequest request,
            Model model) {

        model.addAttribute("codigoUsuario", codigoUsuario);
        try {
            Optional<Usuario> usuario = usuarioServicio.autenticar(codigoUsuario, password);
            if (usuario.isPresent()) {
                HttpSession session = request.getSession();
                request.changeSessionId();
                session.setAttribute("codigoUsuario", usuario.get().getCodigoUsuario());
                model.addAttribute("codigoUsuario", usuario.get().getCodigoUsuario());
                return "login-exitoso";
            }
            model.addAttribute("error", "Usuario o contraseña incorrectos.");
        } catch (CuentaNoDisponibleException ex) {
            model.addAttribute("error", "La cuenta está inactiva o bloqueada. Comuníquese con el administrador.");
        } catch (DataAccessException ex) {
            System.out.println("Error de base de datos en el login: " + ex.getMessage());
            model.addAttribute("error", "No se pudo conectar con la base de datos.");
        }
        return "login";
    }

    @GetMapping("/inicio")
    public String inicio(HttpSession session, Model model) {
        Object codigoUsuario = session.getAttribute("codigoUsuario");
        if (codigoUsuario == null) {
            return "redirect:/login";
        }

        Optional<Usuario> usuario = usuarioServicio.buscarPorCodigo(codigoUsuario.toString());
        if (usuario.isEmpty() || !usuario.get().isActivo()) {
            session.invalidate();
            return "redirect:/login";
        }

        model.addAttribute("usuario", usuario.get());
        model.addAttribute("fechaCreacion", usuario.get().getFechaCreacion().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        return "inicio";
    }

    @PostMapping("/logout")
    public String cerrarSesion(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
