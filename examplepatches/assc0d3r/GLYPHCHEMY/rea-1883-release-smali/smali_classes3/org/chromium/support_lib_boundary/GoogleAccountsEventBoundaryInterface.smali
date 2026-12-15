.class public interface abstract Lorg/chromium/support_lib_boundary/GoogleAccountsEventBoundaryInterface;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final ACTION_TYPE_CREATE_ACCOUNT:I = 0x2

.field public static final ACTION_TYPE_OTHER:I = 0x0

.field public static final ACTION_TYPE_SIGN_OUT:I = 0x1


# virtual methods
.method public abstract getActionType()I
.end method

.method public abstract getContinueUrl()Ljava/lang/String;
.end method

.method public abstract isNavigationRequest()Z
.end method

.method public abstract isOutermostMainFrame()Z
.end method
