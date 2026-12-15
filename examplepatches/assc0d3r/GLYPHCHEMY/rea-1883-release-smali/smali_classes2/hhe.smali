.class public final Lhhe;
.super Lnqf;
.source "PG"


# instance fields
.field final synthetic a:Lhhf;


# direct methods
.method public constructor <init>(Lhhf;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhhe;->a:Lhhf;

    .line 5
    .line 6
    const-string p1, "NotifyHWRInitializationFailed"

    .line 7
    .line 8
    invoke-direct {p0, p1}, Lnqf;-><init>(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 0

    .line 1
    iget-object p0, p0, Lhhe;->a:Lhhf;

    .line 2
    .line 3
    iget-object p0, p0, Lhhf;->k:Lhik;

    .line 4
    .line 5
    invoke-interface {p0}, Lhik;->G()V

    .line 6
    .line 7
    .line 8
    return-void
.end method
