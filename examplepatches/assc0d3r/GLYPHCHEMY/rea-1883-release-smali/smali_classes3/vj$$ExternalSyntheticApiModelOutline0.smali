.class public final synthetic Lvj$$ExternalSyntheticApiModelOutline0;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"


# direct methods
.method public static bridge synthetic m(Landroid/app/personalcontext/understander/FeedbackRequest;)I
    .locals 0

    .line 1
    invoke-virtual {p0}, Landroid/app/personalcontext/understander/FeedbackRequest;->hashCode()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public static bridge synthetic m(Landroid/service/personalcontext/insight/ContextInsight;)I
    .locals 0

    .line 6
    invoke-virtual {p0}, Landroid/service/personalcontext/insight/ContextInsight;->hashCode()I

    move-result p0

    return p0
.end method

.method public static bridge synthetic m(Landroid/view/InputDevice;)I
    .locals 0

    .line 7
    invoke-virtual {p0}, Landroid/view/InputDevice;->getAssociatedDisplayId()I

    move-result p0

    return p0
.end method

.method public static bridge synthetic m(Landroid/app/MemoryBudgetManager;)J
    .locals 2

    .line 8
    invoke-virtual {p0}, Landroid/app/MemoryBudgetManager;->getProcessCurrentUsageBytes()J

    move-result-wide v0

    return-wide v0
.end method

.method public static bridge synthetic m(Landroid/net/http/FinishedRequestTimings;)J
    .locals 2

    .line 9
    invoke-virtual {p0}, Landroid/net/http/FinishedRequestTimings;->getSentByteCount()J

    move-result-wide v0

    return-wide v0
.end method

.method public static bridge synthetic m(Landroid/app/ApplicationExitInfo;)Landroid/app/ApplicationExitInfo$AnrInfo;
    .locals 0

    .line 10
    invoke-virtual {p0}, Landroid/app/ApplicationExitInfo;->getAnrInfo()Landroid/app/ApplicationExitInfo$AnrInfo;

    move-result-object p0

    return-object p0
.end method

.method public static bridge synthetic m(Ljava/lang/Object;)Landroid/app/MemoryBudgetManager;
    .locals 0

    .line 11
    check-cast p0, Landroid/app/MemoryBudgetManager;

    return-object p0
.end method

.method public static bridge synthetic m(Landroid/app/Notification$Action$Builder;I)Landroid/app/Notification$Action$Builder;
    .locals 0

    .line 12
    invoke-virtual {p0, p1}, Landroid/app/Notification$Action$Builder;->setEmphasisHint(I)Landroid/app/Notification$Action$Builder;

    move-result-object p0

    return-object p0
.end method

.method public static bridge synthetic m(Ljava/lang/Object;)Landroid/app/personalcontext/understander/FeedbackRequest;
    .locals 0

    .line 13
    check-cast p0, Landroid/app/personalcontext/understander/FeedbackRequest;

    return-object p0
.end method

.method public static bridge synthetic m(Ljava/lang/String;)Landroid/crypto/hpke/Hpke;
    .locals 0

    .line 14
    invoke-static {p0}, Landroid/crypto/hpke/Hpke;->getInstance(Ljava/lang/String;)Landroid/crypto/hpke/Hpke;

    move-result-object p0

    return-object p0
.end method

