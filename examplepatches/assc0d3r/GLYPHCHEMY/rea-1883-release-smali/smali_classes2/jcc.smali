.class public final Ljcc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# instance fields
.field private final synthetic $cid:I

.field public final a:Ljava/lang/Object;

.field public final b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Labnj;I)V
    .locals 0

    .line 1
    iput p2, p0, Ljcc;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljcc;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p1, p0, Ljcc;->a:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Lfyv;Lwze;I)V
    .locals 0

    .line 11
    iput p3, p0, Ljcc;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ljcc;->b:Ljava/lang/Object;

    iput-object p2, p0, Ljcc;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljcp;Ljce;I)V
    .locals 0

    .line 12
    iput p3, p0, Ljcc;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ljcc;->a:Ljava/lang/Object;

    iput-object p2, p0, Ljcc;->b:Ljava/lang/Object;

    return-void
.end method

.method public static final a()[B
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    new-array v0, v0, [B

    .line 3
    .line 4
    return-object v0
.end method


# virtual methods
.method public final close()V
    .locals 7

    .line 1
    iget v0, p0, Ljcc;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_1

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-ne v0, v1, :cond_0

    .line 10
    .line 11
    :try_start_0
    iget-object p0, p0, Ljcc;->a:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast p0, Ljava/io/InputStream;

    .line 14
    .line 15
    invoke-virtual {p0}, Ljava/io/InputStream;->close()V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :catch_0
    move-exception v0

    .line 20
    move-object p0, v0

    .line 21
    move-object v6, p0

    .line 22
    sget-object p0, Lkst;->a:Lxhg;

    .line 23
    .line 24
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    const/16 v4, 0xa7

    .line 29
    .line 30
    const-string v5, "MicrophoneInputStreamWrapper.java"

    .line 31
    .line 32
    const-string v1, "Error closing MicrophoneDelegate"

    .line 33
    .line 34
    const-string v2, "com/google/android/apps/inputmethod/libs/voiceime/backend/ondevice/MicrophoneInputStreamWrapper$MicrophoneDelegate"

    .line 35
    .line 36
    const-string v3, "close"

    .line 37
    .line 38
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_0
    const/4 p0, 0x0

    .line 43
    throw p0

    .line 44
    :cond_1
    iget-object p0, p0, Ljcc;->b:Ljava/lang/Object;

    .line 45
    .line 46
    check-cast p0, Lfyv;

    .line 47
    .line 48
    invoke-virtual {p0}, Lfyv;->close()V

    .line 49
    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_2
    iget-object p0, p0, Ljcc;->a:Ljava/lang/Object;

    .line 53
    .line 54
    check-cast p0, Ljcp;

    .line 55
    .line 56
    invoke-virtual {p0}, Ljcp;->close()V

    .line 57
    .line 58
    .line 59
    :goto_0
    return-void
.end method
