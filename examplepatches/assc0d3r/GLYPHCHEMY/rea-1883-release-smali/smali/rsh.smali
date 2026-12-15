.class public final synthetic Lrsh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/IntFunction;


# instance fields
.field public final synthetic a:Lrwt;


# direct methods
.method public synthetic constructor <init>(Lrwt;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lrsh;->a:Lrwt;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final apply(I)Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Lrsh;->a:Lrwt;

    .line 2
    .line 3
    iget-object p0, p0, Lrwt;->d:Laaxu;

    .line 4
    .line 5
    invoke-interface {p0, p1}, Laaxu;->get(I)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    check-cast p0, Ljava/lang/String;

    .line 10
    .line 11
    return-object p0
.end method
