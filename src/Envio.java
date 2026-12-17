import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Núcleo del sistema de envíos.
 * Agrupa hasta 3 paquetes bajo un mismo código de seguimiento, conserva el historial
 * de movimientos y coordina las operaciones de recepción, despacho y entrega.
 * Cada tipo de envío (Estándar, Express, Internacional) define su propia tarifa.
 */
public abstract class Envio {
    protected int codigo;
    protected double costoBase;
    protected List<Paquete> paquetes;
    protected Cliente cliente;
    protected List<Movimiento> historial;

    public Envio(int codigo, double costoBase, Cliente cliente) {
        this.codigo = codigo;
        this.costoBase = costoBase;
        this.paquetes = new ArrayList<>();
        this.cliente = cliente;
        this.historial = new ArrayList<>();

        Optional.ofNullable(cliente).ifPresent(c -> c.agregarEnvio(this));
    }

    private void validar(boolean condicion, String mensaje) {
        Optional.of(condicion)
                .filter(Boolean::booleanValue)
                .orElseThrow(() -> new IllegalStateException(mensaje));
    }

    public int getCodigo() { return codigo; }

    /**
     * Agrega un paquete al envío, respetando el límite operativo de 3 paquetes por envío.
     */
    public void agregarPaquete(Paquete paquete) {
        Objects.requireNonNull(paquete, "El paquete no puede ser nulo.");
        validar(paquetes.size() < 3, "Un envío no puede tener más de 3 paquetes.");
        paquetes.add(paquete);
    }

    private void validarConPaquetes(String mensaje) {
        validar(!paquetes.isEmpty(), mensaje);
    }

    void recibir(Sucursal s) {
        validarConPaquetes("No se puede recibir un envío sin paquetes.");
        historial.stream()
                .reduce((primero, segundo) -> segundo)
                .ifPresent(Movimiento::validarRecepcion);
        registrarMovimiento(TipoMovimiento.RECIBIDO, s);
    }

    void despachar(Sucursal s) {
        validarConPaquetes("No se puede despachar un envío sin paquetes.");
        obtenerUltimoMovimiento().validarDespacho(s);
        registrarMovimiento(TipoMovimiento.DESPACHADO, s);
        paquetes.forEach(Paquete::distribuir);
    }

    void entregar(Sucursal s) {
        validarConPaquetes("No se puede entregar un envío sin paquetes.");
        historial.stream()
                .reduce((primero, segundo) -> segundo)
                .ifPresent(Movimiento::validarEntrega);
        registrarMovimiento(TipoMovimiento.ENTREGADO, s);
        paquetes.forEach(Paquete::entregar);
    }

    private void registrarMovimiento(TipoMovimiento tipo, Sucursal s) {
        historial.add(new Movimiento(tipo, s));
    }

    public List<Sucursal> obtenerSucursalesRecorridas() {
        return historial.stream()
                .map(Movimiento::getSucursal)
                .distinct()
                .collect(Collectors.toList());
    }

    public Movimiento obtenerUltimoMovimiento() {
        validar(!historial.isEmpty(), "El envío no registra movimientos en su historial.");
        return historial.get(historial.size() - 1);
    }

    public List<Movimiento> getHistorial() { return new ArrayList<>(historial); }
    public List<Paquete> getPaquetes() { return new ArrayList<>(paquetes); }

    /**
     * Calcula el costo final del envío según la modalidad contratada por el cliente.
     */
    public abstract double calcularCosto();
}
