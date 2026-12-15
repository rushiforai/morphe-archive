.class public final Ladug;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laean;


# instance fields
.field public final a:Laean;

.field public final b:Ladzi;

.field public final c:Ladzh;


# direct methods
.method public constructor <init>(Laean;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ladug;->a:Laean;

    .line 5
    .line 6
    move-object v0, p1

    .line 7
    check-cast v0, Laeax;

    .line 8
    .line 9
    iget-object v0, v0, Laeax;->c:Laeao;

    .line 10
    .line 11
    const-string v1, "<this>"

    .line 12
    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    :cond_0
    new-instance v2, Laeai;

    .line 19
    .line 20
    invoke-direct {v2, v0}, Laeai;-><init>(Laeao;)V

    .line 21
    .line 22
    .line 23
    iput-object v2, p0, Ladug;->b:Ladzi;

    .line 24
    .line 25
    check-cast p1, Laeax;

    .line 26
    .line 27
    iget-object p1, p1, Laeax;->d:Laeam;

    .line 28
    .line 29
    if-nez p1, :cond_1

    .line 30
    .line 31
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    :cond_1
    new-instance v0, Laeag;

    .line 35
    .line 36
    invoke-direct {v0, p1}, Laeag;-><init>(Laeam;)V

    .line 37
    .line 38
    .line 39
    iput-object v0, p0, Ladug;->c:Ladzh;

    .line 40
    .line 41
    return-void
.end method


# virtual methods
.method public final synthetic a()Laeam;
    .locals 0

    .line 1
    iget-object p0, p0, Ladug;->c:Ladzh;

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic b()Laeao;
    .locals 0

    .line 1
    iget-object p0, p0, Ladug;->b:Ladzi;

    .line 2
    .line 3
    return-object p0
.end method
