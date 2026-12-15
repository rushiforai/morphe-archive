.class final Lhku;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lybn;


# instance fields
.field final synthetic a:Lhkv;

.field final synthetic b:Ljava/lang/String;

.field final synthetic c:Ljava/lang/String;

.field final synthetic d:Z

.field final synthetic e:Lhkw;


# direct methods
.method public constructor <init>(Lhkw;Lhkv;Ljava/lang/String;Ljava/lang/String;Z)V
    .locals 0

    .line 1
    iput-object p2, p0, Lhku;->a:Lhkv;

    .line 2
    .line 3
    iput-object p3, p0, Lhku;->b:Ljava/lang/String;

    .line 4
    .line 5
    iput-object p4, p0, Lhku;->c:Ljava/lang/String;

    .line 6
    .line 7
    iput-boolean p5, p0, Lhku;->d:Z

    .line 8
    .line 9
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    iput-object p1, p0, Lhku;->e:Lhkw;

    .line 13
    .line 14
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 15
    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 7

    .line 1
    sget-object p0, Lhkw;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/16 v4, 0xaf

    .line 8
    .line 9
    const-string v5, "HmmDataFacilitator.java"

    .line 10
    .line 11
    const-string v1, "Error getting downloaded packs"

    .line 12
    .line 13
    const-string v2, "com/google/android/apps/inputmethod/libs/hmm/HmmDataFacilitator$1"

    .line 14
    .line 15
    const-string v3, "onFailure"

    .line 16
    .line 17
    move-object v6, p1

    .line 18
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final bridge synthetic b(Ljava/lang/Object;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lhku;->e:Lhkw;

    .line 2
    .line 3
    check-cast p1, Lfyv;

    .line 4
    .line 5
    invoke-virtual {v0, p1}, Lhkw;->k(Lfyv;)V

    .line 6
    .line 7
    .line 8
    iget-object p1, p0, Lhku;->a:Lhkv;

    .line 9
    .line 10
    iget-object v1, p0, Lhku;->b:Ljava/lang/String;

    .line 11
    .line 12
    iget-object v2, p0, Lhku;->c:Ljava/lang/String;

    .line 13
    .line 14
    iget-boolean p0, p0, Lhku;->d:Z

    .line 15
    .line 16
    invoke-virtual {v0, p1, v1, v2, p0}, Lhkw;->j(Lhkv;Ljava/lang/String;Ljava/lang/String;Z)V

    .line 17
    .line 18
    .line 19
    return-void
.end method
