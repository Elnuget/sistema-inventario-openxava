package ec.edu.udla.inventario.gestioninventario.pruebas;

import static org.junit.Assert.*;

import java.math.*;
import java.util.*;

import org.junit.*;

import ec.edu.udla.inventario.gestioninventario.modelo.*;

/**
 * Pruebas unitarias JUnit 4 de las entidades de dominio y relaciones del sistema
 * de gestión de inventario implementado en OpenXava (P3-TA1).
 */
public class InventarioModeloTest {

    private Categoria crearCategoriaEjemplo() {
        Categoria cat = new Categoria();
        cat.setId(1L);
        cat.setNombre("Papelería");
        cat.setDescripcion("Artículos de oficina y útiles escolares");
        return cat;
    }

    private Producto crearProductoEjemplo(Categoria cat, int stock, int umbral) {
        Producto p = new Producto();
        p.setId(10L);
        p.setSku("SKU-001");
        p.setNombre("Cuaderno Universitario");
        p.setCategoria(cat);
        p.setPrecioUnitario(new BigDecimal("2.50"));
        p.setStockActual(stock);
        p.setUmbralMinimo(umbral);
        return p;
    }

    @Test
    public void testRelacionCategoriaProducto() {
        Categoria cat = crearCategoriaEjemplo();
        Producto p = crearProductoEjemplo(cat, 10, 5);
        cat.setProductos(Collections.singletonList(p));

        assertNotNull(p.getCategoria());
        assertEquals("Papelería", p.getCategoria().getNombre());
        assertEquals(1, cat.getProductos().size());
        assertTrue(p.validarDominio());
    }

    @Test
    public void testDeteccionBajoStockEnUmbral() {
        Categoria cat = crearCategoriaEjemplo();
        Producto enUmbral = crearProductoEjemplo(cat, 5, 5);
        Producto sobreUmbral = crearProductoEjemplo(cat, 6, 5);

        assertTrue("Stock igual al umbral debe ser bajo stock", enUmbral.esBajoStock());
        assertFalse("Stock superior al umbral no debe ser bajo stock", sobreUmbral.esBajoStock());
    }

    @Test
    public void testMovimientoEntradaYSalida() {
        Categoria cat = crearCategoriaEjemplo();
        Producto p = crearProductoEjemplo(cat, 10, 5);

        Usuario u = new Usuario();
        u.setNombre("Carlos Angulo");
        u.setCorreo("carlos.angulo.pizarro@udla.edu.ec");
        u.setPasswordHash("secreto123");
        u.setRol(RolUsuario.ADMIN);

        MovimientoInventario entrada = new MovimientoInventario();
        entrada.setProducto(p);
        entrada.setUsuario(u);
        entrada.setTipo(TipoMovimiento.ENTRADA);
        entrada.setCantidad(5);
        assertEquals(15, entrada.calcularStockResultante());

        MovimientoInventario salida = new MovimientoInventario();
        salida.setProducto(p);
        salida.setUsuario(u);
        salida.setTipo(TipoMovimiento.SALIDA);
        salida.setCantidad(4);
        assertEquals(6, salida.calcularStockResultante());
        assertTrue(u.esAdministrador());
        assertTrue(u.autenticar("secreto123"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSalidaStockInsuficienteLanzaExcepcion() {
        Categoria cat = crearCategoriaEjemplo();
        Producto p = crearProductoEjemplo(cat, 3, 5);

        MovimientoInventario salida = new MovimientoInventario();
        salida.setProducto(p);
        salida.setTipo(TipoMovimiento.SALIDA);
        salida.setCantidad(5);
        salida.calcularStockResultante();
    }

    @Test
    public void testAlertaBajoStockCicloVida() {
        Categoria cat = crearCategoriaEjemplo();
        Producto p = crearProductoEjemplo(cat, 4, 5);

        AlertaBajoStock alerta = new AlertaBajoStock();
        alerta.setProducto(p);
        alerta.setStockDetectado(p.getStockActual());
        alerta.setUmbralAplicado(p.getUmbralMinimo());

        assertTrue(alerta.estaPendiente());
        alerta.marcarAtendida();
        assertFalse(alerta.estaPendiente());
    }

    @Test
    public void testValidacionDominioProductoInvalido() {
        Categoria cat = crearCategoriaEjemplo();
        Producto p = crearProductoEjemplo(cat, 10, 5);
        p.setPrecioUnitario(new BigDecimal("-1.00"));
        assertFalse("Precio negativo no es válido en dominio", p.validarDominio());
    }
}
