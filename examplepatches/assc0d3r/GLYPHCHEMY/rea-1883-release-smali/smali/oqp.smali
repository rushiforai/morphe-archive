.class public final Loqp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqzf;


# static fields
.field public static final a:Lxhg;

.field public static final d:Lpjh;


# instance fields
.field public volatile b:I

.field public final c:Lsgf;

.field private final e:Ladci;

.field private f:Z

.field private volatile g:Ljava/lang/Runnable;

.field private final h:Lomf;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lpjh;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Loqp;->d:Lpjh;

    .line 7
    .line 8
    const-string v0, "com/google/android/libraries/inputmethod/freecursor/SpaceLongPressFreeCursorDefaultValueSupplier"

    .line 9
    .line 10
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Loqp;->a:Lxhg;

    .line 15
    .line 16
    return-void
.end method

.method public constructor <init>(Lsgf;Ladci;)V
    .locals 2

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    const-string v0, "coroutineScope"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    iput-object p1, p0, Loqp;->c:Lsgf;

    .line 12
    .line 13
    iput-object p2, p0, Loqp;->e:Ladci;

    .line 14
    .line 15
    const/4 p1, 0x1

    .line 16
    iput-boolean p1, p0, Loqp;->f:Z

    .line 17
    .line 18
    new-instance p1, Lfhl;

    .line 19
    .line 20
    const/16 v0, 0x10

    .line 21
    .line 22
    invoke-direct {p1, p0, v0}, Lfhl;-><init>(Ljava/lang/Object;I)V

    .line 23
    .line 24
    .line 25
    iput-object p1, p0, Loqp;->h:Lomf;

    .line 26
    .line 27
    sget-object v0, Loou;->T:Lomh;

    .line 28
    .line 29
    invoke-interface {v0, p1}, Lomh;->i(Lomf;)V

    .line 30
    .line 31
    .line 32
    new-instance p1, Lbtr;

    .line 33
    .line 34
    const/16 v0, 0xa

    .line 35
    .line 36
    const/4 v1, 0x0

    .line 37
    invoke-direct {p1, p0, v1, v0}, Lbtr;-><init>(Loqp;Lacvx;I)V

    .line 38
    .line 39
    .line 40
    const/4 p0, 0x3

    .line 41
    const/4 v0, 0x0

    .line 42
    invoke-static {p2, v1, v0, p1, p0}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 43
    .line 44
    .line 45
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 2

    .line 1
    iget v0, p0, Loqp;->b:I

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->F(I)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget-boolean v1, p0, Loqp;->f:Z

    .line 8
    .line 9
    if-eq v1, v0, :cond_0

    .line 10
    .line 11
    iput-boolean v0, p0, Loqp;->f:Z

    .line 12
    .line 13
    iget-object p0, p0, Loqp;->g:Ljava/lang/Runnable;

    .line 14
    .line 15
    if-eqz p0, :cond_0

    .line 16
    .line 17
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 18
    .line 19
    .line 20
    :cond_0
    return-void
.end method

.method public final c(Ljava/lang/Runnable;)V
    .locals 0

    .line 1
    iput-object p1, p0, Loqp;->g:Ljava/lang/Runnable;

    .line 2
    .line 3
    return-void
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    iget p0, p0, Loqp;->b:I

    .line 2
    .line 3
    invoke-static {p0}, Lpjh;->F(I)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method
