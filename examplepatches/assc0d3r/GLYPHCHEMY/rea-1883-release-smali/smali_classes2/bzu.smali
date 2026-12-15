.class public final Lbzu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbzw;


# instance fields
.field final synthetic a:Lbzv;


# direct methods
.method public constructor <init>(Lbzv;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lbzu;->a:Lbzv;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Lcah;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final b()V
    .locals 0

    .line 1
    iget-object p0, p0, Lbzu;->a:Lbzv;

    .line 2
    .line 3
    iget-object p0, p0, Lbzv;->e:Lbzn;

    .line 4
    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lbzn;->a()V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method
