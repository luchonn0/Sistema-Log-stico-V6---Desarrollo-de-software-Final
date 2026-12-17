/**
 * Modalidad de envío internacional: duplica el costo base para cubrir gestión y traslado exterior.
 */
public class EnvioInternacional extends Envio {
    public EnvioInternacional(int codigo, double costoBase, Cliente cliente) {
        super(codigo, costoBase, cliente);
    }

    @Override
    public double calcularCosto() { return costoBase * 2; }
}
