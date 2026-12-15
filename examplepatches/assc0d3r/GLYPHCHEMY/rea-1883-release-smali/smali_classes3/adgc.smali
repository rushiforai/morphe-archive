.class final synthetic Ladgc;
.super Lacyn;
.source "PG"

# interfaces
.implements Lacxw;


# static fields
.field public static final a:Ladgc;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Ladgc;

    .line 2
    .line 3
    invoke-direct {v0}, Ladgc;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Ladgc;->a:Ladgc;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>()V
    .locals 6

    .line 1
    const-class v2, Ladgd;

    .line 2
    .line 3
    const-string v4, "createSegment(JLkotlinx/coroutines/channels/ChannelSegment;)Lkotlinx/coroutines/channels/ChannelSegment;"

    .line 4
    .line 5
    const/4 v5, 0x1

    .line 6
    const/4 v1, 0x2

    .line 7
    const-string v3, "createSegment"

    .line 8
    .line 9
    move-object v0, p0

    .line 10
    invoke-direct/range {v0 .. v5}, Lacyn;-><init>(ILjava/lang/Class;Ljava/lang/String;Ljava/lang/String;I)V

    .line 11
    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 6

    .line 1
    check-cast p1, Ljava/lang/Number;

    .line 2
    .line 3
    invoke-virtual {p1}, Ljava/lang/Number;->longValue()J

    .line 4
    .line 5
    .line 6
    move-result-wide v1

    .line 7
    move-object v3, p2

    .line 8
    check-cast v3, Ladgk;

    .line 9
    .line 10
    sget-object p0, Ladgd;->a:Ladgk;

    .line 11
    .line 12
    new-instance v0, Ladgk;

    .line 13
    .line 14
    invoke-virtual {v3}, Ladgk;->f()Ladgb;

    .line 15
    .line 16
    .line 17
    move-result-object v4

    .line 18
    const/4 v5, 0x0

    .line 19
    invoke-direct/range {v0 .. v5}, Ladgk;-><init>(JLadgk;Ladgb;I)V

    .line 20
    .line 21
    .line 22
    return-object v0
.end method
