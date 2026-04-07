package com.pharmacy.network.handler;

import com.pharmacy.network.CommandType;
import com.pharmacy.network.ResponsePacket;

import java.util.Set;

public class GetAllMedicinesCommandHandler implements CommandHandler {

    @Override
    public CommandType getCommandType() {
        return CommandType.GET_ALL_MEDICINES;
    }

    @Override
    public ResponsePacket handle(String payload, CommandContext context) {
        ResponsePacket response = new ResponsePacket();
        response.setStatus(501);
        response.setMessage("GET_ALL_MEDICINES is not implemented yet.");
        response.setData(null);
        return response;
    }

    @Override
    public Set<String> requiredPermissions() {
        return Set.of("MEDICINE.READ");
    }
}

