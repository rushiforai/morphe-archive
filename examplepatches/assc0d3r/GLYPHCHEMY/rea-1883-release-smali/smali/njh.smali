.class public final Lnjh;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lnja;

.field public final b:Ljava/util/Set;

.field public final c:Lwza;

.field public d:Lqic;

.field public e:Lyce;

.field public f:Lyce;

.field public g:I

.field public h:Lqev;


# direct methods
.method public constructor <init>(Ljava/util/function/Supplier;Lnjb;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/HashSet;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lnjh;->b:Ljava/util/Set;

    .line 10
    .line 11
    new-instance v0, Lwza;

    .line 12
    .line 13
    const/4 v1, 0x4

    .line 14
    invoke-direct {v0, v1}, Lwza;-><init>(I)V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Lnjh;->c:Lwza;

    .line 18
    .line 19
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    iget-object v0, v0, Lnqa;->c:Lycf;

    .line 24
    .line 25
    iput-object v0, p0, Lnjh;->e:Lyce;

    .line 26
    .line 27
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    iget-object v0, v0, Lnqa;->c:Lycf;

    .line 32
    .line 33
    iput-object v0, p0, Lnjh;->f:Lyce;

    .line 34
    .line 35
    const v0, 0x7fffffff

    .line 36
    .line 37
    .line 38
    iput v0, p0, Lnjh;->g:I

    .line 39
    .line 40
    new-instance v0, Lnja;

    .line 41
    .line 42
    invoke-direct {v0, p1, p2}, Lnja;-><init>(Ljava/util/function/Supplier;Lnjb;)V

    .line 43
    .line 44
    .line 45
    iput-object v0, p0, Lnjh;->a:Lnja;

    .line 46
    .line 47
    return-void
.end method


# virtual methods
.method public final a(Lnji;Lqif;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lnjh;->c:Lwza;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method
