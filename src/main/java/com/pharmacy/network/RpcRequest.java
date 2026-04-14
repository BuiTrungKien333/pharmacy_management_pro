package com.pharmacy.network;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.io.Serializable;

@AllArgsConstructor
@Getter
public class RpcRequest implements Serializable {
    private static final long serialVersionUID = 1L;
    private String serviceName; // Service name (e.g., "AppService")
    private String methodName;  // Method name
    private Class<?>[] parameterTypes; // Data types of parameters
    private Object[] parameters; // Actual parameter values
}
