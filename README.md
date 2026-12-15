# Sistema Web de Gestión de Inventario — Implementación en OpenXava (P3-TA1)

Implementación de clases y estructura del dominio en **OpenXava 7.5.3** (Java / JPA / Hibernate) correspondiente a la actividad **P3-TA1 (Proyecto 6)** de la asignatura **Validación y Verificación de Software (ISWZ3207)** — Universidad de Las Américas (UDLA).

## Integrantes (Grupo 6)
- Carlos Alberto Angulo Pizarro
- Mell Nicole Argüello Falcón
- Esteban Andrés Galindo Vásquez
- Ashley Estefanía Huertas Pinto
- Ronny Alexander Quispe Tirado
- Roberto Gabriel Zamora Alcívar

## Estructura del Modelo Implementado (`ec.edu.udla.inventario.gestioninventario.modelo`)
- `Categoria` (`categorias`): clasificación del catálogo con relación `@OneToMany` hacia `Producto`.
- `Producto` (`productos`): entidad principal con relación `@ManyToOne` (`@DescriptionsList`) hacia `Categoria`, precisión monetaria `BigDecimal`, `stockActual`, `umbralMinimo`, callbacks `@PrePersist`/`@PreUpdate` y colecciones `@OneToMany` hacia `MovimientoInventario` y `AlertaBajoStock`.
- `Usuario` (`usuarios`): operadores con `RolUsuario` (`ADMIN`, `BODEGA`) y relación `@OneToMany` hacia `MovimientoInventario`.
- `MovimientoInventario` (`movimientos_inventario`): registro trazable (`ENTRADA`, `SALIDA`, `AJUSTE`) vinculado mediante `@ManyToOne` a `Producto` y `Usuario`, con cálculo automático de `stockAnterior` y `stockNuevo`.
- `AlertaBajoStock` (`alertas_stock`): alertas generadas cuando `stockActual <= umbralMinimo`, vinculadas `@ManyToOne` a `Producto`.

## Ejecución y Pruebas
```bash
# Ejecutar pruebas unitarias JUnit 4
mvn test

# Empaquetar aplicación web
mvn package
```
Para iniciar la aplicación embebida, ejecutar la clase `ec.edu.udla.inventario.gestioninventario.run.GestionInventario` y abrir `http://localhost:8080/sistema-inventario-openxava` (credenciales por defecto: `admin` / `admin`).
