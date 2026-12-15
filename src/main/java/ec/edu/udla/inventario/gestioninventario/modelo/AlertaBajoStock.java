package ec.edu.udla.inventario.gestioninventario.modelo;

import java.time.*;

import javax.persistence.*;
import javax.validation.constraints.*;

import org.openxava.annotations.*;

import lombok.*;

/**
 * Entidad AlertaBajoStock del diagrama de clases UML y esquema ER (tabla alertas_stock).
 */
@Entity
@Table(name = "alertas_stock")
@Getter
@Setter
@Tab(properties = "id, producto.sku, producto.nombre, stockDetectado, umbralAplicado, fechaGeneracion, atendida")
@View(members =
    "producto;" +
    "stockDetectado, umbralAplicado;" +
    "fechaGeneracion, atendida"
)
public class AlertaBajoStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ReadOnly
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @DescriptionsList(descriptionProperties = "sku, nombre")
    @Required
    private Producto producto;

    @Column(name = "stock_detectado", nullable = false)
    @Required
    @Min(0)
    private int stockDetectado;

    @Column(name = "umbral_aplicado", nullable = false)
    @Required
    @Min(0)
    private int umbralAplicado = 5;

    @Column(name = "fecha_generacion", nullable = false)
    @ReadOnly
    private LocalDateTime fechaGeneracion;

    @Column(nullable = false)
    private boolean atendida = false;

    @PrePersist
    private void inicializarFecha() {
        this.fechaGeneracion = LocalDateTime.now();
    }

    public void marcarAtendida() {
        this.atendida = true;
    }

    public boolean estaPendiente() {
        return !this.atendida;
    }
}
