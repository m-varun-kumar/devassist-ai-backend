package com.devassist.dto;




public class ChatRequest {
    private String message;
    private String type;
    public ChatRequest(){

    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
