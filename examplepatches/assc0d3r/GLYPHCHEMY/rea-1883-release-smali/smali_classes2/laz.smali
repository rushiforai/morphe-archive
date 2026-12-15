.class public final synthetic Llaz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field public final synthetic a:Llba;

.field public final synthetic b:Ljava/net/URI;

.field public final synthetic c:Lybv;


# direct methods
.method public synthetic constructor <init>(Llba;Lybv;Ljava/net/URI;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Llaz;->a:Llba;

    .line 5
    .line 6
    iput-object p2, p0, Llaz;->c:Lybv;

    .line 7
    .line 8
    iput-object p3, p0, Llaz;->b:Ljava/net/URI;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 1

    .line 1
    check-cast p1, Ljava/lang/Void;

    .line 2
    .line 3
    iget-object p1, p0, Llaz;->c:Lybv;

    .line 4
    .line 5
    invoke-static {p1}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    check-cast p1, Llbt;

    .line 10
    .line 11
    iget-object v0, p0, Llaz;->a:Llba;

    .line 12
    .line 13
    iget-object p0, p0, Llaz;->b:Ljava/net/URI;

    .line 14
    .line 15
    invoke-virtual {p0}, Ljava/net/URI;->toString()Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    invoke-virtual {v0, p1, p0}, Llba;->b(Llbt;Ljava/lang/String;)Lycb;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    return-object p0
.end method
