.class public abstract Llmc;
.super Llme;
.source "PG"


# instance fields
.field public final a:I

.field public final b:Landroid/os/Bundle;

.field final c:I

.field final synthetic d:Llmj;


# direct methods
.method public constructor <init>(Llmj;ILandroid/os/Bundle;I)V
    .locals 1

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Llmc;->d:Llmj;

    .line 5
    .line 6
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 7
    .line 8
    invoke-direct {p0, p1, v0}, Llme;-><init>(Llmj;Ljava/lang/Object;)V

    .line 9
    .line 10
    .line 11
    iput p2, p0, Llmc;->a:I

    .line 12
    .line 13
    iput-object p3, p0, Llmc;->b:Landroid/os/Bundle;

    .line 14
    .line 15
    iput p4, p0, Llmc;->c:I

    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method protected abstract a(Llhx;)V
.end method

.method protected abstract b()Z
.end method

.method protected final bridge synthetic c()V
    .locals 11

    .line 1
    iget v0, p0, Llmc;->a:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Llmc;->b()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_4

    .line 12
    .line 13
    iget-object v0, p0, Llmc;->d:Llmj;

    .line 14
    .line 15
    iget v3, p0, Llmc;->c:I

    .line 16
    .line 17
    invoke-virtual {v0, v1, v2, v3}, Llmj;->F(ILandroid/os/IInterface;I)Z

    .line 18
    .line 19
    .line 20
    new-instance v0, Llhx;

    .line 21
    .line 22
    const/4 v5, 0x0

    .line 23
    const/4 v6, 0x0

    .line 24
    const/4 v1, 0x1

    .line 25
    const/16 v2, 0x8

    .line 26
    .line 27
    const/4 v3, 0x0

    .line 28
    const/4 v4, 0x0

    .line 29
    invoke-direct/range {v0 .. v6}, Llhx;-><init>(IILandroid/app/PendingIntent;Ljava/lang/String;Ljava/lang/Integer;Landroid/os/Bundle;)V

    .line 30
    .line 31
    .line 32
    invoke-virtual {p0, v0}, Llmc;->a(Llhx;)V

    .line 33
    .line 34
    .line 35
    goto :goto_1

    .line 36
    :cond_0
    iget-object v3, p0, Llmc;->d:Llmj;

    .line 37
    .line 38
    iget v4, p0, Llmc;->c:I

    .line 39
    .line 40
    invoke-virtual {v3, v1, v2, v4}, Llmj;->F(ILandroid/os/IInterface;I)Z

    .line 41
    .line 42
    .line 43
    iget-object v4, p0, Llmc;->b:Landroid/os/Bundle;

    .line 44
    .line 45
    if-eqz v4, :cond_1

    .line 46
    .line 47
    const-string v5, "pendingIntent"

    .line 48
    .line 49
    invoke-virtual {v4, v5}, Landroid/os/Bundle;->getParcelable(Ljava/lang/String;)Landroid/os/Parcelable;

    .line 50
    .line 51
    .line 52
    move-result-object v4

    .line 53
    check-cast v4, Landroid/app/PendingIntent;

    .line 54
    .line 55
    move-object v7, v4

    .line 56
    goto :goto_0

    .line 57
    :cond_1
    move-object v7, v2

    .line 58
    :goto_0
    if-eq v0, v1, :cond_2

    .line 59
    .line 60
    const/16 v1, 0x15

    .line 61
    .line 62
    if-ne v0, v1, :cond_3

    .line 63
    .line 64
    move v0, v1

    .line 65
    :cond_2
    invoke-virtual {v3}, Llmj;->x()Ljava/lang/String;

    .line 66
    .line 67
    .line 68
    move-result-object v1

    .line 69
    const-string v4, "Must not be called on the main application thread"

    .line 70
    .line 71
    invoke-static {v4}, Llqe;->ap(Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    if-eqz v1, :cond_3

    .line 75
    .line 76
    iget-object v2, v3, Llmj;->a:Landroid/content/Context;

    .line 77
    .line 78
    sget-object v3, Llid;->d:Llid;

    .line 79
    .line 80
    invoke-virtual {v3, v2, v0, v1}, Llid;->m(Landroid/content/Context;ILjava/lang/String;)Landroid/os/Bundle;

    .line 81
    .line 82
    .line 83
    move-result-object v2

    .line 84
    :cond_3
    move v6, v0

    .line 85
    move-object v10, v2

    .line 86
    new-instance v4, Llhx;

    .line 87
    .line 88
    const/4 v8, 0x0

    .line 89
    const/4 v9, 0x0

    .line 90
    const/4 v5, 0x1

    .line 91
    invoke-direct/range {v4 .. v10}, Llhx;-><init>(IILandroid/app/PendingIntent;Ljava/lang/String;Ljava/lang/Integer;Landroid/os/Bundle;)V

    .line 92
    .line 93
    .line 94
    invoke-virtual {p0, v4}, Llmc;->a(Llhx;)V

    .line 95
    .line 96
    .line 97
    :cond_4
    :goto_1
    return-void
.end method
