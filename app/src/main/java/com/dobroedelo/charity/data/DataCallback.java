package com.dobroedelo.charity.data;

public interface DataCallback<T> {
    void onSuccess(T result);
    void onError(String message);
}
