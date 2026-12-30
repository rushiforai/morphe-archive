package app.ra1nify.f4t.extension.twitter;

/**
 * Installs the stock backend provider once the host supplies an active account.
 * Kept separate from HarpyAccount so account resolution stays host-light.
 */
final class BackendInstaller {

    private static final String TAG = "F4THarpy";
    private static final String HOST_SPEC_ASSET = "harpy_host_spec.txt";
    private static volatile boolean hostSpecLoaded;

    private BackendInstaller() {
    }

    /** Loads patch-emitted host class specs and wires app-scoped stock contexts. */
    static void bootstrap(android.content.Context context) {
        android.content.Context appCtx = null;
        if (context != null) {
            android.content.Context resolvedApp = context.getApplicationContext();
            appCtx = resolvedApp != null ? resolvedApp : context;
        }
        if (appCtx != null) {
            ensureHostSpecLoaded(appCtx);
            app.ra1nify.f4t.extension.twitter.stock.StockMediaUploader.setAppContext(appCtx);
            app.ra1nify.f4t.extension.twitter.stock.StockLoginAuth.setAppContext(appCtx);
        }
        ensureInstalled();
    }

    static void ensureHostSpecLoaded(android.content.Context context) {
        if (hostSpecLoaded || context == null) return;
        synchronized (BackendInstaller.class) {
            if (hostSpecLoaded) return;
            android.content.Context resolvedApp = context.getApplicationContext();
            android.content.Context ctx = resolvedApp != null ? resolvedApp : context;
            java.io.BufferedReader reader = null;
            int entries = 0;
            try {
                java.io.InputStream is = ctx.getAssets().open(HOST_SPEC_ASSET);
                reader = new java.io.BufferedReader(new java.io.InputStreamReader(is, "UTF-8"));
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.isEmpty()) continue;
                    int eq = line.indexOf('=');
                    if (eq <= 0 || eq >= line.length() - 1) continue;
                    String key = line.substring(0, eq).trim();
                    String value = line.substring(eq + 1).trim();
                    if (key.isEmpty() || value.isEmpty()) continue;
                    if ("createPost".equals(key)) {
                        app.ra1nify.f4t.extension.twitter.stock.OperationIdRegistry
                                .registerClassName("createPost", value);
                        entries++;
                    } else if ("graphqlRepo".equals(key)) {
                        app.ra1nify.f4t.extension.twitter.stock.StockUserGraph
                                .setGraphqlRepoClassName(value);
                        entries++;
                    } else if ("graphql".equals(key)) {
                        app.ra1nify.f4t.extension.twitter.stock.OperationIdRegistry
                                .registerPackedSpec(value);
                        entries++;
                    } else if ("xchat".equals(key)) {
                        XChatBridge.registerClasses(value);
                        entries++;
                    }
                }
                if (app.ra1nify.f4t.extension.twitter.stock.OperationIdRegistry
                        .registeredCount() > 0) {
                    hostSpecLoaded = true;
                    android.util.Log.i(TAG, "loaded " + HOST_SPEC_ASSET
                            + " sections=" + entries
                            + " ops=" + app.ra1nify.f4t.extension.twitter.stock
                            .OperationIdRegistry.registeredCount());
                } else {
                    android.util.Log.w(TAG, HOST_SPEC_ASSET + " contained no GraphQL ops");
                }
            } catch (Throwable t) {
                android.util.Log.w(TAG, "failed to load " + HOST_SPEC_ASSET, t);
            } finally {
                if (reader != null) {
                    try {
                        reader.close();
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
    }

    static synchronized void ensureInstalled() {
        ensureHostSpecLoaded(HarpyAccount.getAppContext());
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
                            public java.util.List<app.ra1nify.f4t.extension.twitter.MessagesModel.Conversation> getArchivedConversations() {
                                return DmStore.loadArchivedConversations(
                                        HarpyAccount.getAppContext());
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

                                        @Override
                                        public void onLoadError(String reason) {
                                            listener.onLoadError(reason);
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
                            public void createPasscode(
                                    String pin,
                                    final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<Boolean> callback) {
                                if (callback == null) return;
                                XChatBridge.createPasscode(pin,
                                        boolAdapter(callback, "create_passcode_failed"));
                            }

                            @Override
                            public void resetPasscode(
                                    final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<Boolean> callback) {
                                if (callback == null) return;
                                try {
                                    runXChatMutation("resetPasscode", "xchat_reset_passcode",
                                            new org.json.JSONObject(), callback);
                                } catch (Throwable t) {
                                    callback.onError(app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error.of(
                                            app.ra1nify.f4t.extension.twitter.backend.BackendTypes.ErrorKind.UNKNOWN,
                                            t.getMessage()));
                                }
                            }

                            @Override
                            public void deleteLocalKeys(
                                    final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<Boolean> callback) {
                                if (callback == null) return;
                                XChatBridge.deleteLocalKeys(
                                        boolAdapter(callback, "delete_local_keys_failed"));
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
                                        boolAdapter(callback, "call_failed"));
                            }

                            @Override
                            public void acceptMessageRequest(
                                    String conversationId,
                                    final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<Boolean> callback) {
                                XChatBridge.handleMessageRequest(conversationId, "b",
                                        boolAdapter(callback, "accept_request_failed"));
                            }

                            @Override
                            public void deleteMessageRequest(
                                    String conversationId,
                                    final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<Boolean> callback) {
                                XChatBridge.handleMessageRequest(conversationId, "a",
                                        boolAdapter(callback, "delete_request_failed"));
                            }

                            @Override
                            public void blockMessageRequest(
                                    String conversationId,
                                    final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<Boolean> callback) {
                                XChatBridge.handleMessageRequest(conversationId, "c",
                                        boolAdapter(callback, "block_request_failed"));
                            }

                            @Override
                            public void pinMessage(
                                    String conversationId, long sequenceNumber, boolean isEdit,
                                    final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<Boolean> callback) {
                                XChatBridge.pinMessage(conversationId, sequenceNumber, isEdit,
                                        boolAdapter(callback, "pin_message_failed"));
                            }

                            @Override
                            public void unpinMessage(
                                    String conversationId, long sequenceNumber,
                                    final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<Boolean> callback) {
                                XChatBridge.unpinMessage(conversationId, sequenceNumber,
                                        boolAdapter(callback, "unpin_message_failed"));
                            }

                            @Override
                            public void addReaction(
                                    String conversationId, long sequenceNumber, String emoji,
                                    final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<Boolean> callback) {
                                XChatBridge.addReaction(conversationId, sequenceNumber, emoji,
                                        boolAdapter(callback, "add_reaction_failed"));
                            }

                            @Override
                            public void removeReaction(
                                    String conversationId, long sequenceNumber, String emoji,
                                    final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<Boolean> callback) {
                                XChatBridge.removeReaction(conversationId, sequenceNumber, emoji,
                                        boolAdapter(callback, "remove_reaction_failed"));
                            }

                            @Override
                            public void sendReplyText(
                                    String conversationId, String text,
                                    MessagesModel.Message replyTarget,
                                    final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<Boolean> callback) {
                                XChatBridge.sendReplyText(conversationId, text, replyTarget,
                                        boolAdapter(callback, "reply_failed"));
                            }

                            @Override
                            public void forwardMessage(
                                    android.content.Context context, String targetConversationId,
                                    MessagesModel.Message message,
                                    final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<Boolean> callback) {
                                XChatBridge.forwardMessage(context, targetConversationId, message,
                                        boolAdapter(callback, "forward_failed"));
                            }

                            @Override
                            public void fetchReadReceipts(
                                    final String conversationId, final long sequenceNumber,
                                    final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<
                                            java.util.List<app.ra1nify.f4t.extension.twitter.backend.BackendTypes.DmReadReceipt>> callback) {
                                if (callback == null) return;
                                final long uid = HarpyAccount.readActiveUserId(HarpyAccount.getAppContext());
                                app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.runBackground(
                                        new Runnable() {
                                            @Override
                                            public void run() {
                                                try {
                                                    org.json.JSONObject vars = new org.json.JSONObject();
                                                    vars.put("conversation_id", conversationId != null ? conversationId : "");
                                                    vars.put("sequence_id", String.valueOf(sequenceNumber));
                                                    app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.HttpJsonResult res =
                                                            app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.executeGraphqlPostRead(
                                                                    uid, "getMessageReadTimestamps", vars);
                                                    if (!res.ok) {
                                                        app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.postError(
                                                                callback,
                                                                app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.toBackendError(res));
                                                        return;
                                                    }
                                                    app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.postSuccess(
                                                            callback,
                                                            app.ra1nify.f4t.extension.twitter.stock.TwitterJsonParser.parseDmReadReceipts(res.json));
                                                } catch (Throwable t) {
                                                    app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.postError(
                                                            callback,
                                                            app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error.of(
                                                                    app.ra1nify.f4t.extension.twitter.backend.BackendTypes.ErrorKind.UNKNOWN,
                                                                    t.getMessage()));
                                                }
                                            }
                                        });
                            }

                            @Override
                            public void setConversationMuted(
                                    final String conversationId, final boolean muted,
                                    final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<Boolean> callback) {
                                final long uid = HarpyAccount.readActiveUserId(HarpyAccount.getAppContext());
                                app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.runBackground(
                                        new Runnable() {
                                            @Override
                                            public void run() {
                                                try {
                                                    org.json.JSONArray ids = new org.json.JSONArray();
                                                    ids.put(conversationId != null ? conversationId : "");
                                                    org.json.JSONObject vars = new org.json.JSONObject();
                                                    vars.put("conversationIds", ids);
                                                    vars.put("action_signatures", org.json.JSONObject.NULL);
                                                    String op = muted ? "muteConversation" : "unmuteConversation";
                                                    String field = muted ? "xchat_mute_conversation" : "xchat_unmute_conversation";
                                                    app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.HttpJsonResult res =
                                                            app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.executeGraphqlPost(
                                                                    uid, op, vars);
                                                    boolean ok = res.ok && app.ra1nify.f4t.extension.twitter.stock.TwitterJsonParser.isXChatMutationOk(res.json, field);
                                                    if (ok) {
                                                        app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.postSuccess(callback, Boolean.TRUE);
                                                    } else {
                                                        app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.postError(
                                                                callback,
                                                                app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.toBackendError(res));
                                                    }
                                                } catch (Throwable t) {
                                                    app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.postError(
                                                            callback,
                                                            app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error.of(
                                                                    app.ra1nify.f4t.extension.twitter.backend.BackendTypes.ErrorKind.UNKNOWN,
                                                                    t.getMessage()));
                                                }
                                            }
                                        });
                            }

                            @Override
                            public void fetchChatThemes(
                                    final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<
                                            java.util.List<app.ra1nify.f4t.extension.twitter.backend.BackendTypes.ChatThemeItem>> callback) {
                                if (callback == null) return;
                                final long uid = HarpyAccount.readActiveUserId(HarpyAccount.getAppContext());
                                app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.runBackground(
                                        new Runnable() {
                                            @Override
                                            public void run() {
                                                try {
                                                    app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.HttpJsonResult res =
                                                            app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.executeGraphqlPostRead(
                                                                    uid, "getChatThemes", new org.json.JSONObject());
                                                    if (!res.ok) {
                                                        app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.postError(
                                                                callback,
                                                                app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.toBackendError(res));
                                                        return;
                                                    }
                                                    app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.postSuccess(
                                                            callback,
                                                            app.ra1nify.f4t.extension.twitter.stock.TwitterJsonParser.parseChatThemes(res.json));
                                                } catch (Throwable t) {
                                                    app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.postError(
                                                            callback,
                                                            app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error.of(
                                                                    app.ra1nify.f4t.extension.twitter.backend.BackendTypes.ErrorKind.UNKNOWN,
                                                                    t.getMessage()));
                                                }
                                            }
                                        });
                            }

                            @Override
                            public void setChatTheme(
                                    final String conversationId, final String themeId,
                                    final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<Boolean> callback) {
                                final long uid = HarpyAccount.readActiveUserId(HarpyAccount.getAppContext());
                                app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.runBackground(
                                        new Runnable() {
                                            @Override
                                            public void run() {
                                                try {
                                                    org.json.JSONObject vars = new org.json.JSONObject();
                                                    vars.put("conversationId", conversationId != null ? conversationId : "");
                                                    vars.put("themeId", themeId != null && !themeId.isEmpty() ? themeId : org.json.JSONObject.NULL);
                                                    vars.put("light", org.json.JSONObject.NULL);
                                                    vars.put("dark", org.json.JSONObject.NULL);
                                                    vars.put("action_signatures", org.json.JSONObject.NULL);
                                                    app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.HttpJsonResult res =
                                                            app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.executeGraphqlPost(
                                                                    uid, "setChatTheme", vars);
                                                    boolean ok = res.ok && app.ra1nify.f4t.extension.twitter.stock.TwitterJsonParser.isXChatMutationOk(res.json, "xchat_set_chat_theme");
                                                    if (ok) {
                                                        app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.postSuccess(callback, Boolean.TRUE);
                                                    } else {
                                                        app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.postError(
                                                                callback,
                                                                app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.toBackendError(res));
                                                    }
                                                } catch (Throwable t) {
                                                    app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.postError(
                                                            callback,
                                                            app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error.of(
                                                                    app.ra1nify.f4t.extension.twitter.backend.BackendTypes.ErrorKind.UNKNOWN,
                                                                    t.getMessage()));
                                                }
                                            }
                                        });
                            }

                            @Override
                            public void setDisappearingTimer(
                                    final String conversationId, final int ttlSeconds,
                                    final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<Boolean> callback) {
                                final long uid = HarpyAccount.readActiveUserId(HarpyAccount.getAppContext());
                                app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.runBackground(
                                        new Runnable() {
                                            @Override
                                            public void run() {
                                                try {
                                                    org.json.JSONObject vars = new org.json.JSONObject();
                                                    vars.put("conversationId", conversationId != null ? conversationId : "");
                                                    vars.put("action_signatures", org.json.JSONObject.NULL);
                                                    String op;
                                                    String field;
                                                    if (ttlSeconds > 0) {
                                                        vars.put("ttlMsec", String.valueOf(ttlSeconds * 1000L));
                                                        op = "updateConversationTtl";
                                                        field = "xchat_update_conversation_message_duration";
                                                    } else {
                                                        op = "removeConversationTtl";
                                                        field = "xchat_remove_conversation_message_duration";
                                                    }
                                                    app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.HttpJsonResult res =
                                                            app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.executeGraphqlPost(
                                                                    uid, op, vars);
                                                    boolean ok = res.ok && app.ra1nify.f4t.extension.twitter.stock.TwitterJsonParser.isXChatMutationOk(res.json, field);
                                                    if (ok) {
                                                        app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.postSuccess(callback, Boolean.TRUE);
                                                    } else {
                                                        app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.postError(
                                                                callback,
                                                                app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.toBackendError(res));
                                                    }
                                                } catch (Throwable t) {
                                                    app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.postError(
                                                            callback,
                                                            app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error.of(
                                                                    app.ra1nify.f4t.extension.twitter.backend.BackendTypes.ErrorKind.UNKNOWN,
                                                                    t.getMessage()));
                                                }
                                            }
                                        });
                            }

                            @Override
                            public void createInviteLink(
                                    final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<String> callback) {
                                final long uid = HarpyAccount.readActiveUserId(HarpyAccount.getAppContext());
                                app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.runBackground(
                                        new Runnable() {
                                            @Override
                                            public void run() {
                                                try {
                                                    org.json.JSONObject vars = new org.json.JSONObject();
                                                    vars.put("recipient_phone", org.json.JSONObject.NULL);
                                                    vars.put("send_sms", Boolean.FALSE);
                                                    app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.HttpJsonResult res =
                                                            app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.executeGraphqlPost(
                                                                    uid, "createXChatInviteLink", vars);
                                                    String url = res.ok
                                                            ? app.ra1nify.f4t.extension.twitter.stock.TwitterJsonParser.parseXChatInviteUrl(res.json)
                                                            : "";
                                                    if (!url.isEmpty()) {
                                                        app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.postSuccess(callback, url);
                                                    } else {
                                                        app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.postError(
                                                                callback,
                                                                app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.toBackendError(res));
                                                    }
                                                } catch (Throwable t) {
                                                    app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.postError(
                                                            callback,
                                                            app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error.of(
                                                                    app.ra1nify.f4t.extension.twitter.backend.BackendTypes.ErrorKind.UNKNOWN,
                                                                    t.getMessage()));
                                                }
                                            }
                                        });
                            }

                            @Override
                            public void disableGroupInvite(
                                    final String conversationId,
                                    final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<Boolean> callback) {
                                final long uid = HarpyAccount.readActiveUserId(HarpyAccount.getAppContext());
                                app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.runBackground(
                                        new Runnable() {
                                            @Override
                                            public void run() {
                                                try {
                                                    org.json.JSONObject vars = new org.json.JSONObject();
                                                    vars.put("conversation_id", conversationId != null ? conversationId : "");
                                                    vars.put("action_signatures", org.json.JSONObject.NULL);
                                                    app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.HttpJsonResult res =
                                                            app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.executeGraphqlPost(
                                                                    uid, "disableGroupInvite", vars);
                                                    boolean ok = res.ok && app.ra1nify.f4t.extension.twitter.stock.TwitterJsonParser.isXChatMutationOk(res.json, "xchat_disable_group_invite");
                                                    if (ok) {
                                                        app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.postSuccess(callback, Boolean.TRUE);
                                                    } else {
                                                        app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.postError(
                                                                callback,
                                                                app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.toBackendError(res));
                                                    }
                                                } catch (Throwable t) {
                                                    app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.postError(
                                                            callback,
                                                            app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error.of(
                                                                    app.ra1nify.f4t.extension.twitter.backend.BackendTypes.ErrorKind.UNKNOWN,
                                                                    t.getMessage()));
                                                }
                                            }
                                        });
                            }

                            @Override
                            public void deleteMessage(
                                    final String conversationId, final long sequenceNumber,
                                    final boolean forAll,
                                    final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<Boolean> callback) {
                                if (callback == null) return;
                                if (conversationId == null || conversationId.isEmpty()
                                        || sequenceNumber <= 0L) {
                                    callback.onError(app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error.of(
                                            app.ra1nify.f4t.extension.twitter.backend.BackendTypes.ErrorKind.UNKNOWN,
                                            "invalid_delete_args"));
                                    return;
                                }
                                try {
                                    org.json.JSONArray ids = new org.json.JSONArray();
                                    ids.put(String.valueOf(sequenceNumber));
                                    org.json.JSONObject vars = new org.json.JSONObject();
                                    vars.put("sequence_ids", ids);
                                    vars.put("conversation_id", conversationId);
                                    vars.put("delete_message_action",
                                            forAll ? "DeleteForAll" : "DeleteForSelf");
                                    vars.put("action_signatures", org.json.JSONObject.NULL);
                                    runXChatMutation("deleteMessage", "xchat_delete_messages",
                                            vars, callback);
                                } catch (Throwable t) {
                                    callback.onError(app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error.of(
                                            app.ra1nify.f4t.extension.twitter.backend.BackendTypes.ErrorKind.UNKNOWN,
                                            t.getMessage()));
                                }
                            }

                            @Override
                            public void deleteConversation(
                                    final String conversationId,
                                    final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<Boolean> callback) {
                                if (callback == null) return;
                                if (conversationId == null || conversationId.isEmpty()) {
                                    callback.onError(app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error.of(
                                            app.ra1nify.f4t.extension.twitter.backend.BackendTypes.ErrorKind.UNKNOWN,
                                            "invalid_conversation_id"));
                                    return;
                                }
                                try {
                                    org.json.JSONObject vars = new org.json.JSONObject();
                                    vars.put("conversation_id", conversationId);
                                    vars.put("action_signatures", org.json.JSONObject.NULL);
                                    runXChatMutation("deleteConversation",
                                            "xchat_delete_conversation", vars, callback);
                                } catch (Throwable t) {
                                    callback.onError(app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error.of(
                                            app.ra1nify.f4t.extension.twitter.backend.BackendTypes.ErrorKind.UNKNOWN,
                                            t.getMessage()));
                                }
                            }

                            @Override
                            public void setConversationArchived(
                                    final String conversationId, final boolean archived,
                                    final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<Boolean> callback) {
                                if (conversationId == null || conversationId.isEmpty()) {
                                    if (callback != null) {
                                        callback.onError(app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error.of(
                                                app.ra1nify.f4t.extension.twitter.backend.BackendTypes.ErrorKind.UNKNOWN,
                                                "invalid_conversation_id"));
                                    }
                                    return;
                                }
                                // Refresh the local store on success so the inbox drops
                                // (or regains) the archived row without a manual sync.
                                final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<Boolean> wrapped =
                                        new app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<Boolean>() {
                                            @Override
                                            public void onSuccess(Boolean result) {
                                                DmStore.refresh(HarpyAccount.getAppContext());
                                                if (callback != null) callback.onSuccess(result);
                                            }

                                            @Override
                                            public void onError(app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error err) {
                                                if (callback != null) callback.onError(err);
                                            }
                                        };
                                try {
                                    org.json.JSONObject vars = new org.json.JSONObject();
                                    vars.put("conversation_id", conversationId);
                                    vars.put("action_signatures", org.json.JSONObject.NULL);
                                    runXChatMutation(archived ? "archiveConversation" : "unarchiveConversation",
                                            archived ? "xchat_archive_conversation" : "xchat_unarchive_conversation",
                                            vars, wrapped);
                                } catch (Throwable t) {
                                    wrapped.onError(app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error.of(
                                            app.ra1nify.f4t.extension.twitter.backend.BackendTypes.ErrorKind.UNKNOWN,
                                            t.getMessage()));
                                }
                            }

                            @Override
                            public void leaveGroup(
                                    final String conversationId,
                                    final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<Boolean> callback) {
                                if (callback == null) return;
                                if (conversationId == null || conversationId.isEmpty()) {
                                    callback.onError(app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error.of(
                                            app.ra1nify.f4t.extension.twitter.backend.BackendTypes.ErrorKind.UNKNOWN,
                                            "invalid_conversation_id"));
                                    return;
                                }
                                final long uid = HarpyAccount.readActiveUserId(
                                        HarpyAccount.getAppContext());
                                if (uid <= 0L) {
                                    callback.onError(app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error.of(
                                            app.ra1nify.f4t.extension.twitter.backend.BackendTypes.ErrorKind.AUTH,
                                            "no_active_user"));
                                    return;
                                }
                                try {
                                    org.json.JSONArray ids = new org.json.JSONArray();
                                    ids.put(String.valueOf(uid));
                                    org.json.JSONObject vars = new org.json.JSONObject();
                                    vars.put("conversation_id", conversationId);
                                    vars.put("user_ids", ids);
                                    vars.put("action_signatures", org.json.JSONObject.NULL);
                                    vars.put("group_key_rotation_data", org.json.JSONObject.NULL);
                                    runXChatMutation("removeFromGroup",
                                            "xchat_remove_group_members", vars, callback);
                                } catch (Throwable t) {
                                    callback.onError(app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error.of(
                                            app.ra1nify.f4t.extension.twitter.backend.BackendTypes.ErrorKind.UNKNOWN,
                                            t.getMessage()));
                                }
                            }

                            private XChatBridge.BoolCallback boolAdapter(
                                    final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<Boolean> callback,
                                    final String fallbackErr) {
                                return new XChatBridge.BoolCallback() {
                                    @Override
                                    public void onResult(boolean ok, String detail) {
                                        if (callback == null) return;
                                        if (ok) {
                                            callback.onSuccess(Boolean.TRUE);
                                        } else {
                                            callback.onError(app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error.of(
                                                    app.ra1nify.f4t.extension.twitter.backend.BackendTypes.ErrorKind.SERVER,
                                                    detail != null && !detail.isEmpty() ? detail : fallbackErr));
                                        }
                                    }
                                };
                            }
                        }));
    }

    private static void runXChatMutation(
            final String opKey, final String fieldName, final org.json.JSONObject vars,
            final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<Boolean> callback) {
        final long uid = HarpyAccount.readActiveUserId(HarpyAccount.getAppContext());
        app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.runBackground(
                new Runnable() {
                    @Override
                    public void run() {
                        try {
                            app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.HttpJsonResult res =
                                    app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.executeGraphqlPost(
                                            uid, opKey, vars);
                            boolean ok = res.ok && app.ra1nify.f4t.extension.twitter.stock.TwitterJsonParser
                                    .isXChatMutationOk(res.json, fieldName);
                            if (ok) {
                                app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine
                                        .postSuccess(callback, Boolean.TRUE);
                            } else {
                                app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.postError(
                                        callback,
                                        app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine
                                                .toBackendError(res));
                            }
                        } catch (Throwable t) {
                            app.ra1nify.f4t.extension.twitter.stock.StockHttpJsonEngine.postError(
                                    callback,
                                    app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error.of(
                                            app.ra1nify.f4t.extension.twitter.backend.BackendTypes.ErrorKind.UNKNOWN,
                                            t.getMessage()));
                        }
                    }
                });
    }
}
