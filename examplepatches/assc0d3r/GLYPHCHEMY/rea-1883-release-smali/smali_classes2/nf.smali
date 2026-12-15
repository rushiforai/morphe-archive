.class public final Lnf;
.super Lcfp;
.source "PG"


# instance fields
.field public final a:Lcsv;

.field final synthetic b:Lapc;


# direct methods
.method public constructor <init>(Lapc;)V
    .locals 2

    .line 1
    iput-object p1, p0, Lnf;->b:Lapc;

    .line 2
    .line 3
    invoke-direct {p0}, Lcfp;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance v0, Lcsv;

    .line 7
    .line 8
    new-instance v1, Lacjv;

    .line 9
    .line 10
    invoke-direct {v1, p1}, Lacjv;-><init>(Ljava/lang/Object;)V

    .line 11
    .line 12
    .line 13
    invoke-direct {v0, v1}, Lcsv;-><init>(Lacjv;)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {v0, p0}, Lcsv;->q(Lcfp;)V

    .line 17
    .line 18
    .line 19
    iput-object v0, p0, Lnf;->a:Lcsv;

    .line 20
    .line 21
    return-void
.end method


# virtual methods
.method protected final a()V
    .locals 0

    .line 1
    return-void
.end method
