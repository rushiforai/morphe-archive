.class public final synthetic Ladhi;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lacxs;

.field private static final b:Lacxw;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lexv;

    .line 2
    .line 3
    const/16 v1, 0xc

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lexv;-><init>(I)V

    .line 6
    .line 7
    .line 8
    sput-object v0, Ladhi;->a:Lacxs;

    .line 9
    .line 10
    new-instance v0, Lacvz;

    .line 11
    .line 12
    const/4 v1, 0x5

    .line 13
    invoke-direct {v0, v1}, Lacvz;-><init>(I)V

    .line 14
    .line 15
    .line 16
    sput-object v0, Ladhi;->b:Lacxw;

    .line 17
    .line 18
    return-void
.end method

.method public static final a(Ladhd;)Ladhd;
    .locals 4

    .line 1
    instance-of v0, p0, Ladjb;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    instance-of v0, p0, Ladhb;

    .line 6
    .line 7
    sget-object v1, Ladhi;->a:Lacxs;

    .line 8
    .line 9
    sget-object v2, Ladhi;->b:Lacxw;

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    move-object v0, p0

    .line 14
    check-cast v0, Ladhb;

    .line 15
    .line 16
    iget-object v3, v0, Ladhb;->a:Lacxs;

    .line 17
    .line 18
    if-ne v3, v1, :cond_0

    .line 19
    .line 20
    iget-object v0, v0, Ladhb;->b:Lacxw;

    .line 21
    .line 22
    if-eq v0, v2, :cond_1

    .line 23
    .line 24
    :cond_0
    new-instance v0, Ladhb;

    .line 25
    .line 26
    invoke-direct {v0, p0, v1, v2}, Ladhb;-><init>(Ladhd;Lacxs;Lacxw;)V

    .line 27
    .line 28
    .line 29
    move-object p0, v0

    .line 30
    :cond_1
    return-object p0
.end method
