.class public final Luwj;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Landroid/content/Context;

.field public final b:Ljava/lang/String;

.field public final c:Ljava/lang/String;

.field public final d:Ljava/lang/String;

.field public final e:Lwsj;

.field public final f:Lwsj;

.field public final g:Lactd;

.field public final h:Lwrk;

.field public final i:Lwrk;

.field public final j:Lwrk;

.field public final k:Lvlw;

.field public final l:Lya;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lwrk;Ljava/lang/String;Lactd;Lactd;Lya;Lwrk;Lwrk;Lwrk;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Luwj;->a:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p4, p0, Luwj;->g:Lactd;

    .line 7
    .line 8
    invoke-virtual {p1}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object p4

    .line 12
    iput-object p4, p0, Luwj;->b:Ljava/lang/String;

    .line 13
    .line 14
    sget p4, Luvf;->b:I

    .line 15
    .line 16
    invoke-virtual {p1}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object p4

    .line 20
    invoke-static {}, Luvf;->c()Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    invoke-static {p4, v0}, Luvf;->d(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object p4

    .line 28
    iput-object p4, p0, Luwj;->c:Ljava/lang/String;

    .line 29
    .line 30
    invoke-virtual {p2}, Lwrk;->f()Z

    .line 31
    .line 32
    .line 33
    move-result p4

    .line 34
    if-eqz p4, :cond_0

    .line 35
    .line 36
    invoke-virtual {p2}, Lwrk;->b()Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object p2

    .line 40
    check-cast p2, Luvy;

    .line 41
    .line 42
    :cond_0
    iput-object p3, p0, Luwj;->d:Ljava/lang/String;

    .line 43
    .line 44
    new-instance p2, Lhnm;

    .line 45
    .line 46
    const/16 p3, 0xc

    .line 47
    .line 48
    const/4 p4, 0x0

    .line 49
    invoke-direct {p2, p1, p5, p3, p4}, Lhnm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 50
    .line 51
    .line 52
    invoke-static {p2}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 53
    .line 54
    .line 55
    move-result-object p2

    .line 56
    iput-object p2, p0, Luwj;->e:Lwsj;

    .line 57
    .line 58
    new-instance p2, Lvlw;

    .line 59
    .line 60
    invoke-direct {p2, p1}, Lvlw;-><init>(Landroid/content/Context;)V

    .line 61
    .line 62
    .line 63
    iput-object p2, p0, Luwj;->k:Lvlw;

    .line 64
    .line 65
    new-instance p1, Luwp;

    .line 66
    .line 67
    const/4 p2, 0x1

    .line 68
    invoke-direct {p1, p0, p2}, Luwp;-><init>(Ljava/lang/Object;I)V

    .line 69
    .line 70
    .line 71
    invoke-static {p1}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 72
    .line 73
    .line 74
    move-result-object p1

    .line 75
    iput-object p1, p0, Luwj;->f:Lwsj;

    .line 76
    .line 77
    iput-object p6, p0, Luwj;->l:Lya;

    .line 78
    .line 79
    iput-object p7, p0, Luwj;->h:Lwrk;

    .line 80
    .line 81
    iput-object p8, p0, Luwj;->i:Lwrk;

    .line 82
    .line 83
    iput-object p9, p0, Luwj;->j:Lwrk;

    .line 84
    .line 85
    return-void
.end method
