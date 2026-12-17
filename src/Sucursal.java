import java.util.ArrayDeque;
import java.util.Objects;
import java.util.Optional;
import java.util.Queue;

/**
 * Representa una sucursal física de la red logística.
 * Administra los envíos recibidos respetando el orden de llegada (cola FIFO:
 * el primero en entrar es el primero en salir) para un despacho justo y ordenado.
 */
public class Sucursal {
    private final String id;
    private final String nombre;
    private final String ciudad;
    private final Queue<Envio> colaDespacho = new ArrayDeque<>();

    public Sucursal(String id, String nombre, String ciudad) {
        this.id = id;
        this.nombre = nombre;
        this.ciudad = ciudad;
    }

    /**
     * Verifica que una operación de despacho se realice desde esta misma sucursal.
     */
    public void validarMismaSucursal(Sucursal solicitante) {
        Optional.of(this)
                .filter(s -> s == solicitante)
                .orElseThrow(() -> new IllegalStateException("El envío no está en " + solicitante.getNombre()));
    }

    /**
     * Ingresa un envío a la cola de despacho y deja asentada su recepción en el historial.
     */
    public void recibirEnvio(Envio envio) {
        Objects.requireNonNull(envio, "No se puede recibir un envío inexistente.");
        colaDespacho.offer(envio);
        envio.recibir(this);
    }

    /**
     * Despacha la cantidad solicitada de envíos en estricto orden de llegada (FIFO).
     */
    public void despachar(int cantidad) {
        Optional.of(cantidad)
                .filter(c -> c > 0)
                .orElseThrow(() -> new IllegalArgumentException("La cantidad a despachar debe ser mayor a cero."));

        Optional.of(colaDespacho)
                .filter(q -> !q.isEmpty())
                .orElseThrow(() -> new IllegalStateException("La cola de despacho de la sucursal " + nombre + " está vacía."));

        int despachados = 0;
        while (despachados < cantidad && !colaDespacho.isEmpty()) {
            colaDespacho.poll().despachar(this);
            despachados++;
        }
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public String getCiudad() { return ciudad; }
    public int getCantidadEnCola() { return colaDespacho.size(); }
}
