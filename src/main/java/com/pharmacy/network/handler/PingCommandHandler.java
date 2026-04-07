package com.pharmacy.network.handler;

import com.pharmacy.network.CommandType;
import com.pharmacy.network.ResponsePacket;

public class PingCommandHandler implements CommandHandler {

    @Override
    public CommandType getCommandType() {
        return CommandType.PING;
    }

    @Override
    public ResponsePacket handle(String payload, CommandContext context) {
        ResponsePacket response = new ResponsePacket();
        response.setStatus(200);
        response.setMessage("PONG - Server is healthy.");
        response.setData(null);
        return response;
    }
}

