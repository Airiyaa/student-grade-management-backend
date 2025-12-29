package com.xx.sgm.common;

import lombok.Getter;

@Getter
public class BizException extends RuntimeException {
    private final int code;

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }

    public BizException(ResponseCode code) {
        super(code.getMessage());
        this.code = code.getCode();
    }

    public BizException(ResponseCode code, String customMessage) {
        super(customMessage);
        this.code = code.getCode();
    }
}
