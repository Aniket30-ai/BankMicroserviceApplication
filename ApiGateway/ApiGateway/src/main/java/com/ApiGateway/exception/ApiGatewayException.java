package com.ApiGateway.exception;

import java.io.Serial;

public class ApiGatewayException extends  Exception{


    @Serial
    private static final long serialVersionUID = 1L;


    public ApiGatewayException(String message) {
        super(message);
    }
}
