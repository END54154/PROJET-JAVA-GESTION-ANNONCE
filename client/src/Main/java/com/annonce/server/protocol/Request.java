package com.annonce.server.protocol;

import java.io.Serializable;

public class Request implements Serializable {
    private static final long serialVersionUID = 1L;

    private CommandType type;
    private Object payload;
    private com.annonce.model.Utilisateur requester;

    public Request() {
    }

    public Request(CommandType type, Object payload) {
        this.type = type;
        this.payload = payload;
    }

    public Request(CommandType type, Object payload, com.annonce.model.Utilisateur requester) {
        this.type = type;
        this.payload = payload;
        this.requester = requester;
    }

    public CommandType getType() {
        return type;
    }

    public void setType(CommandType type) {
        this.type = type;
    }

    public Object getPayload() {
        return payload;
    }

    public void setPayload(Object payload) {
        this.payload = payload;
    }

    public com.annonce.model.Utilisateur getRequester() {
        return requester;
    }

    public void setRequester(com.annonce.model.Utilisateur requester) {
        this.requester = requester;
    }
}
