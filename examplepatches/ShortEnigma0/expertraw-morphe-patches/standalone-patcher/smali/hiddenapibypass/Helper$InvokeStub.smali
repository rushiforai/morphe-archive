.class public Lorg/lsposed/hiddenapibypass/Helper$InvokeStub;
.super Ljava/lang/Object;
.source "Helper.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Lorg/lsposed/hiddenapibypass/Helper;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x9
    name = "InvokeStub"
.end annotation


# direct methods
.method private varargs constructor <init>([Ljava/lang/Object;)V
    .registers 2

    .line 114
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 115
    new-instance p0, Ljava/lang/IllegalStateException;

    const-string p1, "Failed to new a instance"

    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw p0
.end method

.method private static varargs invoke([Ljava/lang/Object;)Ljava/lang/Object;
    .registers 2

    .line 111
    new-instance p0, Ljava/lang/IllegalStateException;

    const-string v0, "Failed to invoke the method"

    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw p0
.end method
