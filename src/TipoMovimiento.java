/**
 * Define los hitos de trazabilidad de un envío (recibido, despachado o entregado).
 * Cada tipo de movimiento sabe qué operaciones son válidas a continuación,
 * impidiendo acciones incoherentes como entregar algo ya entregado o despachar
 * desde una sucursal en la que el envío no se encuentra.
 */
public enum TipoMovimiento {
    RECIBIDO {
        @Override
        public void validarRecepcion() {
            throw new IllegalStateException("El envío no está en viaje.");
        }

        @Override
        public void validarDespacho(Sucursal actual, Sucursal solicitante) {
            actual.validarMismaSucursal(solicitante);
        }

        @Override
        public void validarEntrega() {
            throw new IllegalStateException("Solo se puede entregar un envío despachado.");
        }
    },
    DESPACHADO {
        @Override
        public void validarRecepcion() { }

        @Override
        public void validarDespacho(Sucursal actual, Sucursal solicitante) {
            throw new IllegalStateException("El envío no está en " + solicitante.getNombre());
        }

        @Override
        public void validarEntrega() { }
    },
    ENTREGADO {
        @Override
        public void validarRecepcion() {
            throw new IllegalStateException("El envío ya fue entregado.");
        }

        @Override
        public void validarDespacho(Sucursal actual, Sucursal solicitante) {
            throw new IllegalStateException("El envío ya fue entregado.");
        }

        @Override
        public void validarEntrega() {
            throw new IllegalStateException("El envío ya fue entregado.");
        }
    };

    public abstract void validarRecepcion();
    public abstract void validarDespacho(Sucursal actual, Sucursal solicitante);
    public abstract void validarEntrega();
}
