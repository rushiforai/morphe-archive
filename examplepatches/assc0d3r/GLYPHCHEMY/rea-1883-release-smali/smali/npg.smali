.class final Lnpg;
.super Lmtp;
.source "PG"


# instance fields
.field final synthetic a:Lnph;


# direct methods
.method public constructor <init>(Lnph;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnpg;->a:Lnph;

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
    iget-object p0, p0, Lnpg;->a:Lnph;

    .line 2
    .line 3
    iput-object p2, p0, Lnph;->a:Lmsa;

    .line 4
    .line 5
    invoke-virtual {p0}, Lnph;->e()V

    .line 6
    .line 7
    .line 8
    return-void
.end method
