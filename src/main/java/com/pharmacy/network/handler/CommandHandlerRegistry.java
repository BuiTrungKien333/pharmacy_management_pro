package com.pharmacy.network.handler;

import com.pharmacy.network.CommandType;

import java.util.EnumMap;
import java.util.Map;

public class CommandHandlerRegistry {

    private final Map<CommandType, CommandHandler> handlers;

    public CommandHandlerRegistry() {
        this.handlers = new EnumMap<>(CommandType.class);
        register(new PingCommandHandler());
        register(new LoginCommandHandler());
        register(new GetAllMedicinesCommandHandler());
    }

    private void register(CommandHandler handler) {
        handlers.put(handler.getCommandType(), handler);
    }

    public CommandHandler getHandler(CommandType commandType) {
        return handlers.get(commandType);
    }
}

