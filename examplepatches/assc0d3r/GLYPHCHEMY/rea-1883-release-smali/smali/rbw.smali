.class public final Lrbw;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lomh;

.field public static final b:Lomd;

.field public static final c:Lomh;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "writing_tools"

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    sput-object v0, Lrbw;->a:Lomh;

    .line 9
    .line 10
    const v0, 0x7f1416f3

    .line 11
    .line 12
    .line 13
    invoke-static {v0}, Lomd;->c(I)Lomd;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    sput-object v0, Lrbw;->b:Lomd;

    .line 18
    .line 19
    const-string v0, "enable_writing_tools_cooperative_mode"

    .line 20
    .line 21
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    sput-object v0, Lrbw;->c:Lomh;

    .line 26
    .line 27
    return-void
.end method
