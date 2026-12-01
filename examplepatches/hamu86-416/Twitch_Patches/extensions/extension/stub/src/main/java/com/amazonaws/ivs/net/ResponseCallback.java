package com.amazonaws.ivs.net;

public interface ResponseCallback {
    void onError(Exception exc);

    void onResponse(Response response);
}
