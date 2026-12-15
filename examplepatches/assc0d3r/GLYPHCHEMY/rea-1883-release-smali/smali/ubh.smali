.class public final synthetic Lubh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field public final synthetic a:Lubk;

.field public final synthetic b:Z

.field public final synthetic c:Lyah;


# direct methods
.method public synthetic constructor <init>(Lubk;ZLyah;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lubh;->a:Lubk;

    .line 5
    .line 6
    iput-boolean p2, p0, Lubh;->b:Z

    .line 7
    .line 8
    iput-object p3, p0, Lubh;->c:Lyah;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 4

    .line 1
    check-cast p1, Ljava/lang/Void;

    .line 2
    .line 3
    iget-object p1, p0, Lubh;->a:Lubk;

    .line 4
    .line 5
    iget-object v0, p1, Lubk;->i:Ltxg;

    .line 6
    .line 7
    invoke-interface {v0}, Ltxg;->E()V

    .line 8
    .line 9
    .line 10
    iget-object p1, p1, Lubk;->m:Lubv;

    .line 11
    .line 12
    iget-boolean v0, p0, Lubh;->b:Z

    .line 13
    .line 14
    iget-object p0, p0, Lubh;->c:Lyah;

    .line 15
    .line 16
    iget-object v1, p1, Lubv;->j:Ljava/lang/Object;

    .line 17
    .line 18
    invoke-interface {v1}, Luau;->d()Lycb;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    new-instance v2, Lsqd;

    .line 23
    .line 24
    const/4 v3, 0x5

    .line 25
    invoke-direct {v2, p1, v0, p0, v3}, Lsqd;-><init>(Lubv;ZLjava/lang/Object;I)V

    .line 26
    .line 27
    .line 28
    sget p0, Lwnx;->a:I

    .line 29
    .line 30
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    new-instance v0, Lyaj;

    .line 35
    .line 36
    const/4 v3, 0x1

    .line 37
    invoke-direct {v0, p0, v2, v3}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 38
    .line 39
    .line 40
    invoke-virtual {p1, v1, v0}, Lubv;->z(Lycb;Lyah;)Lycb;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    return-object p0
.end method
