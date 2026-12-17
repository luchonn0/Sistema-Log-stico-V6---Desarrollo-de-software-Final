/**
 * Representa un bulto o paquete individual dentro de un envío.
 * Conserva su descripción, peso, destino y el estado actual del recorrido,
 * delegando en su propio estado la validación de cada cambio.
 */
public class Paquete {
    private final int id;
    private final String descripcion;
    private final double peso;
    private final String destino;
    private EstadoPaquete estado;

    public Paquete(int id, String descripcion, double peso, String destino) {
        this.id = id;
        this.descripcion = descripcion;
        this.peso = peso;
        this.destino = destino;
        this.estado = EstadoPaquete.RECIBIDO;
    }

    public int getId() { return id; }
    public String getDescripcion() { return descripcion; }
    public double getPeso() { return peso; }
    public String getDestino() { return destino; }
    public EstadoPaquete getEstado() { return estado; }

    private void cambiarEstado(EstadoPaquete nuevoEstado) {
        this.estado = this.estado.transicionarA(nuevoEstado);
    }

    /**
     * Marca el paquete como en preparación para su despacho.
     */
    public void preparar() { cambiarEstado(EstadoPaquete.PREPARACION); }

    /**
     * Indica que el paquete salió en distribución hacia destino.
     */
    public void distribuir() { cambiarEstado(EstadoPaquete.DISTRIBUCION); }

    /**
     * Confirma que el paquete fue entregado al destinatario.
     */
    public void entregar() { cambiarEstado(EstadoPaquete.ENTREGADO); }

    public String obtenerInfoTexto() {
        return "Paquete " + id + " | " + descripcion + " | Destino: " + destino + " | Estado: " + estado;
    }
}
