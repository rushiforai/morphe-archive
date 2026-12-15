.class public final Lhay;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labub;


# instance fields
.field private final a:Labug;

.field private final b:Labug;


# direct methods
.method public constructor <init>(Labug;Labug;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhay;->a:Labug;

    .line 5
    .line 6
    iput-object p2, p0, Lhay;->b:Labug;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()Lhax;
    .locals 4

    .line 1
    iget-object v0, p0, Lhay;->a:Labug;

    .line 2
    .line 3
    check-cast v0, Lhau;

    .line 4
    .line 5
    invoke-virtual {v0}, Lhau;->a()Lwsj;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    iget-object p0, p0, Lhay;->b:Labug;

    .line 10
    .line 11
    invoke-static {}, Lnqj;->b()Lycf;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    check-cast p0, Ljtd;

    .line 16
    .line 17
    invoke-virtual {p0}, Ljtd;->a()Lrpv;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    invoke-static {}, Lppx;->a()Lqhw;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    new-instance v3, Lhax;

    .line 26
    .line 27
    invoke-direct {v3, v0, v1, p0, v2}, Lhax;-><init>(Lwsj;Lycf;Lrpv;Lqhw;)V

    .line 28
    .line 29
    .line 30
    return-object v3
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lhay;->a()Lhax;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
