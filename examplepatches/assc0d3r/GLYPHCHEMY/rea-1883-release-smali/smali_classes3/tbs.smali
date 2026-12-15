.class public final Ltbs;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Ljava/lang/String;

.field public b:Ltbt;

.field public c:Lkxr;

.field public d:Lkzq;

.field private e:Ljava/lang/String;

.field private final f:Ltbr;

.field private final g:Ljava/lang/String;


# direct methods
.method public constructor <init>()V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const-string v0, ""

    .line 5
    .line 6
    iput-object v0, p0, Ltbs;->e:Ljava/lang/String;

    .line 7
    .line 8
    iput-object v0, p0, Ltbs;->a:Ljava/lang/String;

    .line 9
    .line 10
    sget-object v1, Ltbt;->a:Ltbt;

    .line 11
    .line 12
    iput-object v1, p0, Ltbs;->b:Ltbt;

    .line 13
    .line 14
    sget-object v1, Ltbr;->a:Ltbr;

    .line 15
    .line 16
    iput-object v1, p0, Ltbs;->f:Ltbr;

    .line 17
    .line 18
    sget-object v1, Lkxr;->a:Lkxr;

    .line 19
    .line 20
    iput-object v1, p0, Ltbs;->c:Lkxr;

    .line 21
    .line 22
    sget-object v1, Lkzq;->a:Lkzq;

    .line 23
    .line 24
    const-string v2, "getDefaultInstance(...)"

    .line 25
    .line 26
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    iput-object v1, p0, Ltbs;->d:Lkzq;

    .line 30
    .line 31
    iput-object v0, p0, Ltbs;->g:Ljava/lang/String;

    .line 32
    .line 33
    return-void
.end method


# virtual methods
.method public final a()Ltbu;
    .locals 10

    .line 1
    new-instance v0, Ltbu;

    .line 2
    .line 3
    iget-object v1, p0, Ltbs;->e:Ljava/lang/String;

    .line 4
    .line 5
    iget-object v2, p0, Ltbs;->a:Ljava/lang/String;

    .line 6
    .line 7
    iget-object v3, p0, Ltbs;->b:Ltbt;

    .line 8
    .line 9
    iget-object v4, p0, Ltbs;->f:Ltbr;

    .line 10
    .line 11
    iget-object v5, p0, Ltbs;->c:Lkxr;

    .line 12
    .line 13
    iget-object v6, p0, Ltbs;->d:Lkzq;

    .line 14
    .line 15
    iget-object v7, p0, Ltbs;->g:Ljava/lang/String;

    .line 16
    .line 17
    const/4 v8, 0x0

    .line 18
    const/4 v9, 0x0

    .line 19
    invoke-direct/range {v0 .. v9}, Ltbu;-><init>(Ljava/lang/String;Ljava/lang/String;Ltbt;Ltbr;Lkxr;Lkzq;Ljava/lang/String;ZLjava/lang/String;)V

    .line 20
    .line 21
    .line 22
    return-object v0
.end method

.method public final b(Ljava/lang/String;)V
    .locals 1

    .line 1
    const-string v0, "text"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ltbs;->e:Ljava/lang/String;

    .line 7
    .line 8
    return-void
.end method
