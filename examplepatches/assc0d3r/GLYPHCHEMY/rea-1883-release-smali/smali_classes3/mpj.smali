.class final Lmpj;
.super Lwsp;
.source "PG"


# instance fields
.field final synthetic a:Lmph;


# direct methods
.method public constructor <init>(Lmph;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lmpj;->a:Lmph;

    .line 2
    .line 3
    invoke-direct {p0}, Lwsp;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()J
    .locals 2

    .line 1
    iget-object p0, p0, Lmpj;->a:Lmph;

    .line 2
    .line 3
    invoke-interface {p0}, Lmph;->b()J

    .line 4
    .line 5
    .line 6
    move-result-wide v0

    .line 7
    return-wide v0
.end method
