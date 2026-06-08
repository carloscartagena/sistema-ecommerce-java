package com.carloscartagena.ecommerce;

import com.carloscartagena.ecommerce.config.DatabaseConfig;
import com.carloscartagena.ecommerce.ui.MenuPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Punto de entrada del Sistema E-Commerce.
 * 
 * @author Carlos Cartagena
 * @version 1.0.0
 */
public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        logger.info("Iniciando Sistema E-Commerce...");

        try {
            // Verificar conexión a base de datos
            DatabaseConfig dbConfig = DatabaseConfig.getInstance();
            if (dbConfig.isPoolActive()) {
                logger.info("Conexión a base de datos establecida correctamente");
            }

            // Iniciar interfaz de usuario
            MenuPrincipal menu = new MenuPrincipal();
            menu.iniciar();

        } catch (Exception e) {
            logger.error("Error fatal al iniciar la aplicación: {}", e.getMessage(), e);
            System.err.println("\n❌ Error al iniciar la aplicación: " + e.getMessage());
            System.err.println("Verifique la configuración de la base de datos en database.properties");
        } finally {
            // Cerrar pool de conexiones
            DatabaseConfig.getInstance().closePool();
            logger.info("Aplicación finalizada");
        }
    }
}
