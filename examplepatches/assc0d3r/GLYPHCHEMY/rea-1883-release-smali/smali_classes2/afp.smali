.class public final Lafp;
.super Lagq;
.source "PG"


# instance fields
.field public final a:Ladby;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-direct {p0, v0}, Lagq;-><init>([B)V

    .line 3
    .line 4
    .line 5
    new-instance v0, Ladby;

    .line 6
    .line 7
    invoke-direct {v0}, Ladby;-><init>()V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lafp;->a:Ladby;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "RequestCloseAll"

    .line 2
    .line 3
    return-object p0
.end method
