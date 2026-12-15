.class public final Lpty;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Lqxf;

.field public final b:Lptv;

.field private c:Lrgq;

.field private d:Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;

.field private final e:Lrgn;


# direct methods
.method public constructor <init>(Lptv;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lpty;->b:Lptv;

    .line 5
    .line 6
    new-instance p1, Lrgn;

    .line 7
    .line 8
    new-instance v0, Lptx;

    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    invoke-direct {v0, p0, v1}, Lptx;-><init>(Lpty;[B)V

    .line 12
    .line 13
    .line 14
    new-instance v1, Lrgo;

    .line 15
    .line 16
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 17
    .line 18
    .line 19
    new-instance v2, Lptx;

    .line 20
    .line 21
    invoke-direct {v2, v0}, Lptx;-><init>(Lrgm;)V

    .line 22
    .line 23
    .line 24
    invoke-direct {p1, v2, v1}, Lrgn;-><init>(Lrgm;Lrgp;)V

    .line 25
    .line 26
    .line 27
    iput-object p1, p0, Lpty;->e:Lrgn;

    .line 28
    .line 29
    new-instance v0, Lrgu;

    .line 30
    .line 31
    const v1, 0x7f1404cf

    .line 32
    .line 33
    .line 34
    const v2, 0x7f14065c

    .line 35
    .line 36
    .line 37
    invoke-direct {v0, v1, v2, p1}, Lrgu;-><init>(IILrgt;)V

    .line 38
    .line 39
    .line 40
    sget-object p1, Lrgs;->b:Lrgs;

    .line 41
    .line 42
    invoke-static {v0, p1}, Lrgx;->a(Lrgu;Lrgs;)V

    .line 43
    .line 44
    .line 45
    new-instance v0, Lrgu;

    .line 46
    .line 47
    new-instance v1, Lrgl;

    .line 48
    .line 49
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 50
    .line 51
    .line 52
    new-instance v2, Lrgk;

    .line 53
    .line 54
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 55
    .line 56
    .line 57
    iput-object v2, v1, Lrgl;->b:Ljava/lang/Object;

    .line 58
    .line 59
    new-instance v2, Lrgo;

    .line 60
    .line 61
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 62
    .line 63
    .line 64
    iput-object v2, v1, Lrgl;->c:Ljava/lang/Object;

    .line 65
    .line 66
    invoke-virtual {v1}, Lrgl;->a()V

    .line 67
    .line 68
    .line 69
    new-instance v2, Lptx;

    .line 70
    .line 71
    invoke-direct {v2, p0}, Lptx;-><init>(Lpty;)V

    .line 72
    .line 73
    .line 74
    iput-object v2, v1, Lrgl;->b:Ljava/lang/Object;

    .line 75
    .line 76
    new-instance p0, Lrgo;

    .line 77
    .line 78
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 79
    .line 80
    .line 81
    iput-object p0, v1, Lrgl;->c:Ljava/lang/Object;

    .line 82
    .line 83
    invoke-virtual {v1}, Lrgl;->a()V

    .line 84
    .line 85
    .line 86
    iget-byte p0, v1, Lrgl;->a:B

    .line 87
    .line 88
    const/4 v2, 0x1

    .line 89
    if-ne p0, v2, :cond_0

    .line 90
    .line 91
    iget-object p0, v1, Lrgl;->b:Ljava/lang/Object;

    .line 92
    .line 93
    if-eqz p0, :cond_0

    .line 94
    .line 95
    iget-object v2, v1, Lrgl;->c:Ljava/lang/Object;

    .line 96
    .line 97
    if-eqz v2, :cond_0

    .line 98
    .line 99
    new-instance v1, Lrgn;

    .line 100
    .line 101
    invoke-direct {v1, p0, v2}, Lrgn;-><init>(Lrgm;Lrgp;)V

    .line 102
    .line 103
    .line 104
    const p0, 0x7f1404ce

    .line 105
    .line 106
    .line 107
    const v2, 0x7f14065a

    .line 108
    .line 109
    .line 110
    invoke-direct {v0, p0, v2, v1}, Lrgu;-><init>(IILrgt;)V

    .line 111
    .line 112
    .line 113
    invoke-static {v0, p1}, Lrgx;->a(Lrgu;Lrgs;)V

    .line 114
    .line 115
    .line 116
    return-void

    .line 117
    :cond_0
    new-instance p0, Ljava/lang/StringBuilder;

    .line 118
    .line 119
    invoke-direct {p0}, Ljava/lang/StringBuilder;-><init>()V

    .line 120
    .line 121
    .line 122
    iget-object p1, v1, Lrgl;->b:Ljava/lang/Object;

    .line 123
    .line 124
    if-nez p1, :cond_1

    .line 125
    .line 126
    const-string p1, " listener"

    .line 127
    .line 128
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 129
    .line 130
    .line 131
    :cond_1
    iget-object p1, v1, Lrgl;->c:Ljava/lang/Object;

    .line 132
    .line 133
    if-nez p1, :cond_2

    .line 134
    .line 135
    const-string p1, " enforcedChecker"

    .line 136
    .line 137
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 138
    .line 139
    .line 140
    :cond_2
    iget-byte p1, v1, Lrgl;->a:B

    .line 141
    .line 142
    if-nez p1, :cond_3

    .line 143
    .line 144
    const-string p1, " switchToPrimeOnOpening"

    .line 145
    .line 146
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 147
    .line 148
    .line 149
    :cond_3
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 150
    .line 151
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 152
    .line 153
    .line 154
    move-result-object p0

    .line 155
    const-string v0, "Missing required properties:"

    .line 156
    .line 157
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 158
    .line 159
    .line 160
    move-result-object p0

    .line 161
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 162
    .line 163
    .line 164
    throw p1
.end method
