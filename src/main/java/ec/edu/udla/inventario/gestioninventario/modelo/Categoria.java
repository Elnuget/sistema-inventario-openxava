package ec.edu.udla.inventario.gestioninventario.modelo;

import java.util.*;

import javax.persistence.*;

import org.openxava.annotations.*;

import lombok.*;

/**
 * Entidad Categoria del diagrama de clases UML y esquema ER (tabla categorias).
 */
@Entity
@Table(name = "categorias")
@Getter
@Setter
@Tab(properties = "id, nombre, descripcion")
@View(members = "nombre, descripcion; productos")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ReadOnly
    private Long id;

    @Column(length = 80, nullable = false, unique = true)
    @Required
    private String nombre;

    @Column(length = 255)
    @Stereotype("MEMO")
    private String descripcion;

    @OneToMany(mappedBy = "categoria")
    @ListProperties("sku, nombre, precioUnitario, stockActual, umbralMinimo")
    private Collection<Producto> productos;

    public void actualizarNombre(String nuevoNombre) {
        if (nuevoNombre == null || nuevoNombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la categoría no puede estar vacío.");
        }
        this.nombre = nuevoNombre.trim();
    }
}
