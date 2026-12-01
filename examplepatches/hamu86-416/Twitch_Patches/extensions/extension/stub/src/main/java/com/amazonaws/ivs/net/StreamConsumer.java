package com.amazonaws.ivs.net;

interface StreamConsumer {
    void consume(ReadCallback readCallback);
}
