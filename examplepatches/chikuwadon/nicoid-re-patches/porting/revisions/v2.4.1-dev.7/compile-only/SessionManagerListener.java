package com.google.android.gms.cast.framework;

public interface SessionManagerListener<T extends Session> {
    void onSessionStarting(T session);
    void onSessionStarted(T session, String id);
    void onSessionStartFailed(T session, int error);
    void onSessionEnding(T session);
    void onSessionEnded(T session, int error);
    void onSessionResuming(T session, String id);
    void onSessionResumed(T session, boolean suspended);
    void onSessionResumeFailed(T session, int error);
    void onSessionSuspended(T session, int reason);
}
