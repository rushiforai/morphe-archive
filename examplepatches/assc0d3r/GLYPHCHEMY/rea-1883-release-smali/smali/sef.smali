.class public final Lsef;
.super Lpmi;
.source "PG"


# instance fields
.field final synthetic a:Lseg;


# direct methods
.method public constructor <init>(Lseg;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lsef;->a:Lseg;

    .line 2
    .line 3
    invoke-direct {p0}, Lpmi;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final c()V
    .locals 1

    .line 1
    iget-object p0, p0, Lsef;->a:Lseg;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    iput-object v0, p0, Lseg;->d:Lpfx;

    .line 5
    .line 6
    iget-object p0, p0, Lseg;->c:Lseu;

    .line 7
    .line 8
    invoke-virtual {p0}, Lseu;->a()Lsei;

    .line 9
    .line 10
    .line 11
    return-void
.end method