.method public static bridge synthetic m(Landroid/crypto/hpke/Hpke;Ljava/security/PublicKey;[B[B[B)Landroid/crypto/hpke/Message;
    .locals 0

    .line 15
    invoke-virtual {p0, p1, p2, p3, p4}, Landroid/crypto/hpke/Hpke;->seal(Ljava/security/PublicKey;[B[B[B)Landroid/crypto/hpke/Message;

    move-result-object p0

    return-object p0
.end method

.method public static bridge synthetic m(Landroid/net/http/BidirectionalStream;)Landroid/net/http/FinishedRequestTimings;
    .locals 0

    .line 16
    invoke-virtual {p0}, Landroid/net/http/BidirectionalStream;->getFinishedRequestTimings()Landroid/net/http/FinishedRequestTimings;

    move-result-object p0

    return-object p0
.end method

.method public static bridge synthetic m(Landroid/net/http/UrlRequest;)Landroid/net/http/FinishedRequestTimings;
    .locals 0

    .line 17
    invoke-virtual {p0}, Landroid/net/http/UrlRequest;->getFinishedRequestTimings()Landroid/net/http/FinishedRequestTimings;

    move-result-object p0

    return-object p0
.end method

.method public static bridge synthetic m(Landroid/net/http/HttpEngine$Builder;Landroid/net/http/ProxyOptions;)Landroid/net/http/HttpEngine$Builder;
    .locals 0

    .line 18
    invoke-virtual {p0, p1}, Landroid/net/http/HttpEngine$Builder;->setProxyOptions(Landroid/net/http/ProxyOptions;)Landroid/net/http/HttpEngine$Builder;

    move-result-object p0

    return-object p0
.end method

.method public static bridge synthetic m(ILjava/lang/String;ILjava/util/concurrent/Executor;Landroid/net/http/Proxy$HttpConnectCallback;)Landroid/net/http/Proxy;
    .locals 0

    .line 19
    invoke-static {p0, p1, p2, p3, p4}, Landroid/net/http/Proxy;->createHttpProxy(ILjava/lang/String;ILjava/util/concurrent/Executor;Landroid/net/http/Proxy$HttpConnectCallback;)Landroid/net/http/Proxy;

    move-result-object p0

    return-object p0
.end method

.method public static bridge synthetic m(Ljava/util/List;I)Landroid/net/http/ProxyOptions;
    .locals 0

    .line 20
    invoke-static {p0, p1}, Landroid/net/http/ProxyOptions;->fromProxyList(Ljava/util/List;I)Landroid/net/http/ProxyOptions;

    move-result-object p0

    return-object p0
.end method

.method public static bridge synthetic m(Landroid/net/ssl/EchConfigMismatchException;)Landroid/net/ssl/EchConfigList;
    .locals 0

    .line 21
    invoke-virtual {p0}, Landroid/net/ssl/EchConfigMismatchException;->getRetryConfigList()Landroid/net/ssl/EchConfigList;

    move-result-object p0

    return-object p0
.end method

.method public static bridge synthetic m([B)Landroid/net/ssl/EchConfigList;
    .locals 0

    .line 22
    invoke-static {p0}, Landroid/net/ssl/EchConfigList;->fromBytes([B)Landroid/net/ssl/EchConfigList;

    move-result-object p0

    return-object p0
.end method

.method public static bridge synthetic m(Ljava/lang/Object;)Landroid/net/ssl/EchConfigMismatchException;
    .locals 0

    .line 23
    check-cast p0, Landroid/net/ssl/EchConfigMismatchException;

    return-object p0
.end method

.method public static bridge synthetic m(Ljava/lang/Object;)Landroid/service/personalcontext/insight/ContextInsight;
    .locals 0

    .line 24
    check-cast p0, Landroid/service/personalcontext/insight/ContextInsight;

    return-object p0
.end method

.method public static bridge synthetic m(Landroid/view/inputmethod/InputMethodSubtype$InputMethodSubtypeBuilder;Ljava/lang/CharSequence;)Landroid/view/inputmethod/InputMethodSubtype$InputMethodSubtypeBuilder;
    .locals 0

    .line 25
    invoke-virtual {p0, p1}, Landroid/view/inputmethod/InputMethodSubtype$InputMethodSubtypeBuilder;->setSubtypeShortLabel(Ljava/lang/CharSequence;)Landroid/view/inputmethod/InputMethodSubtype$InputMethodSubtypeBuilder;

    move-result-object p0

    return-object p0
.end method

.method public static bridge synthetic m(Landroid/view/inputmethod/TextAttribute$Builder;Z)Landroid/view/inputmethod/TextAttribute$Builder;
    .locals 0

    .line 26
    invoke-virtual {p0, p1}, Landroid/view/inputmethod/TextAttribute$Builder;->setTextSuggestionSelected(Z)Landroid/view/inputmethod/TextAttribute$Builder;

    move-result-object p0

    return-object p0
.end method

.method public static bridge synthetic m(Landroid/view/inputmethod/InputMethodSubtype;)Ljava/lang/CharSequence;
    .locals 0

    .line 27
    invoke-virtual {p0}, Landroid/view/inputmethod/InputMethodSubtype;->getSubtypeShortLabel()Ljava/lang/CharSequence;

    move-result-object p0

    return-object p0
.end method

.method public static bridge synthetic m()Ljava/lang/Class;
    .locals 1

    .line 28
    const-class v0, Landroid/app/personalcontext/understander/FeedbackRequest;

    return-object v0
.end method

.method public static bridge synthetic m(Landroid/net/ssl/EchConfigMismatchException;)Ljava/lang/String;
    .locals 0

    .line 29
    invoke-virtual {p0}, Landroid/net/ssl/EchConfigMismatchException;->getPublicHostname()Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method

.method public static bridge synthetic m(Landroid/net/http/FinishedRequestTimings;)Ljava/time/Instant;
    .locals 0

    .line 30
    invoke-virtual {p0}, Landroid/net/http/FinishedRequestTimings;->getRequestStart()Ljava/time/Instant;

    move-result-object p0

    return-object p0
.end method

.method public static bridge synthetic m(Landroid/app/MemoryBudgetManager;)V
    .locals 0

    .line 31
    invoke-virtual {p0}, Landroid/app/MemoryBudgetManager;->clearProcessBudget()V

    return-void
.end method

.method public static bridge synthetic m(Landroid/app/MemoryBudgetManager;J)V
    .locals 0

    .line 32
    invoke-virtual {p0, p1, p2}, Landroid/app/MemoryBudgetManager;->setProcessBudgetBytes(J)V

    return-void
.end method

.method public static bridge synthetic m(Landroid/app/MemoryBudgetManager;Landroid/app/MemoryBudgetManager$OnOverBudgetListener;)V
    .locals 0

    .line 33
    invoke-virtual {p0, p1}, Landroid/app/MemoryBudgetManager;->unregisterProcessOverBudgetListener(Landroid/app/MemoryBudgetManager$OnOverBudgetListener;)V

    return-void
.end method

.method public static bridge synthetic m(Landroid/app/MemoryBudgetManager;Landroid/os/Looper;Landroid/app/MemoryBudgetManager$OnOverBudgetListener;)V
    .locals 0

    .line 34
    invoke-virtual {p0, p1, p2}, Landroid/app/MemoryBudgetManager;->registerProcessOverBudgetListener(Landroid/os/Looper;Landroid/app/MemoryBudgetManager$OnOverBudgetListener;)V

    return-void
.end method

.method public static bridge synthetic m(Landroid/net/http/Proxy$HttpConnectCallback$Request;)V
    .locals 0

    .line 35
    invoke-virtual {p0}, Landroid/net/http/Proxy$HttpConnectCallback$Request;->close()V

    return-void
.end method

.method public static bridge synthetic m(Landroid/net/http/Proxy$HttpConnectCallback$Request;Ljava/util/List;)V
    .locals 0

    .line 36
    invoke-virtual {p0, p1}, Landroid/net/http/Proxy$HttpConnectCallback$Request;->proceed(Ljava/util/List;)V

    return-void
.end method

.method public static bridge synthetic m(Landroid/view/View$CalledFromWrongThreadListener;)V
    .locals 0

    .line 37
    invoke-static {p0}, Landroid/view/View;->registerCalledFromWrongThreadListener(Landroid/view/View$CalledFromWrongThreadListener;)V

    return-void
.end method

.method public static bridge synthetic m(Ljavax/net/ssl/SSLSocket;Landroid/net/ssl/EchConfigList;)V
    .locals 0

    .line 38
    invoke-static {p0, p1}, Landroid/net/ssl/SSLSockets;->setEchConfigList(Ljavax/net/ssl/SSLSocket;Landroid/net/ssl/EchConfigList;)V

    return-void
.end method

.method public static bridge synthetic m(Landroid/app/ApplicationExitInfo$AnrInfo;)Z
    .locals 0

    .line 39
    invoke-virtual {p0}, Landroid/app/ApplicationExitInfo$AnrInfo;->isUserPerceptible()Z

    move-result p0

    return p0
.end method

.method public static bridge synthetic m(Landroid/net/http/FinishedRequestTimings;)Z
    .locals 0

    .line 40
    invoke-virtual {p0}, Landroid/net/http/FinishedRequestTimings;->wasSocketReused()Z

    move-result p0

    return p0
.end method

.method public static bridge synthetic m(Landroid/view/inputmethod/TextAttribute;)Z
    .locals 0

    .line 41
    invoke-virtual {p0}, Landroid/view/inputmethod/TextAttribute;->isTextSuggestionSelected()Z

    move-result p0

    return p0
.end method

.method public static bridge synthetic m(Ljava/lang/Object;)Z
    .locals 0

    .line 42
    instance-of p0, p0, Landroid/net/ssl/EchConfigMismatchException;

    return p0
.end method

.method public static bridge synthetic m(Landroid/crypto/hpke/Hpke;Ljava/security/PrivateKey;[BLandroid/crypto/hpke/Message;[B)[B
    .locals 0

    .line 43
    invoke-virtual {p0, p1, p2, p3, p4}, Landroid/crypto/hpke/Hpke;->open(Ljava/security/PrivateKey;[BLandroid/crypto/hpke/Message;[B)[B

    move-result-object p0

    return-object p0
.end method

.method public static bridge synthetic m(Landroid/crypto/hpke/Message;)[B
    .locals 0

    .line 44
    invoke-virtual {p0}, Landroid/crypto/hpke/Message;->getEncapsulated()[B

    move-result-object p0

    return-object p0
.end method

.method public static bridge synthetic m(Landroid/net/ssl/EchConfigList;)[B
    .locals 0

    .line 45
    invoke-virtual {p0}, Landroid/net/ssl/EchConfigList;->toBytes()[B

    move-result-object p0

    return-object p0
.end method

.method public static bridge synthetic m$1(Landroid/app/MemoryBudgetManager;)J
    .locals 2

    .line 1
    invoke-virtual {p0}, Landroid/app/MemoryBudgetManager;->getProcessBudgetBytes()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    return-wide v0
.end method

.method public static bridge synthetic m$1(Landroid/net/http/FinishedRequestTimings;)J
    .locals 2

    .line 6
    invoke-virtual {p0}, Landroid/net/http/FinishedRequestTimings;->getReceivedByteCount()J

    move-result-wide v0

    return-wide v0
.end method

.method public static bridge synthetic m$1(Landroid/app/Notification$Action$Builder;I)Landroid/app/Notification$Action$Builder;
    .locals 0

    .line 7
    invoke-virtual {p0, p1}, Landroid/app/Notification$Action$Builder;->setStyleHint(I)Landroid/app/Notification$Action$Builder;

    move-result-object p0

    return-object p0
.end method

.method public static bridge synthetic m$1()Ljava/lang/Class;
    .locals 1

    .line 8
    const-class v0, Landroid/app/MemoryBudgetManager;

    return-object v0
.end method

.method public static bridge synthetic m$1(Landroid/net/http/FinishedRequestTimings;)Ljava/time/Instant;
    .locals 0

    .line 9
    invoke-virtual {p0}, Landroid/net/http/FinishedRequestTimings;->getDnsStart()Ljava/time/Instant;

    move-result-object p0

    return-object p0
.end method

.method public static bridge synthetic m$1(Landroid/crypto/hpke/Message;)[B
    .locals 0

    .line 10
    invoke-virtual {p0}, Landroid/crypto/hpke/Message;->getCiphertext()[B

    move-result-object p0

    return-object p0
.end method

.method public static bridge synthetic m$2(Landroid/net/http/FinishedRequestTimings;)Ljava/time/Instant;
    .locals 0

    .line 1
    invoke-virtual {p0}, Landroid/net/http/FinishedRequestTimings;->getDnsEnd()Ljava/time/Instant;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public static bridge synthetic m$3(Landroid/net/http/FinishedRequestTimings;)Ljava/time/Instant;
    .locals 0

    .line 1
    invoke-virtual {p0}, Landroid/net/http/FinishedRequestTimings;->getConnectingStart()Ljava/time/Instant;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public static bridge synthetic m$4(Landroid/net/http/FinishedRequestTimings;)Ljava/time/Instant;
    .locals 0

    .line 1
    invoke-virtual {p0}, Landroid/net/http/FinishedRequestTimings;->getConnectingEnd()Ljava/time/Instant;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public static bridge synthetic m$5(Landroid/net/http/FinishedRequestTimings;)Ljava/time/Instant;
    .locals 0

    .line 1
    invoke-virtual {p0}, Landroid/net/http/FinishedRequestTimings;->getTlsHandshakeStart()Ljava/time/Instant;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public static bridge synthetic m$6(Landroid/net/http/FinishedRequestTimings;)Ljava/time/Instant;
    .locals 0

    .line 1
    invoke-virtual {p0}, Landroid/net/http/FinishedRequestTimings;->getTlsHandshakeEnd()Ljava/time/Instant;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public static bridge synthetic m$7(Landroid/net/http/FinishedRequestTimings;)Ljava/time/Instant;
    .locals 0

    .line 1
    invoke-virtual {p0}, Landroid/net/http/FinishedRequestTimings;->getSendingEnd()Ljava/time/Instant;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public static bridge synthetic m$8(Landroid/net/http/FinishedRequestTimings;)Ljava/time/Instant;
    .locals 0

    .line 1
    invoke-virtual {p0}, Landroid/net/http/FinishedRequestTimings;->getSendingStart()Ljava/time/Instant;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public static bridge synthetic m$9(Landroid/net/http/FinishedRequestTimings;)Ljava/time/Instant;
    .locals 0

    .line 1
    invoke-virtual {p0}, Landroid/net/http/FinishedRequestTimings;->getRequestEnd()Ljava/time/Instant;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
