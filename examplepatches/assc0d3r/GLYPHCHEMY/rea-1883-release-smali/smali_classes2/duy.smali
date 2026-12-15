.class public final Lduy;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ldvc;I)V
    .locals 0

    .line 1
    iput p2, p0, Lduy;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lduy;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Ljava/lang/Runnable;I)V
    .locals 0

    .line 13
    iput p2, p0, Lduy;->$cid:I

    iput-object p1, p0, Lduy;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public synthetic constructor <init>(Lluj;I)V
    .locals 0

    .line 12
    iput p2, p0, Lduy;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lduy;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lqnf;I)V
    .locals 0

    .line 14
    iput p2, p0, Lduy;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lduy;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lwph;I)V
    .locals 0

    .line 15
    iput p2, p0, Lduy;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lduy;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final synthetic call()Ljava/lang/Object;
    .locals 4

    .line 1
    iget v0, p0, Lduy;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_3

    .line 5
    .line 6
    const/4 v2, 0x1

    .line 7
    if-eq v0, v2, :cond_2

    .line 8
    .line 9
    const/4 v2, 0x2

    .line 10
    if-eq v0, v2, :cond_1

    .line 11
    .line 12
    iget-object p0, p0, Lduy;->a:Ljava/lang/Object;

    .line 13
    .line 14
    const/4 v2, 0x3

    .line 15
    if-eq v0, v2, :cond_0

    .line 16
    .line 17
    check-cast p0, Lwph;

    .line 18
    .line 19
    invoke-virtual {p0}, Lwph;->c()Lwoz;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    sget-object v0, Lwph;->d:Lwze;

    .line 24
    .line 25
    invoke-static {p0, v0}, Lwpe;->a(Lwoz;Ljava/util/Map;)Lwpe;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    goto :goto_0

    .line 30
    :cond_0
    check-cast p0, Lqnf;

    .line 31
    .line 32
    iget-object p0, p0, Lqnf;->d:Ljava/io/File;

    .line 33
    .line 34
    invoke-virtual {p0}, Ljava/io/File;->exists()Z

    .line 35
    .line 36
    .line 37
    move-result v0

    .line 38
    if-eqz v0, :cond_6

    .line 39
    .line 40
    sget-object v0, Lskp;->b:Lskp;

    .line 41
    .line 42
    sget-object v2, Lqnh;->a:Lqnh;

    .line 43
    .line 44
    const-class v2, Lqnh;

    .line 45
    .line 46
    invoke-static {v2}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 47
    .line 48
    .line 49
    move-result-object v2

    .line 50
    invoke-virtual {v0, p0, v2}, Lskp;->a(Ljava/io/File;Laayo;)Laayi;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    check-cast p0, Lqnh;

    .line 55
    .line 56
    if-eqz p0, :cond_6

    .line 57
    .line 58
    new-instance v1, Lqne;

    .line 59
    .line 60
    iget-object v0, p0, Lqnh;->c:Laawg;

    .line 61
    .line 62
    iget-wide v2, p0, Lqnh;->b:J

    .line 63
    .line 64
    invoke-direct {v1, v0, v2, v3}, Lqne;-><init>(Laawg;J)V

    .line 65
    .line 66
    .line 67
    goto :goto_0

    .line 68
    :cond_1
    iget-object p0, p0, Lduy;->a:Ljava/lang/Object;

    .line 69
    .line 70
    check-cast p0, Lluj;

    .line 71
    .line 72
    invoke-virtual {p0}, Lluj;->c()V

    .line 73
    .line 74
    .line 75
    goto :goto_0

    .line 76
    :cond_2
    iget-object p0, p0, Lduy;->a:Ljava/lang/Object;

    .line 77
    .line 78
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 79
    .line 80
    .line 81
    goto :goto_0

    .line 82
    :cond_3
    iget-object p0, p0, Lduy;->a:Ljava/lang/Object;

    .line 83
    .line 84
    monitor-enter p0

    .line 85
    :try_start_0
    move-object v0, p0

    .line 86
    check-cast v0, Ldvc;

    .line 87
    .line 88
    iget-object v0, v0, Ldvc;->e:Ljava/io/Writer;

    .line 89
    .line 90
    if-nez v0, :cond_4

    .line 91
    .line 92
    monitor-exit p0

    .line 93
    goto :goto_0

    .line 94
    :cond_4
    move-object v0, p0

    .line 95
    check-cast v0, Ldvc;

    .line 96
    .line 97
    invoke-virtual {v0}, Ldvc;->f()V

    .line 98
    .line 99
    .line 100
    move-object v0, p0

    .line 101
    check-cast v0, Ldvc;

    .line 102
    .line 103
    invoke-virtual {v0}, Ldvc;->g()Z

    .line 104
    .line 105
    .line 106
    move-result v0

    .line 107
    if-eqz v0, :cond_5

    .line 108
    .line 109
    move-object v0, p0

    .line 110
    check-cast v0, Ldvc;

    .line 111
    .line 112
    invoke-virtual {v0}, Ldvc;->d()V

    .line 113
    .line 114
    .line 115
    move-object v0, p0

    .line 116
    check-cast v0, Ldvc;

    .line 117
    .line 118
    const/4 v2, 0x0

    .line 119
    iput v2, v0, Ldvc;->g:I

    .line 120
    .line 121
    :cond_5
    monitor-exit p0

    .line 122
    :cond_6
    :goto_0
    return-object v1

    .line 123
    :goto_1
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 124
    throw v0

    .line 125
    :catchall_0
    move-exception v0

    .line 126
    goto :goto_1
.end method
