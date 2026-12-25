package com.hfbauman.morphe.extension.hotwired;

import androidx.annotation.NonNull;
import androidx.car.app.CarAppService;
import androidx.car.app.Session;
import androidx.car.app.validation.HostValidator;

/**
 * Android Auto CarAppService entry point for HotWired heated gear.
 */
public class HotWiredCarAppService extends CarAppService {

    @NonNull
    @Override
    public HostValidator createHostValidator() {
        // Allow all hosts (Android Auto, DHU, AA Wireless, etc.) without requiring an XML allowlist resource.
        return HostValidator.ALLOW_ALL_HOSTS_VALIDATOR;
    }

    @NonNull
    @Override
    public Session onCreateSession() {
        return new HotWiredSession();
    }
}
