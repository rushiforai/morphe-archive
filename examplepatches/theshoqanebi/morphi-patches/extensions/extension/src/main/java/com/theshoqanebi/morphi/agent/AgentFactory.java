package com.theshoqanebi.morphi.agent;

import android.app.Activity;
import android.app.AppComponentFactory;
import android.app.Application;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ContentProvider;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.util.Log;

/**
 * Keeps the app's own Application class out of the agent's process. Everywhere
 * else it passes every call on to the factory the app declared, if any.
 */
public final class AgentFactory extends AppComponentFactory {
    static final String PROCESS = ":morphi";

    private AppComponentFactory original;

    static boolean inAgentProcess() {
        String name = Application.getProcessName();
        return name != null && name.endsWith(PROCESS);
    }

    @Override
    public ClassLoader instantiateClassLoader(ClassLoader loader, ApplicationInfo info) {
        if (inAgentProcess()) return loader;
        return original(loader).instantiateClassLoader(loader, info);
    }

    @Override
    public Application instantiateApplication(ClassLoader loader, String name)
            throws InstantiationException, IllegalAccessException, ClassNotFoundException {
        if (inAgentProcess()) return new Application();
        return original(loader).instantiateApplication(loader, name);
    }

    @Override
    public Activity instantiateActivity(ClassLoader loader, String name, Intent intent)
            throws InstantiationException, IllegalAccessException, ClassNotFoundException {
        if (inAgentProcess()) return super.instantiateActivity(loader, name, intent);
        return original(loader).instantiateActivity(loader, name, intent);
    }

    @Override
    public BroadcastReceiver instantiateReceiver(ClassLoader loader, String name, Intent intent)
            throws InstantiationException, IllegalAccessException, ClassNotFoundException {
        if (inAgentProcess()) return super.instantiateReceiver(loader, name, intent);
        return original(loader).instantiateReceiver(loader, name, intent);
    }

    @Override
    public Service instantiateService(ClassLoader loader, String name, Intent intent)
            throws InstantiationException, IllegalAccessException, ClassNotFoundException {
        if (inAgentProcess()) return super.instantiateService(loader, name, intent);
        return original(loader).instantiateService(loader, name, intent);
    }

    @Override
    public ContentProvider instantiateProvider(ClassLoader loader, String name)
            throws InstantiationException, IllegalAccessException, ClassNotFoundException {
        if (inAgentProcess()) return super.instantiateProvider(loader, name);
        return original(loader).instantiateProvider(loader, name);
    }

    private synchronized AppComponentFactory original(ClassLoader loader) {
        if (original == null) {
            original = new AppComponentFactory();
            String name = originalName();
            if (name != null) {
                try {
                    original =
                            (AppComponentFactory)
                                    loader.loadClass(name).getDeclaredConstructor().newInstance();
                } catch (ReflectiveOperationException | ClassCastException e) {
                    // Android itself also continues with the default one.
                    Log.e(AgentProvider.TAG, "Cannot create " + name, e);
                }
            }
        }
        return original;
    }

    /** Rewritten by the patch when the app declares its own factory. */
    private static String originalName() {
        return null;
    }
}
