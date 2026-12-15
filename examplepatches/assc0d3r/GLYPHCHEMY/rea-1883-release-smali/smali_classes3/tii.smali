.class public final Ltii;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:J

.field public final b:Z

.field final c:Lwze;

.field public volatile d:Z

.field public volatile e:Z

.field public final f:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public g:Z

.field public h:Z

.field i:I

.field public j:Z

.field public k:I

.field public l:Ljava/lang/String;

.field public volatile m:Lacjv;


# direct methods
.method public constructor <init>(JZLwze;Lacjv;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Ltii;->d:Z

    .line 6
    .line 7
    iput-boolean v0, p0, Ltii;->e:Z

    .line 8
    .line 9
    new-instance v1, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 10
    .line 11
    invoke-direct {v1, v0}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 12
    .line 13
    .line 14
    iput-object v1, p0, Ltii;->f:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 15
    .line 16
    iput-boolean v0, p0, Ltii;->g:Z

    .line 17
    .line 18
    iput-boolean v0, p0, Ltii;->h:Z

    .line 19
    .line 20
    iput v0, p0, Ltii;->i:I

    .line 21
    .line 22
    const/4 v1, 0x1

    .line 23
    iput-boolean v1, p0, Ltii;->j:Z

    .line 24
    .line 25
    iput v0, p0, Ltii;->k:I

    .line 26
    .line 27
    const-string v0, ""

    .line 28
    .line 29
    iput-object v0, p0, Ltii;->l:Ljava/lang/String;

    .line 30
    .line 31
    iput-wide p1, p0, Ltii;->a:J

    .line 32
    .line 33
    iput-boolean p3, p0, Ltii;->b:Z

    .line 34
    .line 35
    iput-object p4, p0, Ltii;->c:Lwze;

    .line 36
    .line 37
    iput-object p5, p0, Ltii;->m:Lacjv;

    .line 38
    .line 39
    return-void
.end method

.method public static a()Ltii;
    .locals 6

    .line 1
    new-instance v0, Ltii;

    .line 2
    .line 3
    sget-object v4, Lxei;->b:Lwze;

    .line 4
    .line 5
    const/4 v5, 0x0

    .line 6
    const-wide/16 v1, -0x1

    .line 7
    .line 8
    const/4 v3, 0x0

    .line 9
    invoke-direct/range {v0 .. v5}, Ltii;-><init>(JZLwze;Lacjv;)V

    .line 10
    .line 11
    .line 12
    const/4 v1, 0x1

    .line 13
    iput-boolean v1, v0, Ltii;->d:Z

    .line 14
    .line 15
    return-object v0
.end method


# virtual methods
.method final b()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Ltii;->j:Z

    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput v0, p0, Ltii;->k:I

    .line 6
    .line 7
    const-string v0, ""

    .line 8
    .line 9
    iput-object v0, p0, Ltii;->l:Ljava/lang/String;

    .line 10
    .line 11
    return-void
.end method
