package com.every_bits.pr_13.bridge;

import com.every_bits.pr_13.bridge.PrEntry;

interface IPr13Bridge {
    const int PROTOCOL_VERSION = 1;

    const int ERROR_INVALID_ID = 1;
    const int ERROR_NOT_FOUND = 2;
    const int ERROR_NOT_READY = 3;
    const int ERROR_INTERNAL = 4;
    const int ERROR_OUTCOME_UNKNOWN = 5;

    int getProtocolVersion();
    List<PrEntry> listPrEntries();
    PrEntry getPrEntry(long id);
    PrEntry incrementPrEntry(long id);
}
