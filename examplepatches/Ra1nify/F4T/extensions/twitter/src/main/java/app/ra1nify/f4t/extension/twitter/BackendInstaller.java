package app.ra1nify.f4t.extension.twitter;

/**
 * Installs the stock backend provider once the host supplies an active account.
 * Kept separate from HarpyAccount so account resolution stays host-light.
 */
final class BackendInstaller {

    private BackendInstaller() {
    }

    static synchronized void ensureInstalled() {
        if (!app.ra1nify.f4t.extension.twitter.backend.HarpyLoginTransport.isReady()) {
            app.ra1nify.f4t.extension.twitter.backend.HarpyLoginTransport.install(
                    new app.ra1nify.f4t.extension.twitter.stock.StockLoginTransport());
        }
        if (app.ra1nify.f4t.extension.twitter.backend.HarpyBackend.isInstalled()) return;
        app.ra1nify.f4t.extension.twitter.backend.HarpyBackend.install(
                new app.ra1nify.f4t.extension.twitter.stock.StockHarpyBackend(
                        new app.ra1nify.f4t.extension.twitter.stock.StockHarpyBackend.ActiveUserProvider() {
                            @Override
                            public long getActiveUserId() {
                                long uid = HarpyAccount.readActiveUserId(HarpyAccount.getAppContext());
                                return uid > 0L ? uid : HarpyAccount.getActiveUserIdValue();
                            }

                            @Override
                            public boolean isHidePromotedEnabled() {
                                android.content.Context ctx = HarpyAccount.getAppContext();
                                if (ctx == null) return true;
                                try {
                                    return ctx.getSharedPreferences("f4t_harpy",
                                            android.content.Context.MODE_PRIVATE)
                                            .getBoolean("hidePromoted", true);
                                } catch (Throwable ignored) {
                                    return true;
                                }
                            }
                        },
                        new app.ra1nify.f4t.extension.twitter.backend.BackendServices.DmService() {
                            private final java.util.Map<app.ra1nify.f4t.extension.twitter.backend.BackendServices.DmService.ConversationsListener, app.ra1nify.f4t.extension.twitter.MessagesModel.Listener> listenerWrappers =
                                    new java.util.HashMap<>();

                            @Override
                            public boolean isReady() {
                                return XChatBridge.isReady();
                            }

                            @Override
                            public void triggerSync() {
                                XChatBridge.triggerSync();
                            }

                            @Override
                            public java.util.List<app.ra1nify.f4t.extension.twitter.MessagesModel.Conversation> getConversations() {
                                return MessagesModel.getConversations();
                            }

                            @Override
                            public void addConversationsListener(
                                    final app.ra1nify.f4t.extension.twitter.backend.BackendServices.DmService.ConversationsListener listener) {
                                if (listener == null) return;
                                app.ra1nify.f4t.extension.twitter.MessagesModel.Listener wrapper;
                                synchronized (listenerWrappers) {
                                    if (listenerWrappers.containsKey(listener)) return;
                                    wrapper = new app.ra1nify.f4t.extension.twitter.MessagesModel.Listener() {
                                        @Override
                                        public void onConversationsChanged(
                                                java.util.List<app.ra1nify.f4t.extension.twitter.MessagesModel.Conversation> conversations) {
                                            listener.onConversationsChanged(conversations);
                                        }
                                    };
                                    listenerWrappers.put(listener, wrapper);
                                }
                                MessagesModel.addListener(wrapper);
                            }

                            @Override
                            public void removeConversationsListener(
                                    app.ra1nify.f4t.extension.twitter.backend.BackendServices.DmService.ConversationsListener listener) {
                                if (listener == null) return;
                                app.ra1nify.f4t.extension.twitter.MessagesModel.Listener wrapper;
                                synchronized (listenerWrappers) {
                                    wrapper = listenerWrappers.remove(listener);
                                }
                                if (wrapper != null) MessagesModel.removeListener(wrapper);
                            }

                            @Override
                            public void markRead(String conversationId) {
                                MessagesModel.markRead(conversationId);
                            }

                            @Override
                            public void appendOptimisticMessage(
                                    String conversationId,
                                    app.ra1nify.f4t.extension.twitter.MessagesModel.Message message) {
                                MessagesModel.appendOptimisticMessage(conversationId, message);
                            }

                            @Override
                            public app.ra1nify.f4t.extension.twitter.MessagesModel.Conversation ensureConversation(
                                    app.ra1nify.f4t.extension.twitter.MessagesModel.Conversation seed) {
                                return MessagesModel.ensureConversation(seed);
                            }

                            @Override
                            public void clearConversations() {
                                MessagesModel.clearConversations();
                            }

                            @Override
                            public void loadOlderMessages(
                                    android.content.Context context, String conversationId,
                                    long beforeTimestampMs,
                                    app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<
                                            java.util.List<app.ra1nify.f4t.extension.twitter.MessagesModel.Message>> callback) {
                                DmStore.loadOlderMessages(context, conversationId,
                                        beforeTimestampMs, 0L, 200, callback);
                            }

                            @Override
                            public void loadOlderMessages(
                                    android.content.Context context, String conversationId,
                                    long beforeTimestampMs, long beforeSequenceNumber,
                                    app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<
                                            java.util.List<app.ra1nify.f4t.extension.twitter.MessagesModel.Message>> callback) {
                                DmStore.loadOlderMessages(context, conversationId,
                                        beforeTimestampMs, beforeSequenceNumber, 200, callback);
                            }

                            @Override
                            public void refresh(android.content.Context context) {
                                DmStore.refresh(context);
                            }

                            @Override
                            public String resolveUserId(android.content.Context context) {
                                return DmStore.resolveUserId(context);
                            }

                            @Override
                            public String canonicalOneToOneId(String myUserId, String peerUserId) {
                                return XChatBridge.canonicalOneToOneId(myUserId, peerUserId);
                            }

                            @Override
                            public void resolveEncryptedMedia(android.content.Context context,
                                                              String conversationId,
                                                              app.ra1nify.f4t.extension.twitter.MessagesModel.Message message,
                                                              app.ra1nify.f4t.extension.twitter.MessagesModel.Attachment attachment,
                                                              final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<String> callback) {
                                XChatBridge.resolveEncryptedMedia(context, conversationId, message,
                                        attachment, new XChatBridge.MediaCallback() {
                                            @Override
                                            public void onResolved(String localPath) {
                                                if (callback == null) return;
                                                if (localPath != null && !localPath.isEmpty()) {
                                                    callback.onSuccess(localPath);
                                                } else {
                                                    callback.onError(app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error.of(
                                                            app.ra1nify.f4t.extension.twitter.backend.BackendTypes.ErrorKind.NOT_FOUND,
                                                            "encrypted media unavailable"));
                                                }
                                            }
                                        });
                            }

                            @Override
                            public void sendText(String conversationId, String text,
                                                 final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<Boolean> callback) {
                                XChatBridge.sendText(conversationId, text, new XChatBridge.BoolCallback() {
                                    @Override
                                    public void onResult(boolean ok, String detail) {
                                        if (callback == null) return;
                                        if (ok) {
                                            callback.onSuccess(Boolean.TRUE);
                                        } else {
                                            callback.onError(app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error.of(
                                                    app.ra1nify.f4t.extension.twitter.backend.BackendTypes.ErrorKind.SERVER,
                                                    detail != null ? detail : "send_failed"));
                                        }
                                    }
                                });
                            }

                            @Override
                            public void sendMedia(android.content.Context context, String conversationId,
                                                  android.net.Uri uri, String mimeType, String caption,
                                                  final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<Boolean> callback) {
                                XChatBridge.sendMedia(context, conversationId, uri, mimeType, caption,
                                        new XChatBridge.BoolCallback() {
                                            @Override
                                            public void onResult(boolean ok, String detail) {
                                                if (callback == null) return;
                                                if (ok) {
                                                    callback.onSuccess(Boolean.TRUE);
                                                } else {
                                                    callback.onError(app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error.of(
                                                            app.ra1nify.f4t.extension.twitter.backend.BackendTypes.ErrorKind.SERVER,
                                                            detail != null ? detail : "send_media_failed"));
                                                }
                                            }
                                        });
                            }

                            @Override
                            public void markRead(String conversationId, long sequenceNumber) {
                                XChatBridge.markReadOnServer(conversationId, sequenceNumber);
                            }

                            @Override
                            public void fetchSecurityStatus(
                                    android.content.Context context,
                                    final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<
                                            MessagesModel.SecurityStatus> callback) {
                                if (callback == null) return;
                                XChatBridge.fetchSecurityStatus(context,
                                        new XChatBridge.SecurityStatusCallback() {
                                            @Override
                                            public void onResult(MessagesModel.SecurityStatus status) {
                                                callback.onSuccess(status);
                                            }
                                        });
                            }

                            @Override
                            public void recoverKeyWithPin(
                                    String pin,
                                    final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<
                                            MessagesModel.KeyRecoveryResult> callback) {
                                if (callback == null) return;
                                XChatBridge.recoverKeyWithPin(pin,
                                        new XChatBridge.KeyRecoveryCallback() {
                                            @Override
                                            public void onResult(MessagesModel.KeyRecoveryResult result) {
                                                callback.onSuccess(result);
                                            }
                                        });
                            }

                            @Override
                            public void fetchSafetyNumber(
                                    android.content.Context context, String peerUserId,
                                    final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<
                                            MessagesModel.SafetyNumberResult> callback) {
                                if (callback == null) return;
                                XChatBridge.fetchSafetyNumber(context, peerUserId,
                                        new XChatBridge.SafetyNumberCallback() {
                                            @Override
                                            public void onResult(MessagesModel.SafetyNumberResult result) {
                                                callback.onSuccess(result);
                                            }
                                        });
                            }

                            @Override
                            public void setPeerVerified(
                                    String peerUserId, boolean verified,
                                    final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<Boolean> callback) {
                                XChatBridge.setPeerVerified(peerUserId, verified,
                                        new XChatBridge.BoolCallback() {
                                            @Override
                                            public void onResult(boolean ok, String detail) {
                                                if (callback == null) return;
                                                if (ok) {
                                                    callback.onSuccess(Boolean.TRUE);
                                                } else {
                                                    callback.onError(app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error.of(
                                                            app.ra1nify.f4t.extension.twitter.backend.BackendTypes.ErrorKind.SERVER,
                                                            detail != null ? detail : "verify_failed"));
                                                }
                                            }
                                        });
                            }

                            @Override
                            public void startCall(
                                    String conversationId, String peerUserId, boolean audioOnly,
                                    final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<Boolean> callback) {
                                XChatBridge.startCall(conversationId, peerUserId, audioOnly,
                                        new XChatBridge.BoolCallback() {
                                            @Override
                                            public void onResult(boolean ok, String detail) {
                                                if (callback == null) return;
                                                if (ok) {
                                                    callback.onSuccess(Boolean.TRUE);
                                                } else {
                                                    callback.onError(app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error.of(
                                                            app.ra1nify.f4t.extension.twitter.backend.BackendTypes.ErrorKind.SERVER,
                                                            detail != null ? detail : "call_failed"));
                                                }
                                            }
                                        });
                            }
                        }));
    }
}
