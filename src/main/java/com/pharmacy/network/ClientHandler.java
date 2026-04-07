package com.pharmacy.network;

import com.pharmacy.config.AppConfig;
import com.pharmacy.auth.AuthRuntime;
import com.pharmacy.auth.Session;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.JsonNode;
import lombok.extern.slf4j.Slf4j;

import com.pharmacy.network.handler.CommandContext;
import com.pharmacy.network.handler.CommandHandler;
import com.pharmacy.network.handler.CommandHandlerRegistry;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

@Slf4j
public class ClientHandler implements Runnable {

    private final Socket clientSocket;
    private static final CommandHandlerRegistry HANDLER_REGISTRY = new CommandHandlerRegistry();

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final int MAX_FRAME_BYTES = AppConfig.getInt("server.protocol.max_frame_bytes", 262_144);

    public ClientHandler(Socket socket) {
        this.clientSocket = socket;
    }

    @Override
    public void run() {
        String clientIp = clientSocket.getInetAddress().getHostAddress();
        int clientPort = clientSocket.getPort();
        try (InputStream rawIn = clientSocket.getInputStream();
             OutputStream rawOut = clientSocket.getOutputStream();
             BufferedInputStream in = new BufferedInputStream(rawIn);
             BufferedOutputStream out = new BufferedOutputStream(rawOut)) {

            log.info("event=client_session_start clientIp={} clientPort={}", clientIp, clientPort);

            while (true) {
                final byte[] frameBytes;
                try {
                    frameBytes = SocketFrameProtocol.readFrame(in, MAX_FRAME_BYTES);
                } catch (EOFException e) {
                    log.debug("event=client_eof clientIp={} clientPort={}", clientIp, clientPort);
                    break;
                } catch (IOException e) {
                    if (isFrameTooLargeMessage(e)) {
                        log.warn("event=request_rejected clientIp={} clientPort={} reason=frame_too_large errorMessage={}",
                                clientIp, clientPort, e.getMessage());
                        sendError(out, 413, "Request entity too large.");
                    } else {
                        log.warn("event=frame_read_failed clientIp={} clientPort={} errorMessage={}",
                                clientIp, clientPort, e.getMessage());
                    }
                    break;
                }

                String inputJson = new String(frameBytes, StandardCharsets.UTF_8);

                if (log.isDebugEnabled()) {
                    String preview = inputJson.length() > 512 ? inputJson.substring(0, 512) + "..." : inputJson;
                    log.debug("event=request_received clientIp={} clientPort={} preview={}", clientIp, clientPort, preview);
                }

                try {
                    JsonNode root = OBJECT_MAPPER.readTree(inputJson);
                    JsonNode typeNode = root.get("type");
                    if (typeNode == null || typeNode.isNull()) {
                        sendError(out, 400, "Missing required field: type");
                        continue;
                    }

                    CommandType commandType;
                    try {
                        commandType = CommandType.valueOf(typeNode.asString());
                    } catch (IllegalArgumentException ex) {
                        sendError(out, 400, "Invalid command type: " + typeNode.asString());
                        continue;
                    }

                    JsonNode payloadNode = root.get("payload");
                    String payload = RequestPayloadCodec.toPayloadString(payloadNode, OBJECT_MAPPER);

                    CommandHandler handler = HANDLER_REGISTRY.getHandler(commandType);
                    ResponsePacket response;
                    if (handler == null) {
                        response = new ResponsePacket();
                        response.setStatus(404);
                        response.setMessage("Unknown action: " + commandType);
                        response.setData(null);
                    } else {
                        // Authorization middleware (RBAC)
                        if (!handler.requiredPermissions().isEmpty()) {
                            JsonNode tokenNode = root.get("token");
                            String token = (tokenNode != null && !tokenNode.isNull()) ? tokenNode.asString() : null;
                            Session session = AuthRuntime.SESSION_STORE.getValidSession(token);
                            if (session == null) {
                                sendError(out, 401, "Unauthorized.");
                                continue;
                            }

                            boolean allowed = true;
                            for (String perm : handler.requiredPermissions()) {
                                if (session.permissions() == null || !session.permissions().contains(perm)) {
                                    allowed = false;
                                    break;
                                }
                            }

                            if (!allowed) {
                                sendError(out, 403, "Forbidden.");
                                continue;
                            }
                        }

                        CommandContext context = new CommandContext(clientIp, clientPort);
                        response = handler.handle(payload, context);
                    }

                    String jsonResponse = OBJECT_MAPPER.writeValueAsString(response);
                    SocketFrameProtocol.writeFrameUtf8(out, jsonResponse);

                    if (log.isDebugEnabled()) {
                        log.debug("event=response_sent clientIp={} clientPort={} commandType={} status={}",
                                clientIp, clientPort, commandType, response.getStatus());
                    }
                } catch (Exception parseEx) {
                    log.debug("event=request_handling_failed clientIp={} clientPort={} errorMessage={}",
                            clientIp, clientPort, parseEx.getMessage());
                    sendError(out, 400, "Invalid request format.");
                }
            }
        } catch (Exception e) {
            log.warn("event=client_connection_terminated clientIp={} clientPort={}",
                    clientIp, clientPort, e);
        } finally {
            try {
                clientSocket.close();
            } catch (Exception e) {
                log.debug("event=client_socket_close_failed errorMessage={}", e.getMessage());
            }
        }
    }

    private static boolean isFrameTooLargeMessage(IOException e) {
        String m = e.getMessage();
        return m != null && m.contains("Frame too large");
    }

    private void sendError(OutputStream out, int status, String message) throws IOException {
        ResponsePacket response = new ResponsePacket();
        response.setStatus(status);
        response.setMessage(message);
        response.setData(null);
        SocketFrameProtocol.writeFrameUtf8(out, OBJECT_MAPPER.writeValueAsString(response));
    }
}
