package com.pharmacy.network;

import com.pharmacy.config.AppConfig;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.*;

@Slf4j
public class PharmacySocketServer {

    private final int port;
    private final ExecutorService executor;
    private final Semaphore sessionPermits;
    private ServerSocket serverSocket;
    private volatile boolean isRunning = false;

    public PharmacySocketServer(int port, int maxThreads) {
        this.port = port;
        boolean useVirtualThreads = AppConfig.getBoolean("server.use_virtual_threads", true);
        int maxConcurrentSessions = AppConfig.getInt("server.max_concurrent_sessions", 500);
        int queueSize = AppConfig.getInt("server.threadpool.queue_size", 1000);

        this.sessionPermits = new Semaphore(maxConcurrentSessions);

        if (useVirtualThreads) {
            this.executor = Executors.newVirtualThreadPerTaskExecutor();
            log.info("Using virtual threads for client sessions (maxConcurrentSessions={}).", maxConcurrentSessions);
        } else {
            this.executor = new ThreadPoolExecutor(
                    maxThreads,
                    maxThreads,
                    0L,
                    TimeUnit.MILLISECONDS,
                    new LinkedBlockingQueue<>(queueSize),
                    new ThreadPoolExecutor.AbortPolicy()
            );
            log.info("Using bounded fixed thread pool for client sessions (threads={}, queueSize={}, maxConcurrentSessions={}).",
                    maxThreads, queueSize, maxConcurrentSessions);
        }
    }

    public void start() {
        try {
            serverSocket = new ServerSocket(port);
            isRunning = true;
            log.info("event=socket_server_started port={}", port);

            while (isRunning) {
                Socket clientSocket = serverSocket.accept();
                String clientIp = clientSocket.getInetAddress().getHostAddress();
                int clientPort = clientSocket.getPort();

                if (!sessionPermits.tryAcquire()) {
                    log.warn("event=connection_rejected clientIp={} clientPort={} reason=server_busy", clientIp, clientPort);
                    sendServerBusyAndClose(clientSocket);
                    continue;
                }

                applySocketTuning(clientSocket);
                log.info("event=client_connection_accepted clientIp={} clientPort={} activeSessions={}.",
                        clientIp, clientPort, getActiveSessions());

                executor.submit(() -> {
                    try {
                        new ClientHandler(clientSocket).run();
                    } finally {
                        sessionPermits.release();
                        log.info("event=client_session_ended clientIp={} clientPort={} activeSessions={}.",
                                clientIp, clientPort, getActiveSessions());
                    }
                });
            }
        } catch (IOException e) {
            if (isRunning) {
                log.error("Network error while running the socket server.", e);
            } else {
                log.info("Socket server stopped.");
            }
        }
    }

    public void stop() {
        log.info("Stopping socket server...");
        isRunning = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            if (executor != null) {
                executor.shutdown();
                if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                    log.warn("Force shutting down worker threads...");
                    executor.shutdownNow();
                }
            }
            log.info("Socket server stopped.");
        } catch (Exception e) {
            log.error("Failed to stop socket server cleanly.", e);
        }
    }

    private void applySocketTuning(Socket socket) {
        try {
            int readTimeoutMs = AppConfig.getInt("server.socket.read_timeout_ms", 30_000);
            boolean keepAlive = AppConfig.getBoolean("server.socket.keep_alive", true);
            boolean tcpNoDelay = AppConfig.getBoolean("server.socket.tcp_no_delay", true);

            socket.setSoTimeout(readTimeoutMs);
            socket.setKeepAlive(keepAlive);
            socket.setTcpNoDelay(tcpNoDelay);
        } catch (Exception e) {
            log.debug("Failed to apply socket tuning.", e);
        }
    }

    private void sendServerBusyAndClose(Socket socket) {
        try {
            String json = "{\"status\":503,\"message\":\"Server is busy. Please retry later.\",\"data\":null}";
            SocketFrameProtocol.writeFrameUtf8(socket.getOutputStream(), json);
        } catch (Exception ignored) {
            // best-effort
        } finally {
            try {
                socket.close();
            } catch (Exception ignored) {
            }
        }
    }

    private int getActiveSessions() {
        return Math.max(0, AppConfig.getInt("server.max_concurrent_sessions", 500) - sessionPermits.availablePermits());
    }
}