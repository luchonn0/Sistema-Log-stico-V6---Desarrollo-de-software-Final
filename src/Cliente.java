import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

/**
 * Representa a un cliente del servicio de logística.
 * Guarda sus datos de contacto y el registro de los envíos que tiene asociados,
 * permitiendo consultar en todo momento qué envíos realizó y cuánto cuesta cada uno.
 */
public class Cliente {
    private final String dni;
    private final String nombre;
    private final String email;
    private final Set<Envio> envios;

    public Cliente(String dni, String nombre, String email) {
        this.dni = dni;
        this.nombre = nombre;
        this.email = email;
        this.envios = new HashSet<>();
    }

    /**
     * Vincula un nuevo envío al historial del cliente si existe.
     */
    public void agregarEnvio(Envio envio) {
        Optional.ofNullable(envio).ifPresent(envios::add);
    }

    public String getDni() { return dni; }
    public String getNombre() { return nombre; }
    public String getEmail() { return email; }

    public Set<Envio> getEnvios() {
        return new HashSet<>(envios);
    }

    /**
     * Muestra en pantalla el resumen de envíos y costos del cliente.
     */
    public void mostrarEnvios() {
        System.out.println("Envíos del cliente " + nombre + " (" + email + "):");
        envios.forEach(envio -> System.out.println(
                " - Código de envío: " + envio.getCodigo()
                        + " (" + envio.getClass().getSimpleName() + ")"
                        + " | Paquetes: " + envio.getPaquetes().size()
                        + " | Costo: $" + envio.calcularCosto()));
    }
}
