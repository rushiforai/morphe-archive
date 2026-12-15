.class public final Luqm;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Landroid/app/job/JobScheduler;

.field public b:Landroid/content/Context;

.field public c:Ljava/lang/Class;

.field public final d:I

.field public final e:I

.field public f:I

.field public g:I


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const-class v0, Lupz;

    .line 5
    .line 6
    iput-object v0, p0, Luqm;->c:Ljava/lang/Class;

    .line 7
    .line 8
    sget v0, Luqn;->a:I

    .line 9
    .line 10
    iput v0, p0, Luqm;->d:I

    .line 11
    .line 12
    sget v0, Luqn;->b:I

    .line 13
    .line 14
    iput v0, p0, Luqm;->e:I

    .line 15
    .line 16
    const/4 v0, 0x0

    .line 17
    iput v0, p0, Luqm;->f:I

    .line 18
    .line 19
    const/16 v0, 0x3fff

    .line 20
    .line 21
    iput v0, p0, Luqm;->g:I

    .line 22
    .line 23
    return-void
.end method


# virtual methods
.method public final a()Luqn;
    .locals 2

    .line 1
    iget-object v0, p0, Luqm;->a:Landroid/app/job/JobScheduler;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Luqm;->b:Landroid/content/Context;

    .line 6
    .line 7
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 8
    .line 9
    .line 10
    const-string v1, "jobscheduler"

    .line 11
    .line 12
    invoke-virtual {v0, v1}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    check-cast v0, Landroid/app/job/JobScheduler;

    .line 17
    .line 18
    iput-object v0, p0, Luqm;->a:Landroid/app/job/JobScheduler;

    .line 19
    .line 20
    :cond_0
    new-instance v0, Luqn;

    .line 21
    .line 22
    invoke-direct {v0, p0}, Luqn;-><init>(Luqm;)V

    .line 23
    .line 24
    .line 25
    return-object v0
.end method
