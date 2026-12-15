.class public final synthetic Luah;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field public final synthetic a:Ltxx;

.field public final synthetic b:Ltxx;

.field public final synthetic c:Z

.field public final synthetic d:Ltxq;

.field public final synthetic e:Lubv;


# direct methods
.method public synthetic constructor <init>(Lubv;Ltxx;Ltxx;ZLtxq;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Luah;->e:Lubv;

    .line 5
    .line 6
    iput-object p2, p0, Luah;->a:Ltxx;

    .line 7
    .line 8
    iput-object p3, p0, Luah;->b:Ltxx;

    .line 9
    .line 10
    iput-boolean p4, p0, Luah;->c:Z

    .line 11
    .line 12
    iput-object p5, p0, Luah;->d:Ltxq;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 6

    .line 1
    iget-object v1, p0, Luah;->e:Lubv;

    .line 2
    .line 3
    move-object v4, p1

    .line 4
    check-cast v4, Ltxq;

    .line 5
    .line 6
    sget-object p1, Lybx;->a:Lycb;

    .line 7
    .line 8
    if-eqz v4, :cond_0

    .line 9
    .line 10
    iget-boolean v3, p0, Luah;->c:Z

    .line 11
    .line 12
    iget-object v2, p0, Luah;->b:Ltxx;

    .line 13
    .line 14
    iget-object p1, p0, Luah;->a:Ltxx;

    .line 15
    .line 16
    iget-object v0, v1, Lubv;->j:Ljava/lang/Object;

    .line 17
    .line 18
    invoke-interface {v0, p1}, Luau;->i(Ltxx;)Lycb;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    new-instance v0, Luae;

    .line 23
    .line 24
    const/4 v5, 0x0

    .line 25
    invoke-direct/range {v0 .. v5}, Luae;-><init>(Lubv;Ltxx;ZLtxq;I)V

    .line 26
    .line 27
    .line 28
    invoke-virtual {v1, p1, v0}, Lubv;->z(Lycb;Lyah;)Lycb;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    :cond_0
    iget-object p0, p0, Luah;->d:Ltxq;

    .line 33
    .line 34
    new-instance v0, Lfyd;

    .line 35
    .line 36
    const/16 v2, 0xe

    .line 37
    .line 38
    const/4 v3, 0x0

    .line 39
    invoke-direct {v0, v1, p0, v2, v3}, Lfyd;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 40
    .line 41
    .line 42
    invoke-virtual {v1, p1, v0}, Lubv;->z(Lycb;Lyah;)Lycb;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    return-object p0
.end method
