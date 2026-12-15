package ec.edu.udla.inventario.gestioninventario.modelo;

import java.time.*;

import javax.persistence.*;
import javax.validation.constraints.*;

import org.openxava.annotations.*;

import lombok.*;

/**
 * Entidad MovimientoInventario del diagrama UML y esquema ER (tabla movimientos_inventario).
 */
@Entity
@Table(name = "movimientos_inventario")
@Getter
@Setter
@Tab(properties = "id, fechaHora, tipo, producto.nombre, usuario.nombre, cantidad, stockAnterior, stockNuevo")
@View(members =
    "producto, usuario;" +
    "tipo, cantidad;" +
    "stockAnterior, stockNuevo, fechaHora;" +
    "observacion"
)
public class MovimientoInventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ReadOnly
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @DescriptionsList(descriptionProperties = "sku, nombre")
    @Required
    private Producto producto;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @DescriptionsList(descriptionProperties = "nombre")
    @Required
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    @Required
    private TipoMovimiento tipo = TipoMovimiento.ENTRADA;

    @Column(nullable = false)
    @Required
    @Min(1)
    private int cantidad = 1;

    @Column(name = "stock_anterior", nullable = false)
    @ReadOnly
    private int stockAnterior;

    @Column(name = "stock_nuevo", nullable = false)
    @ReadOnly
    private int stockNuevo;

    @Column(name = "fecha_hora", nullable = false)
    @ReadOnly
    private LocalDateTime fechaHora;

    @Column(length = 255)
    private String observacion;

    @PrePersist
    private void registrarMovimiento() {
        this.fechaHora = LocalDateTime.now();
        if (this.producto != null) {
            this.stockAnterior = this.producto.getStockActual();
            this.stockNuevo = calcularStockResultante();
            this.producto.setStockActual(this.stockNuevo);
        }
    }

    public int calcularStockResultante() {
        int base = (this.producto != null) ? this.producto.getStockActual() : this.stockAnterior;
        if (TipoMovimiento.ENTRADA.equals(this.tipo)) {
            return base + this.cantidad;
        } else if (TipoMovimiento.SALIDA.equals(this.tipo)) {
            int resultado = base - this.cantidad;
            if (resultado < 0) {
                throw new IllegalArgumentException("Stock insuficiente para realizar la salida.");
            }
            return resultado;
        }
        return this.cantidad;
    }
}
