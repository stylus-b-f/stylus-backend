package org.educational.stylus.app.api.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import org.educational.stylus.app.enums.ErrorCode;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
public class ApiResponse<T> {

    private ErrorCode errorCode;
    private String message;
    private T result;

    public ApiResponse() {}

    public ApiResponse(ErrorCode errorCode, String message, T result) {
        this.errorCode = errorCode;
        this.message = message;
        this.result = result;
    }
}
