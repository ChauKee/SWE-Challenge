package com.stee.itcp.swe.models;

import com.stee.itcp.swe.constants.ServiceError;


public class ServiceResult<T> {

    private T data;
    private ServiceError error;
    private String errorMessage;

    private ServiceResult(T data) {
       this(data, null, null);

    }

    private ServiceResult(ServiceError serviceError) {
        this(serviceError, serviceError.getMessage());
    }

    private ServiceResult(ServiceError serviceError, String errorMessage) {
        this(null, serviceError, errorMessage);
    }

    private ServiceResult(T data, ServiceError error, String errorMessage) {
        this.data = data;
        this.error = error;
        this.errorMessage = errorMessage;
    }

    public static <T> ServiceResult<T> success(T data) {
        return new ServiceResult<>(data);
    }

    public static <T> ServiceResult<T> failure(ServiceError serviceError) {
        return new ServiceResult<>(serviceError);
    }

    public static <T> ServiceResult<T> failure(ServiceError serviceError, String errorMessage) {
        return new ServiceResult<>(serviceError, errorMessage);
    }

    public T getData() {
        return data;
    }

    public ServiceError getError() {
        return error;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isSuccess() {
        return error == null;
    }

    public boolean isFailure() {
        return !isSuccess();
    }
}
