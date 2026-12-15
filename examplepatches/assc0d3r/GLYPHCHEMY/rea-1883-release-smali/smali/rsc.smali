.class public final Lrsc;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Ljava/util/Comparator;

.field private static final e:Lwsg;


# instance fields
.field public final b:Ljava/util/EnumMap;

.field public final c:Lwyx;

.field public final d:Lxaf;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    const/16 v0, 0x20

    .line 2
    .line 3
    invoke-static {v0}, Lwsg;->b(C)Lwsg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Lwsg;->h()Lwsg;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    iget-object v1, v0, Lwsg;->d:Ljava/lang/Object;

    .line 12
    .line 13
    iget-boolean v2, v0, Lwsg;->a:Z

    .line 14
    .line 15
    iget-object v0, v0, Lwsg;->c:Ljava/lang/Object;

    .line 16
    .line 17
    new-instance v3, Lwsg;

    .line 18
    .line 19
    check-cast v0, Lwqk;

    .line 20
    .line 21
    const/4 v4, 0x3

    .line 22
    invoke-direct {v3, v1, v2, v0, v4}, Lwsg;-><init>(Lwsf;ZLwqk;I)V

    .line 23
    .line 24
    .line 25
    sput-object v3, Lrsc;->e:Lwsg;

    .line 26
    .line 27
    new-instance v0, Llpe;

    .line 28
    .line 29
    const/4 v1, 0x2

    .line 30
    invoke-direct {v0, v1}, Llpe;-><init>(I)V

    .line 31
    .line 32
    .line 33
    sput-object v0, Lrsc;->a:Ljava/util/Comparator;

    .line 34
    .line 35
    return-void
.end method

.method public constructor <init>(Ljava/util/EnumMap;Ljava/util/Map;Lxaf;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lrsc;->b:Ljava/util/EnumMap;

    .line 5
    .line 6
    invoke-static {p2}, Lwze;->i(Ljava/util/Map;)Lwze;

    .line 7
    .line 8
    .line 9
    invoke-virtual {p1}, Ljava/util/EnumMap;->keySet()Ljava/util/Set;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    invoke-static {p1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    iput-object p1, p0, Lrsc;->c:Lwyx;

    .line 18
    .line 19
    iput-object p3, p0, Lrsc;->d:Lxaf;

    .line 20
    .line 21
    return-void
.end method

.method public static a(Ljava/lang/String;Lrws;Lrwr;I)Lrsa;
    .locals 12

    .line 1
    const/16 v0, 0x20

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Ljava/lang/String;->indexOf(I)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, -0x1

    .line 8
    const/4 v2, 0x1

    .line 9
    const/4 v3, 0x0

    .line 10
    const/4 v4, 0x0

    .line 11
    if-ne v0, v1, :cond_0

    .line 12
    .line 13
    move-object v0, p0

    .line 14
    move-object v7, v3

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    sget-object v0, Lrsc;->e:Lwsg;

    .line 17
    .line 18
    invoke-virtual {v0, p0}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    const/4 v5, 0x2

    .line 27
    if-le v1, v5, :cond_1

    .line 28
    .line 29
    new-array p1, v2, [Ljava/lang/Object;

    .line 30
    .line 31
    aput-object p0, p1, v4

    .line 32
    .line 33
    const-string p0, "Only one descendant combinator is supported: %s"

    .line 34
    .line 35
    invoke-static {p0, p1}, Lrvl;->l(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    goto :goto_1

    .line 39
    :cond_1
    invoke-interface {v0, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    check-cast v1, Ljava/lang/String;

    .line 44
    .line 45
    invoke-static {v1}, Lrru;->a(Ljava/lang/String;)Lrru;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    check-cast v0, Ljava/lang/String;

    .line 54
    .line 55
    if-nez v1, :cond_2

    .line 56
    .line 57
    new-array p1, v2, [Ljava/lang/Object;

    .line 58
    .line 59
    aput-object p0, p1, v4

    .line 60
    .line 61
    const-string p0, "Invalid ancestor selector: %s"

    .line 62
    .line 63
    invoke-static {p0, p1}, Lrvl;->l(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    goto :goto_1

    .line 67
    :cond_2
    iget-object v5, v1, Lrru;->b:[I

    .line 68
    .line 69
    array-length v5, v5

    .line 70
    if-eqz v5, :cond_3

    .line 71
    .line 72
    new-array p1, v2, [Ljava/lang/Object;

    .line 73
    .line 74
    aput-object p0, p1, v4

    .line 75
    .line 76
    const-string p0, "Ancestor selector doesn\'t support state: %s"

    .line 77
    .line 78
    invoke-static {p0, p1}, Lrvl;->l(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 79
    .line 80
    .line 81
    goto :goto_1

    .line 82
    :cond_3
    move-object v7, v1

    .line 83
    :goto_0
    invoke-static {v0}, Lrru;->a(Ljava/lang/String;)Lrru;

    .line 84
    .line 85
    .line 86
    move-result-object v6

    .line 87
    if-nez v6, :cond_4

    .line 88
    .line 89
    new-array p1, v2, [Ljava/lang/Object;

    .line 90
    .line 91
    aput-object p0, p1, v4

    .line 92
    .line 93
    const-string p0, "Invalid selector: %s"

    .line 94
    .line 95
    invoke-static {p0, p1}, Lrvl;->l(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 96
    .line 97
    .line 98
    goto :goto_1

    .line 99
    :cond_4
    if-eqz v7, :cond_5

    .line 100
    .line 101
    iget v4, v7, Lrru;->c:I

    .line 102
    .line 103
    :cond_5
    iget p0, v6, Lrru;->c:I

    .line 104
    .line 105
    new-instance v5, Lrsa;

    .line 106
    .line 107
    add-int v11, p0, v4

    .line 108
    .line 109
    move-object v8, p1

    .line 110
    move-object v9, p2

    .line 111
    move v10, p3

    .line 112
    invoke-direct/range {v5 .. v11}, Lrsa;-><init>(Lrru;Lrru;Lrws;Lrwr;II)V

    .line 113
    .line 114
    .line 115
    move-object v3, v5

    .line 116
    :goto_1
    return-object v3
.end method
