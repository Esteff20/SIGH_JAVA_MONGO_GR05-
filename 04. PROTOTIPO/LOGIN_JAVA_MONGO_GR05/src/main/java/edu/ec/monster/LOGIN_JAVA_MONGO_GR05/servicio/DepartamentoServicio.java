package edu.ec.monster.LOGIN_JAVA_MONGO_GR05.servicio;

import edu.ec.monster.LOGIN_JAVA_MONGO_GR05.modelo.Departamento;
import edu.ec.monster.LOGIN_JAVA_MONGO_GR05.modelo.ResultadoOperacion;
import edu.ec.monster.LOGIN_JAVA_MONGO_GR05.repository.DepartamentoRepository;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

/**
 * Reglas de negocio del CRUD de departamentos. El controlador solo llama a
 * este servicio; las validaciones se repiten aqui aunque el navegador ya las haga.
 */
@Service
public class DepartamentoServicio {

    private static final Pattern FORMATO_CODIGO = Pattern.compile("^[A-Z0-9]{3}$");
    private static final Pattern FORMATO_DESCRIPCION = Pattern.compile("^[A-Za-zÁÉÍÓÚáéíóúÑñÜü ]+$");

    private final DepartamentoRepository repository;

    public DepartamentoServicio(DepartamentoRepository repository) {
        this.repository = repository;
    }

    public List<Departamento> listar(String buscar) {
        return repository.listar(limpiar(buscar));
    }

    public Optional<Departamento> buscar(String codigo) {
        String limpio = limpiar(codigo).toUpperCase(Locale.ROOT);
        return limpio.isEmpty() ? Optional.empty() : repository.findById(limpio);
    }

    public ResultadoOperacion crear(Departamento d) {
        normalizar(d);
        ResultadoOperacion resultado = validar(d, true);
        if (!resultado.isExito()) {
            return resultado;
        }

        try {
            // insert (no save): si el _id ya existe MongoDB lo rechaza en lugar de sobrescribirlo
            repository.insert(d);
        } catch (DuplicateKeyException ex) {
            return ResultadoOperacion.errorCampo("codigoDepar", "Ya existe un departamento con el código " + d.getCodigoDepar() + ".");
        }
        return ResultadoOperacion.correcto("Departamento " + d.getCodigoDepar() + " registrado correctamente.");
    }

    public ResultadoOperacion actualizar(Departamento d) {
        normalizar(d);
        ResultadoOperacion resultado = validar(d, false);
        if (!resultado.isExito()) {
            return resultado;
        }

        if (!repository.actualizarDescripcion(d)) {
            return ResultadoOperacion.error("El departamento " + d.getCodigoDepar() + " ya no existe.");
        }
        return ResultadoOperacion.correcto("Departamento " + d.getCodigoDepar() + " actualizado correctamente.");
    }

    public ResultadoOperacion eliminar(String codigo) {
        String limpio = limpiar(codigo).toUpperCase(Locale.ROOT);

        // Reemplaza al error 1451 (FOREIGN KEY) de MariaDB
        if (repository.tieneCargos(limpio)) {
            return ResultadoOperacion.error("No se puede eliminar el departamento " + limpio + " porque tiene cargos registrados. Elimine primero sus cargos.");
        }

        if (!repository.eliminar(limpio)) {
            return ResultadoOperacion.error("El departamento " + limpio + " ya no existe.");
        }
        return ResultadoOperacion.correcto("Departamento " + limpio + " eliminado correctamente.");
    }

    private static ResultadoOperacion validar(Departamento d, boolean validarCodigo) {
        ResultadoOperacion resultado = ResultadoOperacion.correcto(null);

        if (validarCodigo) {
            if (d.getCodigoDepar().isEmpty()) {
                resultado.agregarError("codigoDepar", "El código es obligatorio.");
            } else if (!FORMATO_CODIGO.matcher(d.getCodigoDepar()).matches()) {
                resultado.agregarError("codigoDepar", "El código debe tener 3 letras o números, sin espacios ni símbolos.");
            }
        }

        String descripcion = d.getDescriDepar();
        if (descripcion.isEmpty()) {
            resultado.agregarError("descriDepar", "La descripción es obligatoria.");
        } else if (descripcion.length() < 3 || descripcion.length() > 50) {
            resultado.agregarError("descriDepar", "La descripción debe tener entre 3 y 50 caracteres.");
        } else if (!FORMATO_DESCRIPCION.matcher(descripcion).matches()) {
            resultado.agregarError("descriDepar", "Use solo letras y espacios en la descripción.");
        }
        return resultado;
    }

    private static void normalizar(Departamento d) {
        d.setCodigoDepar(limpiar(d.getCodigoDepar()).toUpperCase(Locale.ROOT));
        d.setDescriDepar(limpiar(d.getDescriDepar()));
    }

    public static String limpiar(String texto) {
        return texto == null ? "" : texto.trim();
    }
}
