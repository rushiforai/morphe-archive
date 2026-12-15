.class public final Lqkt;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/Class;

.field public final b:Ljava/lang/Class;

.field public final c:Lqku;

.field public final d:Lwys;

.field public final e:Lwza;

.field public f:Lqkn;

.field public final g:I


# direct methods
.method public constructor <init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lwys;

    .line 5
    .line 6
    const/4 v1, 0x4

    .line 7
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lqkt;->d:Lwys;

    .line 11
    .line 12
    new-instance v0, Lwza;

    .line 13
    .line 14
    invoke-direct {v0, v1}, Lwza;-><init>(I)V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Lqkt;->e:Lwza;

    .line 18
    .line 19
    iput p1, p0, Lqkt;->g:I

    .line 20
    .line 21
    iput-object p2, p0, Lqkt;->a:Ljava/lang/Class;

    .line 22
    .line 23
    iput-object p3, p0, Lqkt;->b:Ljava/lang/Class;

    .line 24
    .line 25
    iput-object p4, p0, Lqkt;->c:Lqku;

    .line 26
    .line 27
    return-void
.end method


# virtual methods
.method public final a(Lqge;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lqkt;->d:Lwys;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lwys;->h(Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final b(Ljava/lang/String;Ljava/lang/Object;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lqkt;->e:Lwza;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method
