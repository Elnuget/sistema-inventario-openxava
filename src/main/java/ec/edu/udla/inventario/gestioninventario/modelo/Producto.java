package ec.edu.udla.inventario.gestioninventario.modelo;

import java.math.*;
import java.time.*;
import java.util.*;

import javax.persistence.*;
import javax.validation.constraints.*;

import org.openxava.annotations.*;

import lombok.*;

/**
 * Entidad Producto del diagrama de clases UML y esquema ER (tabla productos).
 */
@Entity
@Table(name = "productos")
@Getter
@Setter
@Tab(properties = "id, sku, nombre, categoria.nombre, precioUnitario, stockActual, umbralMinimo")
@View(members =
    "datosPrincipales [ sku, nombre, categoria ];" +
    "inventarioYPrecio [ precioUnitario, stockActual, umbralMinimo, fechaActualizacion ];" +
    "movimientos;" +
    "alertas"
)
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ReadOnly
    private Long id;

    @Column(length = 40, nullable = false, unique = true)
    @Required
    private String sku;

    @Column(length = 150, nullable = false)
    @Required
    private String nombre;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @DescriptionsList(descriptionProperties = "nombre")
    @Required
    private Categoria categoria;

    @Money
    @Column(name = "precio_unitario", precision = 10, scale = 2, nullable = false)
    @Required
    @DecimalMin("0.00")
    private BigDecimal precioUnitario = BigDecimal.ZERO;

    @Column(name = "stock_actual", nullable = false)
    @Required
    @Min(0)
    private int stockActual = 0;

    @Column(name = "umbral_minimo", nullable = false)
    @Required
    @Min(0)
    private int umbralMinimo = 5;

    @Column(name = "actualizado_en")
    @ReadOnly
    private LocalDateTime fechaActualizacion;

    @OneToMany(mappedBy = "producto", cascade = CascadeType.ALL)
    @ListProperties("fechaHora, tipo, cantidad, stockAnterior, stockNuevo, usuario.nombre")
    private Collection<MovimientoInventario> movimientos;

    @OneToMany(mappedBy = "producto", cascade = CascadeType.ALL)
    @ListProperties("fechaGeneracion, stockDetectado, umbralAplicado, atendida")
    private Collection<AlertaBajoStock> alertas;

    @PrePersist
    @PreUpdate
    private void actualizarMarcaTiempo() {
        this.fechaActualizacion = LocalDateTime.now();
    }

    public boolean esBajoStock() {
        return this.stockActual <= this.umbralMinimo;
    }

    public void actualizarStock(int delta) {
        int nuevo = this.stockActual + delta;
        if (nuevo < 0) {
            throw new IllegalArgumentException("El stock resultante no puede ser negativo.");
        }
        this.stockActual = nuevo;
        this.fechaActualizacion = LocalDateTime.now();
    }

    public boolean validarDominio() {
        return sku != null && !sku.trim().isEmpty()
            && nombre != null && !nombre.trim().isEmpty()
            && precioUnitario != null && precioUnitario.compareTo(BigDecimal.ZERO) >= 0
            && stockActual >= 0
            && umbralMinimo >= 0;
    }
}
