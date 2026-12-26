package com.caltcoder.snapchat;

import android.app.Activity;
import android.app.Application;
import android.app.AppComponentFactory;
import android.content.BroadcastReceiver;
import android.content.ContentProvider;
import android.content.Intent;
import android.app.Service;
import android.os.Build;

/**
 * Android ComponentFactory injected into AndroidManifest.xml.
 * Executes prior to Application.onCreate or any ContentProvider initialization,
 * ensuring Argos and security checks always see spoofed signatures.
 */
public final class SnapAppComponentFactory extends AppComponentFactory {
    private static volatile boolean initialized = false;

    private static void ensureInit() {
        if (!initialized) {
            synchronized (SnapAppComponentFactory.class) {
                if (!initialized) {
                    SignatureSpoof.init();
                    initialized = true;
                }
            }
        }
    }

    public SnapAppComponentFactory() {
        super();
        ensureInit();
    }

    @Override
    public Application instantiateApplication(ClassLoader cl, String className)
            throws ClassNotFoundException, IllegalAccessException, InstantiationException {
        ensureInit();
        Application app = super.instantiateApplication(cl, className);
        Features.attach(app);
        return app;
    }

    @Override
    public Activity instantiateActivity(ClassLoader cl, String className, Intent intent)
            throws ClassNotFoundException, IllegalAccessException, InstantiationException {
        ensureInit();
        return super.instantiateActivity(cl, className, intent);
    }

    @Override
    public ContentProvider instantiateProvider(ClassLoader cl, String className)
            throws ClassNotFoundException, IllegalAccessException, InstantiationException {
        ensureInit();
        return super.instantiateProvider(cl, className);
    }

    @Override
    public Service instantiateService(ClassLoader cl, String className, Intent intent)
            throws ClassNotFoundException, IllegalAccessException, InstantiationException {
        ensureInit();
        return super.instantiateService(cl, className, intent);
    }

    @Override
    public BroadcastReceiver instantiateReceiver(ClassLoader cl, String className, Intent intent)
            throws ClassNotFoundException, IllegalAccessException, InstantiationException {
        ensureInit();
        return super.instantiateReceiver(cl, className, intent);
    }
}
