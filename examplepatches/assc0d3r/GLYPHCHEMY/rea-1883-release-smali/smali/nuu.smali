.class final Lnuu;
.super Lchl;
.source "PG"


# direct methods
.method public constructor <init>(Lnuv;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    invoke-direct {p0}, Lchl;-><init>()V

    .line 5
    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "INSERT OR REPLACE INTO `emoji_kitchen_concept_map` (`concept`,`popularity`,`emoji_1`,`emoji_2`) VALUES (?,?,?,?)"

    .line 2
    .line 3
    return-object p0
.end method

.method public final bridge synthetic b(Lckx;Ljava/lang/Object;)V
    .locals 0

    .line 1
    check-cast p2, Lnub;

    .line 2
    .line 3
    const/4 p0, 0x0

    .line 4
    throw p0
.end method
