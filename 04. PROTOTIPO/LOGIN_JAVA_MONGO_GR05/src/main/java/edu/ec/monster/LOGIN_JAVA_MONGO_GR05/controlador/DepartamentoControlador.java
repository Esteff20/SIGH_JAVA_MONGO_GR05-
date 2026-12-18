package edu.ec.monster.LOGIN_JAVA_MONGO_GR05.controlador;

import edu.ec.monster.LOGIN_JAVA_MONGO_GR05.modelo.Departamento;
import edu.ec.monster.LOGIN_JAVA_MONGO_GR05.modelo.ResultadoOperacion;
import edu.ec.monster.LOGIN_JAVA_MONGO_GR05.modelo.Usuario;
import edu.ec.monster.LOGIN_JAVA_MONGO_GR05.servicio.DepartamentoServicio;
import edu.ec.monster.LOGIN_JAVA_MONGO_GR05.servicio.UsuarioServicio;
import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Mantenimiento de departamentos (coleccion departamentos), vista frmdepar.jsp.
 *   GET  /departamentos?buscar=...          -> formulario vacio + listado con buscador
 *   GET  /departamentos/editar?codigo=PED   -> formulario con los datos
 *   POST /departamentos/guardar | actualizar | eliminar
 * Despues de guardar, actualizar o eliminar se redirige al listado; el mensaje viaja
 * como atributo flash y se muestra una sola vez.
 */
@Controller
@RequestMapping("/departamentos")
public class DepartamentoControlador {

    private static final Logger LOG = LoggerFactory.getLogger(DepartamentoControlador.class);
    private static final String MENSAJE_ERROR_BD = "No se pudo completar la operación. Intente nuevamente más tarde.";
    private static final String VISTA = "vista/frmdepar";
    private static final String AL_LISTADO = "redirect:/departamentos";

    private final DepartamentoServicio servicio;
    private final UsuarioServicio usuarioServicio;

    public DepartamentoControlador(DepartamentoServicio servicio, UsuarioServicio usuarioServicio) {
        this.servicio = servicio;
        this.usuarioServicio = usuarioServicio;
    }

    @GetMapping
    public String listar(@RequestParam(name = "buscar", required = false) String buscar,
            HttpSession session, Model model) {
        if (!sesionValida(session)) {
            return "redirect:/login";
        }
        return mostrar(model, new Departamento(), false, null, buscar);
    }

    @GetMapping("/editar")
    public String editar(@RequestParam(name = "codigo", required = false) String codigo,
            HttpSession session, Model model, RedirectAttributes flash) {
        if (!sesionValida(session)) {
            return "redirect:/login";
        }
        try {
            Optional<Departamento> d = servicio.buscar(codigo);
            if (d.isEmpty()) {
                flash.addFlashAttribute("error", "No existe el departamento " + codigo + ".");
                return AL_LISTADO;
            }
            return mostrar(model, d.get(), true, null, "");
        } catch (DataAccessException ex) {
            LOG.error("Error al buscar el departamento {}", codigo, ex);
            flash.addFlashAttribute("error", MENSAJE_ERROR_BD);
            return AL_LISTADO;
        }
    }

    @PostMapping("/guardar")
    public String guardar(@RequestParam(name = "codigoDepar", required = false) String codigo,
            @RequestParam(name = "descriDepar", required = false) String descripcion,
            HttpSession session, Model model, RedirectAttributes flash) {
        if (!sesionValida(session)) {
            return "redirect:/login";
        }
        return grabar(new Departamento(codigo, descripcion), false, model, flash);
    }

    @PostMapping("/actualizar")
    public String actualizar(@RequestParam(name = "codigoDepar", required = false) String codigo,
            @RequestParam(name = "descriDepar", required = false) String descripcion,
            HttpSession session, Model model, RedirectAttributes flash) {
        if (!sesionValida(session)) {
            return "redirect:/login";
        }
        return grabar(new Departamento(codigo, descripcion), true, model, flash);
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam(name = "codigoDepar", required = false) String codigo,
            HttpSession session, RedirectAttributes flash) {
        if (!sesionValida(session)) {
            return "redirect:/login";
        }
        try {
            ResultadoOperacion resultado = servicio.eliminar(codigo);
            flash.addFlashAttribute(resultado.isExito() ? "mensaje" : "error", resultado.getMensaje());
        } catch (DataAccessException ex) {
            LOG.error("Error al eliminar el departamento {}", codigo, ex);
            flash.addFlashAttribute("error", MENSAJE_ERROR_BD);
        }
        return AL_LISTADO;
    }

    /** Guarda y vuelve al listado; si hay errores, muestra otra vez el formulario. */
    private String grabar(Departamento d, boolean editando, Model model, RedirectAttributes flash) {
        ResultadoOperacion resultado;
        try {
            resultado = editando ? servicio.actualizar(d) : servicio.crear(d);
        } catch (DataAccessException ex) {
            LOG.error("Error al guardar el departamento", ex);
            resultado = ResultadoOperacion.error(MENSAJE_ERROR_BD);
        }

        if (resultado.isExito()) {
            flash.addFlashAttribute("mensaje", resultado.getMensaje());
            return AL_LISTADO;
        }
        return mostrar(model, d, editando, resultado, "");
    }

    /** Muestra frmdepar.jsp: el formulario (vacio, con datos o con errores) y el listado. */
    private String mostrar(Model model, Departamento d, boolean editando, ResultadoOperacion resultado, String buscar) {
        if (resultado != null && resultado.getMensaje() != null) {
            model.addAttribute("error", resultado.getMensaje());
        }
        model.addAttribute("errores", resultado != null ? resultado.getErrores() : new HashMap<String, String>());
        model.addAttribute("departamento", d);
        model.addAttribute("editando", editando);
        String filtro = DepartamentoServicio.limpiar(buscar);
        model.addAttribute("buscar", filtro);
        try {
            model.addAttribute("lista", servicio.listar(filtro));
        } catch (DataAccessException ex) {
            LOG.error("Error al listar departamentos", ex);
            model.addAttribute("error", MENSAJE_ERROR_BD);
            model.addAttribute("lista", new ArrayList<Departamento>());
        }
        // Marco de pagina (TabControl): formulario al editar o si el guardado fallo;
        // listado al buscar o despues de guardar/eliminar.
        boolean formularioFijo = editando || resultado != null;
        model.addAttribute("pestanaFija", formularioFijo);
        model.addAttribute("pestana", formularioFijo ? "formulario"
                : (!filtro.isEmpty() || model.containsAttribute("mensaje") || model.containsAttribute("error")) ? "listado"
                : "formulario");
        return VISTA;
    }

    /** Hay sesion y la cuenta sigue activa; si no, cierra la sesion. */
    private boolean sesionValida(HttpSession session) {
        Object codigo = session.getAttribute("codigoUsuario");
        if (codigo == null) {
            return false;
        }
        Optional<Usuario> usuario = usuarioServicio.buscarPorCodigo(codigo.toString());
        if (usuario.isEmpty() || !usuario.get().isActivo()) {
            session.invalidate();
            return false;
        }
        return true;
    }
}
