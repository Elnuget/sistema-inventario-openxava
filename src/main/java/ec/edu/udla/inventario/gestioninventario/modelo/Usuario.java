package ec.edu.udla.inventario.gestioninventario.modelo;

import java.util.*;

import javax.persistence.*;
import javax.validation.constraints.*;

import org.openxava.annotations.*;

import lombok.*;

/**
 * Entidad Usuario del diagrama de clases UML y esquema ER (tabla usuarios).
 */
@Entity
@Table(name = "usuarios")
@Getter
@Setter
@Tab(properties = "id, nombre, correo, rol, activo")
@View(members = "nombre, correo; rol, activo; passwordHash; movimientos")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ReadOnly
    private Long id;

    @Column(length = 120, nullable = false)
    @Required
    private String nombre;

    @Column(length = 150, nullable = false, unique = true)
    @Required
    @Email
    private String correo;

    @Column(name = "password_hash", length = 255, nullable = false)
    @Required
    @Stereotype("PASSWORD")
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    @Required
    private RolUsuario rol = RolUsuario.BODEGA;

    @Column(nullable = false)
    private boolean activo = true;

    @OneToMany(mappedBy = "usuario")
    @ListProperties("fechaHora, tipo, producto.nombre, cantidad, stockNuevo")
    private Collection<MovimientoInventario> movimientos;

    public boolean autenticar(String passwordIngresado) {
        return activo && passwordIngresado != null && passwordIngresado.equals(this.passwordHash);
    }

    public boolean esAdministrador() {
        return RolUsuario.ADMIN.equals(this.rol);
    }
}
