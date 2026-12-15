.class public final Lfjp;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public b:Ljava/lang/Integer;

.field public c:Ljava/lang/Integer;

.field public d:Ljava/lang/String;

.field public e:Ljava/lang/String;

.field public f:Lsei;

.field public g:Lsej;

.field public final h:Loki;

.field public i:I

.field private final j:Ljava/util/function/Supplier;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/agenticdictation/extension/RamblerUndoStateMachine"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfjp;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Loki;Ljava/util/function/Supplier;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    iput v0, p0, Lfjp;->i:I

    .line 6
    .line 7
    iput-object p1, p0, Lfjp;->h:Loki;

    .line 8
    .line 9
    iput-object p2, p0, Lfjp;->j:Ljava/util/function/Supplier;

    .line 10
    .line 11
    return-void
.end method

.method public static d()Z
    .locals 1

    .line 1
    sget-object v0, Lndf;->a:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    return v0
.end method


# virtual methods
.method public final a(Ljava/lang/String;I)V
    .locals 4

    .line 1
    iget-object v0, p0, Lfjp;->j:Ljava/util/function/Supplier;

    .line 2
    .line 3
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lpfg;

    .line 8
    .line 9
    sget-object v1, Lxwj;->j:Lxwj;

    .line 10
    .line 11
    invoke-static {v1}, Lsey;->a(Lxwj;)Lsey;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    const v2, 0x7f140036

    .line 16
    .line 17
    .line 18
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    iput-object v2, v1, Lsey;->d:Ljava/lang/Integer;

    .line 23
    .line 24
    iget-byte v2, v1, Lsey;->f:B

    .line 25
    .line 26
    or-int/lit8 v2, v2, 0x10

    .line 27
    .line 28
    sget-object v3, Lsed;->b:Lsed;

    .line 29
    .line 30
    iput-object v3, v1, Lsey;->e:Lsed;

    .line 31
    .line 32
    int-to-byte v2, v2

    .line 33
    or-int/lit8 v2, v2, 0x20

    .line 34
    .line 35
    int-to-byte v2, v2

    .line 36
    iput-byte v2, v1, Lsey;->f:B

    .line 37
    .line 38
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 39
    .line 40
    .line 41
    move-result-object p2

    .line 42
    invoke-virtual {v1, p2}, Lsey;->d(Ljava/lang/Integer;)V

    .line 43
    .line 44
    .line 45
    invoke-virtual {v1}, Lsey;->c()V

    .line 46
    .line 47
    .line 48
    const/16 p2, -0x27d3

    .line 49
    .line 50
    invoke-virtual {v1}, Lsey;->b()Lsea;

    .line 51
    .line 52
    .line 53
    move-result-object v1

    .line 54
    invoke-static {p2, v1}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 55
    .line 56
    .line 57
    move-result-object p2

    .line 58
    iget-object v1, p0, Lfjp;->h:Loki;

    .line 59
    .line 60
    invoke-virtual {v1, p2}, Loki;->O(Lojj;)V

    .line 61
    .line 62
    .line 63
    invoke-interface {v0}, Lpfg;->n()V

    .line 64
    .line 65
    .line 66
    :try_start_0
    iget-object p0, p0, Lfjp;->e:Ljava/lang/String;

    .line 67
    .line 68
    if-eqz p0, :cond_0

    .line 69
    .line 70
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 71
    .line 72
    .line 73
    move-result p0

    .line 74
    goto :goto_0

    .line 75
    :cond_0
    sget-object p0, Lndf;->V:Lomh;

    .line 76
    .line 77
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    check-cast p0, Ljava/lang/Long;

    .line 82
    .line 83
    invoke-virtual {p0}, Ljava/lang/Long;->intValue()I

    .line 84
    .line 85
    .line 86
    move-result p0

    .line 87
    :goto_0
    const/4 p2, 0x0

    .line 88
    invoke-interface {v0, p0, p2}, Lpfg;->t(II)V

    .line 89
    .line 90
    .line 91
    invoke-interface {v0, p1}, Lpfg;->a(Ljava/lang/CharSequence;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 92
    .line 93
    .line 94
    invoke-interface {v0}, Lpfg;->u()V

    .line 95
    .line 96
    .line 97
    return-void

    .line 98
    :catchall_0
    move-exception p0

    .line 99
    invoke-interface {v0}, Lpfg;->u()V

    .line 100
    .line 101
    .line 102
    throw p0
.end method

.method public final b()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lfjp;->c:Ljava/lang/Integer;

    .line 3
    .line 4
    iput-object v0, p0, Lfjp;->d:Ljava/lang/String;

    .line 5
    .line 6
    iput-object v0, p0, Lfjp;->e:Ljava/lang/String;

    .line 7
    .line 8
    const/4 v0, 0x1

    .line 9
    iput v0, p0, Lfjp;->i:I

    .line 10
    .line 11
    return-void
.end method

.method public final c()V
    .locals 1

    .line 1
    iget-object v0, p0, Lfjp;->g:Lsej;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lsej;->d()V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-virtual {p0}, Lfjp;->b()V

    .line 9
    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput-object v0, p0, Lfjp;->b:Ljava/lang/Integer;

    .line 13
    .line 14
    return-void
.end method
