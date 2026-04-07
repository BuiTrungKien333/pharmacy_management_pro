package com.pharmacy.app;

import com.pharmacy.config.AppConfig;
import com.pharmacy.network.PharmacySocketServer;
import com.pharmacy.util.HibernateUtil;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class App {

    public static void main(String[] args) {
        log.info("Starting Pharmacy Management Server.");

        log.info("Initializing database layer (JPA EntityManagerFactory).");
        HibernateUtil.getEntityManagerFactory();

        log.info("Loading network configuration.");
        int port = AppConfig.getInt("server.port");
        int maxThreads = AppConfig.getInt("server.max_threads");

        PharmacySocketServer server = new PharmacySocketServer(port, maxThreads);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            log.info("Shutdown signal received. Stopping server...");
            server.stop();
            HibernateUtil.shutdown();
            log.info("Shutdown completed safely.");
        }));

        server.start();
    }

}
