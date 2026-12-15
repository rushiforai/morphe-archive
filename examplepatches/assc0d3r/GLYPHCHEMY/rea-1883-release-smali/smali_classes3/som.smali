.class public final Lsom;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lnqq;


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:Ljava/util/Set;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/biasing/contactsaccessor/impl/ProfileImporter"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lsom;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-static {}, Lxku;->p()Ljava/util/Set;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    iput-object v0, p0, Lsom;->b:Ljava/util/Set;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final b()V
    .locals 0

    .line 1
    iget-object p0, p0, Lsom;->b:Ljava/util/Set;

    .line 2
    .line 3
    invoke-interface {p0}, Ljava/util/Set;->clear()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final c()V
    .locals 0

    .line 1
    return-void
.end method

.method public final d([Ljava/lang/Object;)V
    .locals 4

    .line 1
    const-string v0, "is_user_profile"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lnqx;->x([Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    instance-of v1, v0, Ljava/lang/Number;

    .line 8
    .line 9
    if-eqz v1, :cond_2

    .line 10
    .line 11
    check-cast v0, Ljava/lang/Number;

    .line 12
    .line 13
    invoke-virtual {v0}, Ljava/lang/Number;->longValue()J

    .line 14
    .line 15
    .line 16
    move-result-wide v0

    .line 17
    const-wide/16 v2, 0x0

    .line 18
    .line 19
    cmp-long v0, v0, v2

    .line 20
    .line 21
    if-eqz v0, :cond_2

    .line 22
    .line 23
    const-string v0, "display_name"

    .line 24
    .line 25
    invoke-static {p1, v0}, Lnqx;->x([Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    instance-of v0, p1, Ljava/lang/String;

    .line 30
    .line 31
    if-eqz v0, :cond_0

    .line 32
    .line 33
    check-cast p1, Ljava/lang/String;

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_0
    sget-object p1, Lnqx;->a:Lxhg;

    .line 37
    .line 38
    sget-object v0, Lood;->a:Lood;

    .line 39
    .line 40
    invoke-virtual {p1, v0}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    const/16 v0, 0x25

    .line 45
    .line 46
    const-string v1, "ProfileDataManager.java"

    .line 47
    .line 48
    const-string v2, "com/google/android/libraries/inputmethod/contentdata/ProfileDataManager"

    .line 49
    .line 50
    const-string v3, "getProfileDisplayNamePrimary"

    .line 51
    .line 52
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 53
    .line 54
    .line 55
    move-result-object p1

    .line 56
    check-cast p1, Lxhd;

    .line 57
    .line 58
    const-string v0, "Unexpected type for profile display name"

    .line 59
    .line 60
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 61
    .line 62
    .line 63
    const-string p1, ""

    .line 64
    .line 65
    :goto_0
    invoke-static {p1}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 66
    .line 67
    .line 68
    move-result v0

    .line 69
    if-eqz v0, :cond_1

    .line 70
    .line 71
    sget-object p0, Lsom;->a:Lxhg;

    .line 72
    .line 73
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    check-cast p0, Lxhd;

    .line 78
    .line 79
    const/16 p1, 0x21

    .line 80
    .line 81
    const-string v0, "ProfileImporter.java"

    .line 82
    .line 83
    const-string v1, "com/google/android/libraries/inputmethod/voice/smartdictation/service/biasing/contactsaccessor/impl/ProfileImporter"

    .line 84
    .line 85
    const-string v2, "handleOneRecord"

    .line 86
    .line 87
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 88
    .line 89
    .line 90
    move-result-object p0

    .line 91
    check-cast p0, Lxhd;

    .line 92
    .line 93
    const-string p1, "Skip empty device user name record [SD]"

    .line 94
    .line 95
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 96
    .line 97
    .line 98
    goto :goto_1

    .line 99
    :cond_1
    iget-object p0, p0, Lsom;->b:Ljava/util/Set;

    .line 100
    .line 101
    invoke-interface {p0, p1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 102
    .line 103
    .line 104
    :cond_2
    :goto_1
    return-void
.end method

.method public final e()Lwyx;
    .locals 0

    .line 1
    iget-object p0, p0, Lsom;->b:Ljava/util/Set;

    .line 2
    .line 3
    invoke-static {p0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final g()V
    .locals 0

    .line 1
    iget-object p0, p0, Lsom;->b:Ljava/util/Set;

    .line 2
    .line 3
    invoke-interface {p0}, Ljava/util/Set;->clear()V

    .line 4
    .line 5
    .line 6
    return-void
.end method
