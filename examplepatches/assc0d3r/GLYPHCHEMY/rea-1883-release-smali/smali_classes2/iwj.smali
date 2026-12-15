.class public final synthetic Liwj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lfnq;


# instance fields
.field public final synthetic a:Z


# direct methods
.method public synthetic constructor <init>(Z)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-boolean p1, p0, Liwj;->a:Z

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(IJJ)V
    .locals 2

    .line 1
    const/4 v0, 0x4

    .line 2
    if-ne p1, v0, :cond_0

    .line 3
    .line 4
    iget-boolean p0, p0, Liwj;->a:Z

    .line 5
    .line 6
    if-eqz p0, :cond_4

    .line 7
    .line 8
    move p1, v0

    .line 9
    :cond_0
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    invoke-static {}, Liuu;->a()Lius;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    add-int/lit8 p1, p1, -0x1

    .line 18
    .line 19
    const/4 v1, 0x1

    .line 20
    if-eq p1, v1, :cond_3

    .line 21
    .line 22
    const/4 v1, 0x2

    .line 23
    if-eq p1, v1, :cond_2

    .line 24
    .line 25
    const/4 v1, 0x3

    .line 26
    if-eq p1, v1, :cond_1

    .line 27
    .line 28
    sget-object p1, Liut;->e:Liut;

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_1
    sget-object p1, Liut;->d:Liut;

    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_2
    sget-object p1, Liut;->c:Liut;

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_3
    sget-object p1, Liut;->b:Liut;

    .line 38
    .line 39
    :goto_0
    iput-object p1, v0, Lius;->a:Liut;

    .line 40
    .line 41
    invoke-virtual {v0, p2, p3}, Lius;->c(J)V

    .line 42
    .line 43
    .line 44
    invoke-virtual {v0, p4, p5}, Lius;->b(J)V

    .line 45
    .line 46
    .line 47
    invoke-virtual {v0}, Lius;->a()Liuu;

    .line 48
    .line 49
    .line 50
    move-result-object p1

    .line 51
    const-string p2, "WritingToolsAiCoreModelDownloadCallbackUtils.lambda$create$0->NotificationCenter.notify"

    .line 52
    .line 53
    invoke-static {p2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    :try_start_0
    invoke-virtual {p0, p1}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 57
    .line 58
    .line 59
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 60
    .line 61
    .line 62
    :cond_4
    return-void

    .line 63
    :catchall_0
    move-exception p0

    .line 64
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 65
    .line 66
    .line 67
    throw p0
.end method
