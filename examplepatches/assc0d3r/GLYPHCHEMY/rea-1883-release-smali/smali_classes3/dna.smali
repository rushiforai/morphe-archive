.class public final Ldna;
.super Laczd;
.source "PG"


# instance fields
.field final synthetic a:Lacxs;


# direct methods
.method public constructor <init>(Ljava/lang/Object;Lacxs;)V
    .locals 0

    .line 1
    iput-object p2, p0, Ldna;->a:Lacxs;

    .line 2
    .line 3
    invoke-direct {p0, p1}, Laczd;-><init>(Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method protected final c(Laczx;Ljava/lang/Object;Ljava/lang/Object;)V
    .locals 1

    .line 1
    const-string v0, "property"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {p2, p3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 7
    .line 8
    .line 9
    move-result p1

    .line 10
    if-nez p1, :cond_0

    .line 11
    .line 12
    iget-object p0, p0, Ldna;->a:Lacxs;

    .line 13
    .line 14
    invoke-interface {p0, p3}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method
