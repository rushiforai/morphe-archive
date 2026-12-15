.class final Lsry;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lvgg;


# instance fields
.field private final a:Ltad;


# direct methods
.method public constructor <init>(Ltad;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lsry;->a:Ltad;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Lwoh;)Lycb;
    .locals 2

    .line 1
    sget-object v0, Lkzr;->a:Lkzr;

    .line 2
    .line 3
    const-class v0, Lkzr;

    .line 4
    .line 5
    const-string v1, "suggest_emoji_args"

    .line 6
    .line 7
    invoke-static {v0}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-static {p1, v1, v0}, Lswj;->f(Lwoh;Ljava/lang/String;Laayo;)Laayi;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    check-cast p1, Lkzr;

    .line 16
    .line 17
    iget-object v0, p1, Lkzr;->b:Ljava/lang/String;

    .line 18
    .line 19
    iget-object v0, p1, Lkzr;->c:Ljava/lang/String;

    .line 20
    .line 21
    iget-object p0, p0, Lsry;->a:Ltad;

    .line 22
    .line 23
    invoke-interface {p0, p1}, Ltad;->x(Lkzr;)V

    .line 24
    .line 25
    .line 26
    sget-object p0, Lvgh;->a:Lwoi;

    .line 27
    .line 28
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    return-object p0
.end method
