.class final Lacox;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ladhe;


# instance fields
.field final synthetic a:Lacyu;

.field final synthetic b:Ladhe;

.field final synthetic c:Ljava/lang/String;

.field final synthetic d:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lacyu;Ladhe;Ljava/lang/Object;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lacox;->a:Lacyu;

    .line 2
    .line 3
    iput-object p2, p0, Lacox;->b:Ladhe;

    .line 4
    .line 5
    const-string p1, "request"

    .line 6
    .line 7
    iput-object p1, p0, Lacox;->c:Ljava/lang/String;

    .line 8
    .line 9
    iput-object p3, p0, Lacox;->d:Ljava/lang/Object;

    .line 10
    .line 11
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;
    .locals 3

    .line 1
    iget-object v0, p0, Lacox;->a:Lacyu;

    .line 2
    .line 3
    iget-boolean v1, v0, Lacyu;->a:Z

    .line 4
    .line 5
    if-nez v1, :cond_1

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    iput-boolean v1, v0, Lacyu;->a:Z

    .line 9
    .line 10
    iget-object p0, p0, Lacox;->b:Ladhe;

    .line 11
    .line 12
    invoke-interface {p0, p1, p2}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    sget-object p1, Lacwf;->a:Lacwf;

    .line 17
    .line 18
    if-eq p0, p1, :cond_0

    .line 19
    .line 20
    sget-object p0, Lactx;->a:Lactx;

    .line 21
    .line 22
    :cond_0
    return-object p0

    .line 23
    :cond_1
    iget-object p1, p0, Lacox;->c:Ljava/lang/String;

    .line 24
    .line 25
    iget-object p0, p0, Lacox;->d:Ljava/lang/Object;

    .line 26
    .line 27
    new-instance p2, Lacdh;

    .line 28
    .line 29
    sget-object v0, Lacdg;->k:Lacdg;

    .line 30
    .line 31
    new-instance v1, Ljava/lang/StringBuilder;

    .line 32
    .line 33
    const-string v2, "Expected one "

    .line 34
    .line 35
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 39
    .line 40
    .line 41
    const-string p1, " for "

    .line 42
    .line 43
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 44
    .line 45
    .line 46
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 47
    .line 48
    .line 49
    const-string p0, " but received two"

    .line 50
    .line 51
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 52
    .line 53
    .line 54
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    invoke-virtual {v0, p0}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    const/4 p1, 0x0

    .line 63
    invoke-direct {p2, p0, p1}, Lacdh;-><init>(Lacdg;Lacca;)V

    .line 64
    .line 65
    .line 66
    throw p2
.end method
