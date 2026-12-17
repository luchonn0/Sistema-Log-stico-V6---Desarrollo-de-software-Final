/**
 * Define las etapas por las que atraviesa un paquete durante el servicio.
 * Cada estado conoce por sí mismo a qué etapa siguiente puede avanzar,
 * garantizando que ningún paquete salte pasos ni retroceda por error.
 */
public enum EstadoPaquete {
    RECIBIDO {
        @Override
        public EstadoPaquete transicionarA(EstadoPaquete siguiente) {
            return switch (siguiente) {
                case RECIBIDO, PREPARACION, DISTRIBUCION -> siguiente;
                default -> throw invalida(this, siguiente);
            };
        }
    },
    PREPARACION {
        @Override
        public EstadoPaquete transicionarA(EstadoPaquete siguiente) {
            return switch (siguiente) {
                case PREPARACION, DISTRIBUCION -> siguiente;
                default -> throw invalida(this, siguiente);
            };
        }
    },
    DISTRIBUCION {
        @Override
        public EstadoPaquete transicionarA(EstadoPaquete siguiente) {
            return switch (siguiente) {
                case DISTRIBUCION, ENTREGADO -> siguiente;
                default -> throw invalida(this, siguiente);
            };
        }
    },
    ENTREGADO {
        @Override
        public EstadoPaquete transicionarA(EstadoPaquete siguiente) {
            return switch (siguiente) {
                case ENTREGADO -> siguiente;
                default -> throw invalida(this, siguiente);
            };
        }
    };

    /**
     * Valida y devuelve el nuevo estado permitido según la etapa actual.
     */
    public abstract EstadoPaquete transicionarA(EstadoPaquete siguiente);

    private static IllegalStateException invalida(EstadoPaquete actual, EstadoPaquete siguiente) {
        return new IllegalStateException(
                "Transición inválida: no se puede pasar de " + actual + " a " + siguiente);
    }
}
