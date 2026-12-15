.class public final synthetic Llur;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbmz;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Llur;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Object;
    .locals 4

    .line 1
    iget p0, p0, Llur;->$cid:I

    .line 2
    .line 3
    const-string v0, ""

    .line 4
    .line 5
    if-eqz p0, :cond_5

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    if-eq p0, v1, :cond_3

    .line 9
    .line 10
    const/4 v0, 0x2

    .line 11
    const/4 v2, 0x0

    .line 12
    if-eq p0, v0, :cond_1

    .line 13
    .line 14
    sget-object p0, Labvj;->a:Labvj;

    .line 15
    .line 16
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 17
    .line 18
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 19
    .line 20
    const/16 v0, 0x48

    .line 21
    .line 22
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    if-nez p0, :cond_0

    .line 27
    .line 28
    const-string p0, "TrainerFeature__log_process_memory_counters"

    .line 29
    .line 30
    sget-object v3, Labvm;->a:Lvfc;

    .line 31
    .line 32
    invoke-virtual {v3, v0, p0, v1}, Lvfc;->d(ILjava/lang/String;Z)Lveu;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    :cond_0
    check-cast p0, Lveg;

    .line 37
    .line 38
    invoke-virtual {p0, v2}, Lveg;->l(Landroid/content/Context;)Z

    .line 39
    .line 40
    .line 41
    move-result p0

    .line 42
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    goto :goto_0

    .line 47
    :cond_1
    sget-object p0, Labvj;->a:Labvj;

    .line 48
    .line 49
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 50
    .line 51
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 52
    .line 53
    const/16 v0, 0x1f

    .line 54
    .line 55
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    if-nez p0, :cond_2

    .line 60
    .line 61
    sget-object p0, Labvm;->a:Lvfc;

    .line 62
    .line 63
    const/4 v1, 0x0

    .line 64
    const-string v3, "45846063"

    .line 65
    .line 66
    invoke-virtual {p0, v0, v3, v1}, Lvfc;->d(ILjava/lang/String;Z)Lveu;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    :cond_2
    check-cast p0, Lveg;

    .line 71
    .line 72
    invoke-virtual {p0, v2}, Lveg;->l(Landroid/content/Context;)Z

    .line 73
    .line 74
    .line 75
    move-result p0

    .line 76
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    goto :goto_0

    .line 81
    :cond_3
    sget-object p0, Labvj;->a:Labvj;

    .line 82
    .line 83
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 84
    .line 85
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 86
    .line 87
    const/16 v1, 0x6c

    .line 88
    .line 89
    invoke-virtual {p0, v1}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    move-result-object p0

    .line 93
    if-nez p0, :cond_4

    .line 94
    .line 95
    const-string p0, "TrainerFeature__tflite_delegate_clustering_disable_list"

    .line 96
    .line 97
    sget-object v2, Labvm;->a:Lvfc;

    .line 98
    .line 99
    invoke-virtual {v2, v1, p0, v0}, Lvfc;->c(ILjava/lang/String;Ljava/lang/String;)Lveu;

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    :cond_4
    check-cast p0, Lveu;

    .line 104
    .line 105
    invoke-interface {p0}, Lveu;->get()Ljava/lang/Object;

    .line 106
    .line 107
    .line 108
    move-result-object p0

    .line 109
    check-cast p0, Ljava/lang/String;

    .line 110
    .line 111
    goto :goto_0

    .line 112
    :cond_5
    sget-object p0, Labvj;->a:Labvj;

    .line 113
    .line 114
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 115
    .line 116
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 117
    .line 118
    const/16 v1, 0x22

    .line 119
    .line 120
    invoke-virtual {p0, v1}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    if-nez p0, :cond_6

    .line 125
    .line 126
    const-string p0, "TrainerFeature__event_time_data_upload_allowlist"

    .line 127
    .line 128
    sget-object v2, Labvm;->a:Lvfc;

    .line 129
    .line 130
    invoke-virtual {v2, v1, p0, v0}, Lvfc;->c(ILjava/lang/String;Ljava/lang/String;)Lveu;

    .line 131
    .line 132
    .line 133
    move-result-object p0

    .line 134
    :cond_6
    check-cast p0, Lveu;

    .line 135
    .line 136
    invoke-interface {p0}, Lveu;->get()Ljava/lang/Object;

    .line 137
    .line 138
    .line 139
    move-result-object p0

    .line 140
    check-cast p0, Ljava/lang/String;

    .line 141
    .line 142
    :goto_0
    return-object p0
.end method
