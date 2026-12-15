.class public final synthetic Ljoa;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lgxl;


# instance fields
.field public final synthetic a:Ljob;

.field public final synthetic b:Llhc;


# direct methods
.method public synthetic constructor <init>(Ljob;Llhc;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljoa;->a:Ljob;

    .line 5
    .line 6
    iput-object p2, p0, Ljoa;->b:Llhc;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final c(Landroid/content/Context;Lpnq;Lgzw;Lgxq;)Lgzv;
    .locals 10

    .line 1
    iget-object v0, p0, Ljoa;->b:Llhc;

    .line 2
    .line 3
    iget-object v0, v0, Llhc;->a:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast v0, Lluk;

    .line 6
    .line 7
    iget-object v1, v0, Lluk;->c:Ljava/lang/Object;

    .line 8
    .line 9
    invoke-static {}, Lppx;->a()Lqhw;

    .line 10
    .line 11
    .line 12
    move-result-object v7

    .line 13
    iget-object v1, v0, Lluk;->b:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast v1, Lrjq;

    .line 16
    .line 17
    invoke-virtual {v1}, Lrjq;->a()Lwsi;

    .line 18
    .line 19
    .line 20
    move-result-object v8

    .line 21
    iget-object v9, v0, Lluk;->a:Ljava/lang/Object;

    .line 22
    .line 23
    iget-object v6, p0, Ljoa;->a:Ljob;

    .line 24
    .line 25
    new-instance v1, Ljok;

    .line 26
    .line 27
    move-object v2, p1

    .line 28
    move-object v4, p2

    .line 29
    move-object v3, p3

    .line 30
    move-object v5, p4

    .line 31
    invoke-direct/range {v1 .. v9}, Ljok;-><init>(Landroid/content/Context;Lgzw;Lpnq;Lgxq;Ljnq;Lqhw;Lwsi;Lactd;)V

    .line 32
    .line 33
    .line 34
    return-object v1
.end method

.method public final synthetic t()Lxaf;
    .locals 0

    .line 1
    invoke-static {}, Lgqi;->M()Lxaf;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
