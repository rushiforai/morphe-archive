package com.theshoqanebi.morphi.agent;

import java.io.IOException;

final class HttpFailure extends IOException {
    final String code;

    HttpFailure(String code) {
        super(code);
        this.code = code;
    }
}
