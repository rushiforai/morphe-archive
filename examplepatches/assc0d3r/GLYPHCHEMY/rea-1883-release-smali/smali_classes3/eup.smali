.class public final Leup;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labsr;
.implements Labtl;
.implements Labtu;


# instance fields
.field a:Labug;

.field private final b:Leuq;

.field private final c:Leun;

.field private final d:Leup;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 19
    const/4 p0, 0x0

    throw p0
.end method

.method public constructor <init>(Leuq;Leun;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p0, p0, Leup;->d:Leup;

    .line 5
    .line 6
    iput-object p1, p0, Leup;->b:Leuq;

    .line 7
    .line 8
    iput-object p2, p0, Leup;->c:Leun;

    .line 9
    .line 10
    sget-object p1, Labtn;->a:Lixz;

    .line 11
    .line 12
    invoke-static {p1}, Labua;->b(Labug;)Labug;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    iput-object p1, p0, Leup;->a:Labug;

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final a()Labsw;
    .locals 0

    .line 1
    iget-object p0, p0, Leup;->a:Labug;

    .line 2
    .line 3
    invoke-interface {p0}, Labug;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Labsw;

    .line 8
    .line 9
    return-object p0
.end method
