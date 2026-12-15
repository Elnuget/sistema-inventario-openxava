package ec.edu.udla.inventario.gestioninventario.run;

import org.openxava.util.*;

/**
 * Lanzador principal de la aplicación web en OpenXava (servidor embebido Tomcat + HSQLDB).
 */
public class GestionInventario {

    public static void main(String[] args) throws Exception {
        DBServer.start("sistema-inventario-openxava-db");
        AppServer.run("sistema-inventario-openxava");
    }
}
