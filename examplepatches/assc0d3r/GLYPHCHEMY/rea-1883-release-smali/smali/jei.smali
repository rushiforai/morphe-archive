.class final Ljei;
.super Lphm;
.source "PG"


# instance fields
.field final synthetic a:Landroid/content/Context;


# direct methods
.method public constructor <init>(Ljek;Landroid/content/Context;)V
    .locals 0

    .line 1
    iput-object p2, p0, Ljei;->a:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Lphm;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(Lwyx;)V
    .locals 0

    .line 1
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    if-nez p1, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Ljei;->a:Landroid/content/Context;

    .line 8
    .line 9
    invoke-static {p0}, Lnzo;->a(Landroid/content/Context;)Lnzo;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    const-string p1, "pek_blocklist"

    .line 14
    .line 15
    invoke-virtual {p0, p1}, Lnzo;->i(Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    :cond_0
    return-void
.end method
