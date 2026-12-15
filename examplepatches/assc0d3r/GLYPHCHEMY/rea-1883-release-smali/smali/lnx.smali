.class public final Llnx;
.super Ljava/lang/Exception;
.source "PG"


# instance fields
.field public final a:Llhx;


# direct methods
.method public constructor <init>(Llhx;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Exception;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1}, Llhx;->c()Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    const-string v1, "ResolvableConnectionException can only be created with a connection result containing a resolution."

    .line 9
    .line 10
    invoke-static {v0, v1}, Llqe;->an(ZLjava/lang/Object;)V

    .line 11
    .line 12
    .line 13
    iput-object p1, p0, Llnx;->a:Llhx;

    .line 14
    .line 15
    return-void
.end method
