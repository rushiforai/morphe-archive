.class public final synthetic Lobo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/ToLongFunction;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lobo;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final applyAsLong(Ljava/lang/Object;)J
    .locals 1

    .line 1
    iget p0, p0, Lobo;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_2

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p0, v0, :cond_1

    .line 7
    .line 8
    const/4 v0, 0x2

    .line 9
    if-eq p0, v0, :cond_0

    .line 10
    .line 11
    check-cast p1, Ljava/io/File;

    .line 12
    .line 13
    invoke-virtual {p1}, Ljava/io/File;->lastModified()J

    .line 14
    .line 15
    .line 16
    move-result-wide p0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    check-cast p1, Lobp;

    .line 19
    .line 20
    sget p0, Lobp;->f:I

    .line 21
    .line 22
    iget-wide p0, p1, Lobp;->d:J

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_1
    check-cast p1, Ljava/lang/String;

    .line 26
    .line 27
    sget-object p0, Lgtt;->b:Lwsg;

    .line 28
    .line 29
    invoke-virtual {p0, p1}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    invoke-static {p0}, Lgtt;->k(Ljava/util/List;)J

    .line 34
    .line 35
    .line 36
    move-result-wide p0

    .line 37
    goto :goto_0

    .line 38
    :cond_2
    check-cast p1, Lobp;

    .line 39
    .line 40
    sget p0, Lobp;->f:I

    .line 41
    .line 42
    iget-wide p0, p1, Lobp;->e:J

    .line 43
    .line 44
    :goto_0
    return-wide p0
.end method
