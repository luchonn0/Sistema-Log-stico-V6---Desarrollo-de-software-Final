import java.util.List;
import java.util.stream.Collectors;

/**
 * Demostración completa del sistema de gestión de envíos.
 * Carga múltiples clientes, sucursales y envíos (Estándar, Express e Internacional),
 * simula el paso por sucursales con cola FIFO y entrega final, e imprime la trazabilidad.
 */
public class Main {
    public static void main(String[] args) {
        RegistroCentral registro = new RegistroCentral();

        // 1. Alta de clientes
        Cliente c1 = new Cliente("35123456", "Luciano Castro", "luciano.castro@email.com");
        Cliente c2 = new Cliente("28945112", "Mariana Gómez", "mariana.gomez@email.com");
        Cliente c3 = new Cliente("40221890", "Tomás Ferreyra", "tomas.ferreyra@email.com");

        List.of(c1, c2, c3).forEach(registro::registrarCliente);

        // 2. Alta de sucursales en la red logística
        Sucursal viedma = new Sucursal("S1", "Sucursal Central Viedma", "Viedma");
        Sucursal bahia = new Sucursal("S2", "Hub Bahía Blanca", "Bahía Blanca");
        Sucursal bsas = new Sucursal("S3", "Centro Logístico Buenos Aires", "Buenos Aires");
        Sucursal madrid = new Sucursal("S4", "Terminal Internacional Madrid", "Madrid");

        List.of(viedma, bahia, bsas, madrid).forEach(registro::registrarSucursal);

        // 3. Creación de envíos con distintos tipos de tarifa y paquetes (máx. 3 por envío)
        Envio envio1 = new EnvioEstandar(1001, 5000, c1);
        envio1.agregarPaquete(new Paquete(10, "Notebook", 2.4, "Bahía Blanca"));
        envio1.agregarPaquete(new Paquete(11, "Mouse inalámbrico", 0.3, "Bahía Blanca"));

        Envio envio2 = new EnvioExpress(1002, 8000, c1);
        envio2.agregarPaquete(new Paquete(20, "Cámara domo IP", 1.1, "Buenos Aires"));
        envio2.agregarPaquete(new Paquete(21, "Router Wi-Fi 6", 0.9, "Buenos Aires"));
        envio2.agregarPaquete(new Paquete(22, "Cable UTP Cat6", 3.5, "Buenos Aires"));

        Envio envio3 = new EnvioInternacional(1003, 15000, c2);
        envio3.agregarPaquete(new Paquete(30, "Muestra artesanal patagónica", 1.8, "Madrid"));

        Envio envio4 = new EnvioExpress(1004, 6500, c3);
        envio4.agregarPaquete(new Paquete(40, "Placa madre ATX", 1.4, "Bahía Blanca"));

        List.of(envio1, envio2, envio3, envio4).forEach(registro::registrarEnvio);

        // 4. Recepción en Sucursal Viedma (se encolan en orden FIFO)
        viedma.recibirEnvio(envio1);
        viedma.recibirEnvio(envio2);
        viedma.recibirEnvio(envio3);
        System.out.println("=== RECEPCIÓN EN VIEDMA ===");
        System.out.println("Envíos en cola de Viedma: " + viedma.getCantidadEnCola());

        // Despachamos los 2 primeros en entrar (envio1 y envio2) desde Viedma
        viedma.despachar(2);
        System.out.println("Despachados 2 envíos desde Viedma. Restantes en cola: " + viedma.getCantidadEnCola());

        // 5. Movimientos entre sucursales
        // envio1 llega a Bahía Blanca, se despacha y se entrega
        bahia.recibirEnvio(envio1);
        bahia.despachar(1);
        envio1.entregar(bahia);

        // envio2 pasa por Bahía Blanca y sigue hacia Buenos Aires
        bahia.recibirEnvio(envio2);
        bahia.despachar(1);
        bsas.recibirEnvio(envio2);
        bsas.despachar(1);

        // envio3 sale de Viedma, pasa por Buenos Aires y llega a Madrid
        viedma.despachar(1);
        bsas.recibirEnvio(envio3);
        bsas.despachar(1);
        madrid.recibirEnvio(envio3);
        madrid.despachar(1);
        envio3.entregar(madrid);

        // envio4 ingresa directo a Bahía Blanca y queda en cola pendiente de despacho
        bahia.recibirEnvio(envio4);

        // 6. Reporte de clientes, costos, trazabilidad y búsquedas
        System.out.println("\n=== RESUMEN POR CLIENTE ===");
        registro.listarClientes().forEach(Cliente::mostrarEnvios);

        System.out.println("\n=== TRAZABILIDAD DE ENVÍOS ===");
        List.of(envio1, envio2, envio3, envio4).forEach(envio -> {
            String sucursalesRecorridas = envio.obtenerSucursalesRecorridas().stream()
                    .map(Sucursal::getNombre)
                    .collect(Collectors.joining(" -> "));

            System.out.println("Envío #" + envio.getCodigo()
                    + " | Sucursales recorridas: " + sucursalesRecorridas
                    + " | Último evento: " + envio.obtenerUltimoMovimiento().obtenerDetalle());

            envio.getHistorial().forEach(mov -> System.out.println("   • " + mov.obtenerDetalle()));
            envio.getPaquetes().forEach(paq -> System.out.println("   ▪ " + paq.obtenerInfoTexto()));
        });

        System.out.println("\n=== ESTADO DE COLAS EN SUCURSALES ===");
        registro.listarSucursales().forEach(suc -> System.out.println(
                " - " + suc.getNombre() + " (" + suc.getCiudad() + "): "
                        + suc.getCantidadEnCola() + " envío(s) en cola de despacho"));

        System.out.println("\n=== CONSULTAS EN REGISTRO CENTRAL ===");
        Envio buscado = registro.buscarEnvio(1003);
        System.out.println("Búsqueda por código (1003): Envío #" + buscado.getCodigo()
                + " | Costo final: $" + buscado.calcularCosto());

        Cliente clienteBuscado = registro.buscarClienteSecuencial("28945112");
        System.out.println("Búsqueda por DNI (28945112): " + clienteBuscado.getNombre()
                + " (" + clienteBuscado.getEnvios().size() + " envío registrado)");
    }
}
