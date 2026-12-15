.class public final synthetic Lkuy;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqmj;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lkuy;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Landroid/content/Context;Lqml;)Lqmk;
    .locals 0

    .line 1
    iget p0, p0, Lkuy;->$cid:I

    .line 2
    .line 3
    packed-switch p0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    new-instance p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMoveMotionEventHandler;

    .line 7
    .line 8
    invoke-direct {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubMoveMotionEventHandler;-><init>(Landroid/content/Context;Lqml;)V

    .line 9
    .line 10
    .line 11
    goto :goto_0

    .line 12
    :pswitch_0
    new-instance p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubDeleteMotionEventHandler;

    .line 13
    .line 14
    invoke-direct {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/motioneventhandler/scrubmove/ScrubDeleteMotionEventHandler;-><init>(Landroid/content/Context;Lqml;)V

    .line 15
    .line 16
    .line 17
    goto :goto_0

    .line 18
    :pswitch_1
    new-instance p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/SpatialModelMotionEventHandler;

    .line 19
    .line 20
    invoke-direct {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/motioneventhandler/SpatialModelMotionEventHandler;-><init>(Landroid/content/Context;Lqml;)V

    .line 21
    .line 22
    .line 23
    goto :goto_0

    .line 24
    :pswitch_2
    new-instance p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/SpatialModelMotionEventHandler;

    .line 25
    .line 26
    invoke-direct {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/motioneventhandler/SpatialModelMotionEventHandler;-><init>(Landroid/content/Context;Lqml;)V

    .line 27
    .line 28
    .line 29
    goto :goto_0

    .line 30
    :pswitch_3
    new-instance p0, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;

    .line 31
    .line 32
    invoke-direct {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;-><init>(Landroid/content/Context;Lqml;)V

    .line 33
    .line 34
    .line 35
    goto :goto_0

    .line 36
    :pswitch_4
    new-instance p0, Lcom/google/android/libraries/inputmethod/inlinesuggestion/InlineSuggestionScrubSpaceMotionEventHandler;

    .line 37
    .line 38
    invoke-direct {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/inlinesuggestion/InlineSuggestionScrubSpaceMotionEventHandler;-><init>(Landroid/content/Context;Lqml;)V

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :pswitch_5
    new-instance p0, Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;

    .line 43
    .line 44
    invoke-direct {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;-><init>(Landroid/content/Context;Lqml;)V

    .line 45
    .line 46
    .line 47
    goto :goto_0

    .line 48
    :pswitch_6
    new-instance p0, Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;

    .line 49
    .line 50
    invoke-direct {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/freecursor/TriggerFreeCursorMotionEventHandler;-><init>(Landroid/content/Context;Lqml;)V

    .line 51
    .line 52
    .line 53
    goto :goto_0

    .line 54
    :pswitch_7
    new-instance p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;

    .line 55
    .line 56
    invoke-direct {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;-><init>(Landroid/content/Context;Lqml;)V

    .line 57
    .line 58
    .line 59
    goto :goto_0

    .line 60
    :pswitch_8
    new-instance p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;

    .line 61
    .line 62
    invoke-direct {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorMotionEventHandler;-><init>(Landroid/content/Context;Lqml;)V

    .line 63
    .line 64
    .line 65
    goto :goto_0

    .line 66
    :pswitch_9
    new-instance p0, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetDragToMoveMotionEventHandler;

    .line 67
    .line 68
    invoke-direct {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetDragToMoveMotionEventHandler;-><init>(Landroid/content/Context;Lqml;)V

    .line 69
    .line 70
    .line 71
    goto :goto_0

    .line 72
    :pswitch_a
    new-instance p0, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetDragToMoveMotionEventHandler;

    .line 73
    .line 74
    invoke-direct {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetDragToMoveMotionEventHandler;-><init>(Landroid/content/Context;Lqml;)V

    .line 75
    .line 76
    .line 77
    goto :goto_0

    .line 78
    :pswitch_b
    new-instance p0, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointsPanelMotionEventHandler;

    .line 79
    .line 80
    invoke-direct {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointsPanelMotionEventHandler;-><init>(Landroid/content/Context;Lqml;)V

    .line 81
    .line 82
    .line 83
    goto :goto_0

    .line 84
    :pswitch_c
    new-instance p0, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointsPanelMotionEventHandler;

    .line 85
    .line 86
    invoke-direct {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointsPanelMotionEventHandler;-><init>(Landroid/content/Context;Lqml;)V

    .line 87
    .line 88
    .line 89
    goto :goto_0

    .line 90
    :pswitch_d
    new-instance p0, Lcom/google/android/apps/inputmethod/libs/zhuyin/ZhuyinGestureHandler;

    .line 91
    .line 92
    invoke-direct {p0, p1, p2}, Lcom/google/android/apps/inputmethod/libs/zhuyin/ZhuyinGestureHandler;-><init>(Landroid/content/Context;Lqml;)V

    .line 93
    .line 94
    .line 95
    goto :goto_0

    .line 96
    :pswitch_e
    new-instance p0, Lcom/google/android/apps/inputmethod/libs/pinyin/PinyinGestureHandler;

    .line 97
    .line 98
    invoke-direct {p0, p1, p2}, Lcom/google/android/apps/inputmethod/libs/pinyin/PinyinGestureHandler;-><init>(Landroid/content/Context;Lqml;)V

    .line 99
    .line 100
    .line 101
    goto :goto_0

    .line 102
    :pswitch_f
    new-instance p0, Lcom/google/android/apps/inputmethod/libs/zhuyin/ZhuyinGestureHandler;

    .line 103
    .line 104
    invoke-direct {p0, p1, p2}, Lcom/google/android/apps/inputmethod/libs/zhuyin/ZhuyinGestureHandler;-><init>(Landroid/content/Context;Lqml;)V

    .line 105
    .line 106
    .line 107
    :goto_0
    return-object p0

    .line 108
    nop

    .line 109
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
