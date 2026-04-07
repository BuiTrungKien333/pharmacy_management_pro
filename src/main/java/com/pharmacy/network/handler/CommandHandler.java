package com.pharmacy.network.handler;

import com.pharmacy.network.CommandType;
import com.pharmacy.network.ResponsePacket;

import java.util.Set;

public interface CommandHandler {
    CommandType getCommandType();

    ResponsePacket handle(String payload, CommandContext context) throws Exception;

    default Set<String> requiredPermissions() {
        return Set.of();
    }
}

