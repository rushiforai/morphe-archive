.class public final Lemu;
.super Llog;
.source "PG"


# static fields
.field public static final CREATOR:Landroid/os/Parcelable$Creator;


# instance fields
.field public final a:Ljava/lang/String;

.field public final b:Landroid/os/Bundle;

.field public final c:Ljava/lang/String;

.field private volatile transient d:Lwze;

.field private final e:[B


# direct methods
.method static constructor <clinit>()V
    .locals 8

    .line 1
    invoke-static {}, Leol;->a()Leok;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-string v1, "FunctionCall"

    .line 6
    .line 7
    iput-object v1, v0, Leok;->f:Ljava/lang/String;

    .line 8
    .line 9
    const/4 v1, 0x6

    .line 10
    invoke-virtual {v0, v1}, Leok;->b(I)V

    .line 11
    .line 12
    .line 13
    const-string v2, "The function call schema"

    .line 14
    .line 15
    iput-object v2, v0, Leok;->a:Ljava/lang/String;

    .line 16
    .line 17
    invoke-static {}, Leol;->a()Leok;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    const/4 v3, 0x1

    .line 22
    invoke-virtual {v2, v3}, Leok;->b(I)V

    .line 23
    .line 24
    .line 25
    const-string v4, "The function name"

    .line 26
    .line 27
    iput-object v4, v2, Leok;->a:Ljava/lang/String;

    .line 28
    .line 29
    invoke-virtual {v2}, Leok;->a()Leol;

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    invoke-static {}, Leol;->a()Leok;

    .line 34
    .line 35
    .line 36
    move-result-object v4

    .line 37
    const/4 v5, 0x5

    .line 38
    invoke-virtual {v4, v5}, Leok;->b(I)V

    .line 39
    .line 40
    .line 41
    const-string v5, "An array of function arguments in an OBJECT format, e.g. [{\'argName\': \'argName1\', \'argValue\': \'argValue1\'}, {\'argName\': \'argName2\', \'argValue\': 123.0}]"

    .line 42
    .line 43
    iput-object v5, v4, Leok;->a:Ljava/lang/String;

    .line 44
    .line 45
    invoke-static {}, Leol;->a()Leok;

    .line 46
    .line 47
    .line 48
    move-result-object v5

    .line 49
    invoke-virtual {v5, v1}, Leok;->b(I)V

    .line 50
    .line 51
    .line 52
    const-string v1, "The function argument root schema, which contains the argument name and its value."

    .line 53
    .line 54
    iput-object v1, v5, Leok;->a:Ljava/lang/String;

    .line 55
    .line 56
    invoke-static {}, Leol;->a()Leok;

    .line 57
    .line 58
    .line 59
    move-result-object v1

    .line 60
    invoke-virtual {v1, v3}, Leok;->b(I)V

    .line 61
    .line 62
    .line 63
    const-string v3, "The argument name"

    .line 64
    .line 65
    iput-object v3, v1, Leok;->a:Ljava/lang/String;

    .line 66
    .line 67
    invoke-virtual {v1}, Leok;->a()Leol;

    .line 68
    .line 69
    .line 70
    move-result-object v1

    .line 71
    sget-object v3, Lemt;->a:Leol;

    .line 72
    .line 73
    const-string v6, "argName"

    .line 74
    .line 75
    const-string v7, "argValue"

    .line 76
    .line 77
    invoke-static {v6, v1, v7, v3}, Lwze;->l(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 78
    .line 79
    .line 80
    move-result-object v1

    .line 81
    iput-object v1, v5, Leok;->g:Ljava/util/Map;

    .line 82
    .line 83
    invoke-static {v6, v7}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 84
    .line 85
    .line 86
    move-result-object v1

    .line 87
    iput-object v1, v5, Leok;->e:Ljava/util/List;

    .line 88
    .line 89
    invoke-static {v6, v7}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 90
    .line 91
    .line 92
    move-result-object v1

    .line 93
    iput-object v1, v5, Leok;->c:Ljava/util/List;

    .line 94
    .line 95
    invoke-virtual {v5}, Leok;->a()Leol;

    .line 96
    .line 97
    .line 98
    move-result-object v1

    .line 99
    iput-object v1, v4, Leok;->b:Leol;

    .line 100
    .line 101
    invoke-virtual {v4}, Leok;->a()Leol;

    .line 102
    .line 103
    .line 104
    move-result-object v1

    .line 105
    const-string v3, "name"

    .line 106
    .line 107
    const-string v4, "args"

    .line 108
    .line 109
    invoke-static {v3, v2, v4, v1}, Lwze;->l(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 110
    .line 111
    .line 112
    move-result-object v1

    .line 113
    iput-object v1, v0, Leok;->g:Ljava/util/Map;

    .line 114
    .line 115
    invoke-static {v3, v4}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 116
    .line 117
    .line 118
    move-result-object v1

    .line 119
    iput-object v1, v0, Leok;->e:Ljava/util/List;

    .line 120
    .line 121
    invoke-static {v3, v4}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 122
    .line 123
    .line 124
    move-result-object v1

    .line 125
    iput-object v1, v0, Leok;->c:Ljava/util/List;

    .line 126
    .line 127
    invoke-virtual {v0}, Leok;->a()Leol;

    .line 128
    .line 129
    .line 130
    new-instance v0, Lddy;

    .line 131
    .line 132
    const/16 v1, 0x10

    .line 133
    .line 134
    invoke-direct {v0, v1}, Lddy;-><init>(I)V

    .line 135
    .line 136
    .line 137
    sput-object v0, Lemu;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 138
    .line 139
    return-void
.end method

.method public constructor <init>(Ljava/lang/String;Landroid/os/Bundle;Ljava/lang/String;[B)V
    .locals 1

    .line 1
    invoke-direct {p0}, Llog;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Lemu;->d:Lwze;

    .line 6
    .line 7
    iput-object p1, p0, Lemu;->a:Ljava/lang/String;

    .line 8
    .line 9
    iput-object p2, p0, Lemu;->b:Landroid/os/Bundle;

    .line 10
    .line 11
    iput-object p3, p0, Lemu;->c:Ljava/lang/String;

    .line 12
    .line 13
    if-eqz p4, :cond_0

    .line 14
    .line 15
    invoke-virtual {p4}, [B->clone()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    move-object v0, p1

    .line 20
    check-cast v0, [B

    .line 21
    .line 22
    :cond_0
    iput-object v0, p0, Lemu;->e:[B

    .line 23
    .line 24
    return-void
.end method


# virtual methods
.method public final a()Lwze;
    .locals 2

    .line 1
    iget-object v0, p0, Lemu;->d:Lwze;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lemu;->b:Landroid/os/Bundle;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    invoke-static {v1}, Lfhf;->t(Landroid/os/Bundle;)Lwze;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iput-object v0, p0, Lemu;->d:Lwze;

    .line 14
    .line 15
    :cond_0
    return-object v0
.end method

.method public final b()[B
    .locals 0

    .line 1
    iget-object p0, p0, Lemu;->e:[B

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    return-object p0

    .line 7
    :cond_0
    invoke-virtual {p0}, [B->clone()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, [B

    .line 12
    .line 13
    return-object p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 3

    .line 1
    invoke-virtual {p0}, Lemu;->a()Lwze;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {v0}, Lwze;->isEmpty()Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    iget-object p0, p0, Lemu;->a:Ljava/lang/String;

    .line 14
    .line 15
    new-instance v1, Lwrg;

    .line 16
    .line 17
    const-string v2, ", "

    .line 18
    .line 19
    invoke-direct {v1, v2}, Lwrg;-><init>(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    invoke-static {v0, v1}, Lswq;->q(Ljava/util/Map;Lwrg;)Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    new-instance v1, Ljava/lang/StringBuilder;

    .line 27
    .line 28
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 29
    .line 30
    .line 31
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 32
    .line 33
    .line 34
    const/16 p0, 0x28

    .line 35
    .line 36
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 37
    .line 38
    .line 39
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 40
    .line 41
    .line 42
    const/16 p0, 0x29

    .line 43
    .line 44
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 45
    .line 46
    .line 47
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    goto :goto_0

    .line 52
    :cond_0
    iget-object p0, p0, Lemu;->a:Ljava/lang/String;

    .line 53
    .line 54
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    const-string v0, "()"

    .line 59
    .line 60
    invoke-virtual {p0, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    :goto_0
    return-object p0
.end method

.method public final writeToParcel(Landroid/os/Parcel;I)V
    .locals 2

    .line 1
    iget-object p2, p0, Lemu;->a:Ljava/lang/String;

    .line 2
    .line 3
    const/16 v0, 0x4f45

    .line 4
    .line 5
    invoke-static {p1, v0}, Llqe;->n(Landroid/os/Parcel;I)I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    const/4 v1, 0x1

    .line 10
    invoke-static {p1, v1, p2}, Llqe;->G(Landroid/os/Parcel;ILjava/lang/String;)V

    .line 11
    .line 12
    .line 13
    const/4 p2, 0x2

    .line 14
    iget-object v1, p0, Lemu;->b:Landroid/os/Bundle;

    .line 15
    .line 16
    invoke-static {p1, p2, v1}, Llqe;->w(Landroid/os/Parcel;ILandroid/os/Bundle;)V

    .line 17
    .line 18
    .line 19
    const/4 p2, 0x3

    .line 20
    iget-object v1, p0, Lemu;->c:Ljava/lang/String;

    .line 21
    .line 22
    invoke-static {p1, p2, v1}, Llqe;->G(Landroid/os/Parcel;ILjava/lang/String;)V

    .line 23
    .line 24
    .line 25
    const/4 p2, 0x4

    .line 26
    invoke-virtual {p0}, Lemu;->b()[B

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    invoke-static {p1, p2, p0}, Llqe;->x(Landroid/os/Parcel;I[B)V

    .line 31
    .line 32
    .line 33
    invoke-static {p1, v0}, Llqe;->o(Landroid/os/Parcel;I)V

    .line 34
    .line 35
    .line 36
    return-void
.end method
