package com.google.android.gms.cast.framework;

public final class SessionManager {
    public CastSession getCurrentCastSession() { return null; }
    public void endCurrentSession(boolean stopCasting) {}
    public <T extends Session> void addSessionManagerListener(SessionManagerListener<T> listener, Class<T> type) {}
    public <T extends Session> void removeSessionManagerListener(SessionManagerListener<T> listener, Class<T> type) {}
}
