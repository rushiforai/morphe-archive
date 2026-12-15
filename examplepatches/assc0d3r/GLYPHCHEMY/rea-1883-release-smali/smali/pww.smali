.class public final Lpww;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lomh;

.field public static final b:Lrfe;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "non_alphabet_keyboard_allow_list"

    .line 2
    .line 3
    const-string v1, "tca8418*"

    .line 4
    .line 5
    invoke-static {v0, v1}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sput-object v0, Lpww;->a:Lomh;

    .line 10
    .line 11
    invoke-static {v0}, Lrfe;->a(Lomh;)Lrfe;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lpww;->b:Lrfe;

    .line 16
    .line 17
    return-void
.end method
