.class public final Ladeh;
.super Ladcp;
.source "PG"


# instance fields
.field private final b:Lacvx;


# direct methods
.method public constructor <init>(Lacwc;Lacxw;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-direct {p0, p1, v0}, Ladcp;-><init>(Lacwc;Z)V

    .line 3
    .line 4
    .line 5
    invoke-static {p2, p0, p0}, Lzws;->C(Lacxw;Ljava/lang/Object;Lacvx;)Lacvx;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    iput-object p1, p0, Ladeh;->b:Lacvx;

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method protected final M()V
    .locals 1

    .line 1
    iget-object v0, p0, Ladeh;->b:Lacvx;

    .line 2
    .line 3
    invoke-static {v0, p0}, Ladzx;->t(Lacvx;Lacvx;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method
