import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Registra cada evento ocurrido con un envío: qué pasó, en qué sucursal y
 * en qué fecha y hora exacta. Funciona como un comprobante auditable del recorrido.
 */
public class Movimiento {
    private final LocalDateTime fechaHora;
    private final TipoMovimiento tipo;
    private final Sucursal sucursal;

    public Movimiento(TipoMovimiento tipo, Sucursal sucursal) {
        this.sucursal = Objects.requireNonNull(sucursal, "El movimiento debe estar asociado a una sucursal válida.");
        this.tipo = Objects.requireNonNull(tipo, "El tipo de movimiento no puede ser nulo.");
        this.fechaHora = LocalDateTime.now();
    }

    public void validarRecepcion() {
        tipo.validarRecepcion();
    }

    public void validarDespacho(Sucursal solicitante) {
        tipo.validarDespacho(sucursal, solicitante);
    }

    public void validarEntrega() {
        tipo.validarEntrega();
    }

    public TipoMovimiento getTipo() { return tipo; }
    public Sucursal getSucursal() { return sucursal; }
    public LocalDateTime getFechaHora() { return fechaHora; }

    public String obtenerDetalle() {
        return "[" + fechaHora + "] Evento: " + tipo + " - Sucursal: " + sucursal.getNombre();
    }
}
