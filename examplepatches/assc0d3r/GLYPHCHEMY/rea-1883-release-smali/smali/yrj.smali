.class public final synthetic Lyrj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyrn;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lyrj;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lyrj;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Lyrm;)Ljava/lang/Object;
    .locals 7

    .line 1
    iget v0, p0, Lyrj;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_2

    .line 7
    .line 8
    new-instance v0, Lyug;

    .line 9
    .line 10
    const-class v1, Landroid/content/Context;

    .line 11
    .line 12
    invoke-interface {p1, v1}, Lyrm;->e(Ljava/lang/Class;)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    check-cast v1, Landroid/content/Context;

    .line 17
    .line 18
    const-class v2, Lyqz;

    .line 19
    .line 20
    invoke-interface {p1, v2}, Lyrm;->e(Ljava/lang/Class;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    check-cast v2, Lyqz;

    .line 25
    .line 26
    invoke-virtual {v2}, Lyqz;->c()Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object v3

    .line 30
    invoke-static {}, Ljava/nio/charset/Charset;->defaultCharset()Ljava/nio/charset/Charset;

    .line 31
    .line 32
    .line 33
    move-result-object v4

    .line 34
    invoke-virtual {v3, v4}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 35
    .line 36
    .line 37
    move-result-object v3

    .line 38
    const/4 v4, 0x0

    .line 39
    const/16 v5, 0xb

    .line 40
    .line 41
    if-nez v3, :cond_0

    .line 42
    .line 43
    move-object v3, v4

    .line 44
    goto :goto_0

    .line 45
    :cond_0
    invoke-static {v3, v5}, Landroid/util/Base64;->encodeToString([BI)Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object v3

    .line 49
    :goto_0
    invoke-virtual {v2}, Lyqz;->b()Lyrc;

    .line 50
    .line 51
    .line 52
    move-result-object v2

    .line 53
    iget-object v2, v2, Lyrc;->b:Ljava/lang/String;

    .line 54
    .line 55
    invoke-static {}, Ljava/nio/charset/Charset;->defaultCharset()Ljava/nio/charset/Charset;

    .line 56
    .line 57
    .line 58
    move-result-object v6

    .line 59
    invoke-virtual {v2, v6}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 60
    .line 61
    .line 62
    move-result-object v2

    .line 63
    if-eqz v2, :cond_1

    .line 64
    .line 65
    invoke-static {v2, v5}, Landroid/util/Base64;->encodeToString([BI)Ljava/lang/String;

    .line 66
    .line 67
    .line 68
    move-result-object v4

    .line 69
    :cond_1
    iget-object p0, p0, Lyrj;->a:Ljava/lang/Object;

    .line 70
    .line 71
    const/16 v2, 0x2b

    .line 72
    .line 73
    invoke-static {v4, v2, v3}, La;->ct(Ljava/lang/String;BLjava/lang/String;)Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object v2

    .line 77
    new-instance v3, Lysf;

    .line 78
    .line 79
    const-class v4, Lyse;

    .line 80
    .line 81
    const-class v5, Lyuh;

    .line 82
    .line 83
    invoke-direct {v3, v4, v5}, Lysf;-><init>(Ljava/lang/Class;Ljava/lang/Class;)V

    .line 84
    .line 85
    .line 86
    invoke-interface {p1, v3}, Lyrm;->f(Lysf;)Ljava/util/Set;

    .line 87
    .line 88
    .line 89
    move-result-object v3

    .line 90
    const-class v4, Lyuq;

    .line 91
    .line 92
    invoke-interface {p1, v4}, Lyrm;->b(Ljava/lang/Class;)Lyuk;

    .line 93
    .line 94
    .line 95
    move-result-object v4

    .line 96
    check-cast p0, Lysf;

    .line 97
    .line 98
    invoke-interface {p1, p0}, Lyrm;->d(Lysf;)Ljava/lang/Object;

    .line 99
    .line 100
    .line 101
    move-result-object p0

    .line 102
    move-object v5, p0

    .line 103
    check-cast v5, Ljava/util/concurrent/Executor;

    .line 104
    .line 105
    invoke-direct/range {v0 .. v5}, Lyug;-><init>(Landroid/content/Context;Ljava/lang/String;Ljava/util/Set;Lyuk;Ljava/util/concurrent/Executor;)V

    .line 106
    .line 107
    .line 108
    goto :goto_1

    .line 109
    :cond_2
    iget-object v0, p0, Lyrj;->a:Ljava/lang/Object;

    .line 110
    .line 111
    :goto_1
    return-object v0
.end method
