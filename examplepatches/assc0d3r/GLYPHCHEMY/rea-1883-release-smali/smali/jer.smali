.class public final Ljer;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lqzm;

.field public final b:Lpmi;

.field public final c:Landroid/content/Context;

.field public d:Lpjh;

.field public e:Lpjh;


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljeq;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Ljeq;-><init>(Ljer;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Ljer;->b:Lpmi;

    .line 10
    .line 11
    iput-object p1, p0, Ljer;->c:Landroid/content/Context;

    .line 12
    .line 13
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    iput-object p1, p0, Ljer;->a:Lqzm;

    .line 18
    .line 19
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 1

    .line 1
    iget-object v0, p0, Ljer;->d:Lpjh;

    .line 2
    .line 3
    invoke-static {v0}, Lrhg;->d(Lpjh;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Ljer;->e:Lpjh;

    .line 7
    .line 8
    invoke-static {v0}, Lrhg;->d(Lpjh;)V

    .line 9
    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput-object v0, p0, Ljer;->d:Lpjh;

    .line 13
    .line 14
    iput-object v0, p0, Ljer;->e:Lpjh;

    .line 15
    .line 16
    return-void
.end method
