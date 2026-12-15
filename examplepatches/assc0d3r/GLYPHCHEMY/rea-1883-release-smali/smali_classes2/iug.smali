.class final Liug;
.super Lmtp;
.source "PG"


# instance fields
.field final synthetic a:Liuh;


# direct methods
.method public constructor <init>(Liuh;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Liug;->a:Liuh;

    .line 5
    .line 6
    invoke-direct {p0}, Lmtp;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(Lmsa;Lmsa;)V
    .locals 0

    .line 1
    invoke-static {}, Lmtq;->y()Z

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    iget-object p0, p0, Liug;->a:Liuh;

    .line 6
    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Liuh;->t()V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    invoke-virtual {p0}, Liuh;->e()V

    .line 14
    .line 15
    .line 16
    :goto_0
    return-void
.end method
