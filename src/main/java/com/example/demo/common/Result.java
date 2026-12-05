package com.example.demo.common;


public class Result<T> {
    private int code;
    private String message;
    private T data;

    public Result(int code, String message, T data){
                this.code = code;
                this.message = message;
                this.data = data;
    }

    public int getCode(){
        return code;
    }
    public String getMessage(){
        return message;
    }
    public T getData(){
        return data;
    }

    public static <T> Result<T> ok(T data){
        return new Result<>(200, "ok", data);
    }

    public static <T> Result<T> error(int code, String message){
        return new Result<T>(code, message, null);
    }
}
