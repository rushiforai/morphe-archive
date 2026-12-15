.class public final synthetic Ltck;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Function;


# instance fields
.field public final synthetic a:Ltbx;

.field public final synthetic b:Laalr;


# direct methods
.method public synthetic constructor <init>(Laalr;Ltbx;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltck;->b:Laalr;

    .line 5
    .line 6
    iput-object p2, p0, Ltck;->a:Ltbx;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final synthetic andThen(Ljava/util/function/Function;)Ljava/util/function/Function;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    iget-object v0, p0, Ltck;->a:Ltbx;

    .line 2
    .line 3
    iget-object v0, v0, Ltbx;->d:Ljava/util/Locale;

    .line 4
    .line 5
    check-cast p1, Lkzg;

    .line 6
    .line 7
    iget-object p0, p0, Ltck;->b:Laalr;

    .line 8
    .line 9
    iget-object p0, p0, Laalr;->d:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast p0, Limy;

    .line 12
    .line 13
    invoke-virtual {p0, v0, p1}, Limy;->o(Ljava/util/Locale;Lkzg;)Ltbu;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    invoke-static {p0}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    return-object p0
.end method

.method public final synthetic compose(Ljava/util/function/Function;)Ljava/util/function/Function;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
