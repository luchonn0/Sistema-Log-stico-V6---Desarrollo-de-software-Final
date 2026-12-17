import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Repositorio central del sistema de logística.
 * Centraliza el alta y la consulta de clientes, sucursales y envíos,
 * evitando registros duplicados y facilitando búsquedas rápidas por código o DNI.
 */
public class RegistroCentral {
    private final Map<Integer, Envio> envios = new HashMap<>();
    private final Map<String, Sucursal> sucursales = new HashMap<>();
    private final List<Cliente> clientes = new ArrayList<>();

    public void registrarCliente(Cliente cliente) {
        clientes.add(Objects.requireNonNull(cliente, "El cliente no puede ser nulo."));
    }

    public List<Cliente> listarClientes() {
        return new ArrayList<>(clientes);
    }

    public void registrarSucursal(Sucursal sucursal) {
        Objects.requireNonNull(sucursal, "La sucursal no puede ser nula.");
        Optional.ofNullable(sucursales.putIfAbsent(sucursal.getId(), sucursal))
                .ifPresent(existente -> {
                    throw new IllegalStateException("Ya existe una sucursal registrada con el ID: " + sucursal.getId());
                });
    }

    public List<Sucursal> listarSucursales() {
        return new ArrayList<>(sucursales.values());
    }

    public void registrarEnvio(Envio envio) {
        Objects.requireNonNull(envio, "El envío no puede ser nulo.");
        Optional.ofNullable(envios.putIfAbsent(envio.getCodigo(), envio))
                .ifPresent(existente -> {
                    throw new IllegalStateException("Ya existe un envío registrado con el código: " + envio.getCodigo());
                });
    }

    public Envio buscarEnvio(int codigo) {
        return Optional.ofNullable(envios.get(codigo))
                .orElseThrow(() -> new IllegalArgumentException("No se encontró ningún envío con el código: " + codigo));
    }

    /**
     * Busca un cliente recorriendo la nómina por su número de DNI.
     */
    public Cliente buscarClienteSecuencial(String dni) {
        return clientes.stream()
                .filter(c -> c.getDni().equals(dni))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No se encontró ningún cliente con el DNI: " + dni));
    }
}
