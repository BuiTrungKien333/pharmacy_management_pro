package com.pharmacy.network.handler;

import com.pharmacy.auth.AuthRuntime;
import com.pharmacy.auth.AuthService;
import com.pharmacy.auth.Session;
import com.pharmacy.dto.request.LoginRequest;
import com.pharmacy.dto.response.LoginResponse;
import com.pharmacy.network.CommandType;
import com.pharmacy.network.ResponsePacket;
import com.pharmacy.repository.AccountRepository;
import com.pharmacy.repository.AuthorizationRepository;
import tools.jackson.databind.ObjectMapper;

public class LoginCommandHandler implements CommandHandler {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final AuthService authService;

    public LoginCommandHandler() {
        this.authService = new AuthService(
                new AccountRepository(),
                new AuthorizationRepository(),
                AuthRuntime.SESSION_STORE
        );
    }

    @Override
    public CommandType getCommandType() {
        return CommandType.LOGIN;
    }

    @Override
    public ResponsePacket handle(String payload, CommandContext context) throws Exception {
        if (payload == null || payload.isBlank()) {
            ResponsePacket r = new ResponsePacket();
            r.setStatus(400);
            r.setMessage("Missing payload.");
            r.setData(null);
            return r;
        }

        LoginRequest request = MAPPER.readValue(payload, LoginRequest.class);
        Session session = authService.login(request);
        if (session == null) {
            ResponsePacket r = new ResponsePacket();
            r.setStatus(401);
            r.setMessage("Invalid credentials or account locked.");
            r.setData(null);
            return r;
        }

        LoginResponse response = new LoginResponse(session.token(), session.expiresAtMs());
        ResponsePacket r = new ResponsePacket();
        r.setStatus(200);
        r.setMessage("Login successful.");
        r.setData(MAPPER.writeValueAsString(response));
        return r;
    }
}

