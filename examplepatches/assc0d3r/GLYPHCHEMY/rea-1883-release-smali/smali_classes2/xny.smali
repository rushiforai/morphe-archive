.class public final Lxny;
.super Ljava/nio/file/FileSystemException;
.source "PG"


# static fields
.field private static final serialVersionUID:J = -0xb79698c5f2f93c6L


# direct methods
.method public constructor <init>(Ljava/lang/String;)V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    const-string v1, "unable to guarantee security of recursive delete"

    .line 3
    .line 4
    invoke-direct {p0, p1, v0, v1}, Ljava/nio/file/FileSystemException;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method
