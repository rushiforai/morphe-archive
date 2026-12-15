.class public final Ljbr;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Ljbr;

.field public static final b:Lqge;

.field public static final c:Ljava/lang/String;

.field public static final d:I

.field public static final e:Landroid/net/Uri;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Ljbr;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Ljbr;->a:Ljbr;

    .line 7
    .line 8
    sget-object v0, Lqge;->a:Lxhg;

    .line 9
    .line 10
    const-string v0, "custom_sticker"

    .line 11
    .line 12
    invoke-static {v0}, Lqev;->p(Ljava/lang/String;)Lqge;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    sput-object v0, Ljbr;->b:Lqge;

    .line 17
    .line 18
    const-string v0, "com.google.android.apps.pixel.creativeassistant.ExternalStickerListActivity"

    .line 19
    .line 20
    sput-object v0, Ljbr;->c:Ljava/lang/String;

    .line 21
    .line 22
    const/16 v0, 0x200

    .line 23
    .line 24
    sput v0, Ljbr;->d:I

    .line 25
    .line 26
    const-string v0, "market://details?id=com.google.android.apps.bard"

    .line 27
    .line 28
    invoke-static {v0}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    const-string v1, "parse(...)"

    .line 33
    .line 34
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    sput-object v0, Ljbr;->e:Landroid/net/Uri;

    .line 38
    .line 39
    return-void
.end method
