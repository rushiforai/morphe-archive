/*
 * Native code of the patch: the offline event calendar, and the daily free spin of the fortune wheel (at the end).
 *
 * The event calendar is called in LiveOpsEventManager.UpdateActiveEventState() in place of GetActiveEvent().
 *
 * The game downloads the event calendar and the event settings after a login on its server. This code builds them
 * from the date of the device and passes them to the same functions of the game, whenever the world map opens.
 *
 * The code is written over PSFConfigurationManager.<FetchDataOnceCoroutine>d__109.MoveNext(), so it has no data
 * section and no relocations. The addresses of the functions and variables of the game come from build.py.
 */
typedef unsigned long long u64;
typedef unsigned int u32;
typedef struct { u64 data; } DateTime;

#define HIDDEN __attribute__((visibility("hidden")))
/* The game functions can be too far away for a direct branch on armv7, so always call through a register. */
#define FAR(type, name) ({ void *p_ = (void *) name; __asm__("" : "+r"(p_)); (type) p_; })

#define GAME(name) extern HIDDEN char name[];
GAME(GetActiveEvent) GAME(DeviceUtcNow) GAME(DeserializeObject) GAME(CalendarDataGot)
GAME(ConfigurationsDataGot) GAME(WheelSetupsDataGot) GAME(ForceLoadActiveEventConfigs) GAME(BroadcastToAll) GAME(HashSetCtor)
GAME(HashSetAdd) GAME(metadata_init) GAME(il2cpp_string_new) GAME(il2cpp_object_new)
GAME(il2cpp_runtime_class_init)
GAME(IsHavingFreeSpins) GAME(GetFreeSpinsUntil) GAME(IsWheelFeatureAvailable) GAME(IsEntryPointInCooldown)
GAME(GetTimeUntilAdAvailable) GAME(IsVIP) GAME(GetStoryProgress) GAME(PrefsSetInt) GAME(PrefsGetInt)
GAME(PrefsSave) GAME(TimeSpanHours) GAME(TimeSpanMinutes) GAME(TimeSpanSeconds) GAME(SetActive)
#ifdef DEBUG_LOG
GAME(DebugLog)
extern HIDDEN void *Debug_class;
#endif

#define SLOT(name) extern HIDDEN void *name;
SLOT(BFDate_class) SLOT(VIPSaleContainer_class) SLOT(JsonConvert_class) SLOT(PSFConfigurationManager_class)
SLOT(LiveOpsEventManager_class) SLOT(HashSet_class) SLOT(DeserializeSettings_method) SLOT(HashSetCtor_method)
SLOT(HashSetAdd_method) SLOT(SettingsReceived_string)

static inline void *load(void **slot) {
    FAR(void (*)(void **), metadata_init)(slot);
    return *(void *volatile *) slot;
}

static inline void init_class(void **slot) {
    FAR(void (*)(void *), il2cpp_runtime_class_init)(load(slot));
}

#define TICKS_PER_DAY 864000000000ULL
#define TICKS_MASK 0x3FFFFFFFFFFFFFFFULL /* the upper two bits of a DateTime are its kind */
#define SLOT_DAYS 3
#define EVENT_TYPES 6

#ifndef DIVIDE_TOP_BIT
#define DIVIDE_TOP_BIT 24 /* enough for the days of a DateTime */
#endif

/* There is no compiler runtime for a 64-bit division on armv7. */
static __attribute__((noinline)) u32 divide(u64 ticks, u64 unit) {
    u32 result = 0;
    for (int bit = DIVIDE_TOP_BIT; bit >= 0; bit--) {
        u64 part = unit << bit;
        if (ticks >= part) {
            ticks -= part;
            result |= 1u << bit;
        }
    }
    return result;
}

static __attribute__((noinline)) u64 utc_ticks(void) {
    init_class(&BFDate_class);
    return FAR(DateTime (*)(void *), DeviceUtcNow)(0).data & TICKS_MASK;
}

static __attribute__((noinline)) char *put_number(char *out, u32 value, int width) {
    char digits[10];
    int count = 0;
    do {
        digits[count++] = '0' + value % 10;
        value /= 10;
    } while (value || count < width);
    while (count) *out++ = digits[--count];
    return out;
}

/* Writes a day, counted from 0001-01-01, as an ISO 8601 time. */
static __attribute__((noinline)) char *put_date(char *out, u32 day) {
    u32 z = day + 306;
    u32 era = z / 146097;
    u32 doe = z - era * 146097;
    u32 yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365;
    u32 doy = doe - (365 * yoe + yoe / 4 - yoe / 100);
    u32 mp = (5 * doy + 2) / 153;
    u32 month = mp < 10 ? mp + 3 : mp - 9;
    out = put_number(out, yoe + era * 400 + (month <= 2), 4);
    *out++ = '-';
    out = put_number(out, month, 2);
    *out++ = '-';
    out = put_number(out, doy - (153 * mp + 2) / 5 + 1, 2);
    for (const char *s = "T00:00:00Z"; *s; s++) *out++ = *s;
    return out;
}

#define COMMON "\"segment\":\"offline\",\"levelRequirementToParticipate\":5,\"retryPointsTable\":[3,2,1]," \
    "\"bundleTag\":\"\",\"durationHours\":72,"
#define STAGES "\"targetBadgeType\":\"None\",\"rewardBadgeType\":\"Increasing\",\"stages\":["

static inline const char *event_key(u32 type) {
    switch (type) {
        case 0: return "milestoneEvent_v2";
        case 1: return "minutiasMostWanted";
        case 2: return "meteormiteEvent";
        case 3: return "goldenWheelRace_v2";
        case 4: return "risingRewards_v2";
        default: return "multiWheelEvent_v910";
    }
}

#define WHEELS 3
#ifndef ROUND /* 1 only for tests */
#define ROUND(levels) #levels
#endif

#define WANTED(color, task, count, reward) \
    "{\"appearance\":\"" color "\",\"task\":\"" task "\",\"requirement\":" count ",\"rewards\":{" reward "}}"

static inline const char *event_settings(u32 type) {
    switch (type) {
        case 0: return COMMON STAGES
            "{\"requirement\":10,\"chestType\":\"Chest_Wood\",\"gold\":10,\"preLevelBoosterRocket\":1},"
            "{\"requirement\":25,\"chestType\":\"Chest_Silver\",\"gold\":20,\"keys\":5,\"preLevelBoosterCluster\":1},"
            "{\"requirement\":45,\"chestType\":\"Chest_Gold\",\"gold\":40,\"keys\":10,\"unlimitedEnergyHours\":1}]";
        case 1: return COMMON "\"slugIdentitySeed\":7,\"board\":["
            WANTED("Green", "NewLevels", "1", "\"gold\":2") ","
            WANTED("Blue", "NewLevels", "1", "\"keys\":1") ","
            WANTED("Red", "NewLevelsNoFail", "1", "\"gold\":3") ","
            WANTED("Purple", "NewLevels", "2", "\"keys\":1") ","
            WANTED("Blue", "NewLevels", "2", "\"gold\":3") ","
            WANTED("Green", "NewLevelsNoFail", "1", "\"keys\":2") ","
            WANTED("Purple", "NewLevels", "2", "\"gold\":4") ","
            WANTED("Red", "NewLevelsNoFail", "2", "\"keys\":2") ","
            WANTED("Red", "NewLevels", "2", "\"gold\":4") ","
            WANTED("Green", "NewLevels", "3", "\"keys\":2") ","
            WANTED("Purple", "NewLevelsNoFail", "2", "\"gold\":5") ","
            WANTED("Blue", "NewLevels", "3", "\"keys\":3")
            "],\"boardRowRewards\":[{\"gold\":10},{\"gold\":15,\"preLevelBoosterRocket\":1},"
            "{\"gold\":25,\"unlimitedEnergyHours\":1}]";
        case 2: return COMMON STAGES
            "{\"requirement\":8,\"chestType\":\"Chest_Wood\",\"gold\":10,\"preLevelBoosterCluster\":1},"
            "{\"requirement\":20,\"chestType\":\"Chest_Silver\",\"gold\":20,\"keys\":5,\"preLevelBoosterRocket\":1},"
            "{\"requirement\":40,\"chestType\":\"Chest_Gold\",\"gold\":40,\"keys\":10,\"unlimitedEnergyHours\":1}]";
        case 3: return COMMON "\"raceType\":\"CompleteNewLevels\",\"levelTarget\":10,\"wheelGoldMultiplier\":1.0,"
            "\"wheelJackpotOdds\":0.05,\"jackpotSize\":100,\"rerunWheelGoldMultiplier\":1.0,\"rerunJackpotSize\":100,"
            "\"milestoneTarget\":5,\"milestoneRewardGold\":10,\"milestoneRewardKeys\":3,\"respinCount\":0,"
            "\"respinConfig\":{\"levelTarget\":10,\"milestoneTarget\":5,\"respinMilestoneRewards\":{\"gold\":10}}";
        case 4: return COMMON STAGES
            "{\"requirement\":5,\"chestType\":\"Chest_Wood\",\"gold\":10,\"preLevelBoosterRocket\":1},"
            "{\"requirement\":5,\"chestType\":\"Chest_Silver\",\"gold\":20,\"keys\":5,\"preLevelBoosterCluster\":1},"
            "{\"requirement\":5,\"chestType\":\"Chest_Gold\",\"gold\":40,\"keys\":10,\"unlimitedEnergyHours\":1}]";
        default: return COMMON "\"requirementType\":\"CompleteNewLevels\",\"roundConfigs\":["
            "{\"requirementTarget\":" ROUND(4) ",\"rewardWheelSetupId\":\"offline0\"},"
            "{\"requirementTarget\":" ROUND(5) ",\"rewardWheelSetupId\":\"offline1\"},"
            "{\"requirementTarget\":" ROUND(6) ",\"rewardWheelSetupId\":\"offline2\"}]";
    }
}

static inline const char *wedge_reward(u32 wedge) {
    switch (wedge) {
        case 1: case 4: case 7: return "Key";
        case 2: return "preLevelBoosterRocket";
        case 5: return "preLevelBoosterCluster";
        case 8: return "UnlimitedEnergyInHours";
        default: return "Gold";
    }
}

static inline char *put_text(char *out, const char *text) {
    while (*text) *out++ = *text++;
    return out;
}

/* The wheels of the multi wheel event. The game wants nine wedges and a jackpot on the first one. Every wheel has the
   jackpots of the wheel before and one more. */
static __attribute__((noinline)) char *put_wheels(char *out) {
    for (u32 wheel = 0; wheel < WHEELS; wheel++) {
        out = put_text(out, wheel ? "]}},{\"wheelId\":\"offline" : "{\"wheelId\":\"offline");
        out = put_number(out, wheel, 1);
        out = put_text(out, "\",\"wheelSetup\":{\"popupVisuals\":{},\"wedgeList\":[");
        for (u32 wedge = 0; wedge < 9; wedge++) {
            int jackpot = wedge % 3 == 0 && wedge / 3 <= wheel;
            u32 amount = wedge == 2 || wedge == 5 || wedge == 8 ? 1 : wedge % 3 ? wedge / 3 + wheel + 1 : 5 * (wheel + 1);
            out = put_text(out, wedge ? ",{\"rewardType\":\"" : "{\"rewardType\":\"");
            out = put_text(out, wedge_reward(wedge));
            out = put_text(out, "\",\"rewardAmount\":");
            out = put_number(out, jackpot ? 50 * (wheel + 1) : amount, 1);
            out = put_text(out, jackpot ? ",\"isJackpot\":true,\"probability\":1}" : ",\"probability\":3}");
        }
    }
    return put_text(out, "]}}");
}

/* Copies a template. Replaces ~K by the event key, ~I by the event number, ~F and ~U by the first and last day,
   ~C by the event settings, ~W by the wheels. */
static inline char *put_settings(char *out, u32 slot, u32 type) {
    const char *in = "{\"segments\":{\"~K\":{\"segmentId\":\"offline\"}},\"values\":{\"liveOpsCalendar_v2\":{\"validUntil\":\"~U\",\"events\":[{"
        "\"eventKey\":\"~K\",\"eventId\":\"offline_~I\",\"availableFrom\":\"~F\",\"availableUntil\":\"~U\"}]},"
        "\"~K\":{\"events\":[{~C}]},\"wheelSetups_v1060\":{\"wheelSetupList\":[~W]}}}";
    for (; *in; in++) {
        if (*in != '~') {
            *out++ = *in;
            continue;
        }
        const char *text;
        switch (*++in) {
            case 'I': out = put_number(out, slot, 1); continue;
            case 'F': out = put_date(out, slot * SLOT_DAYS); continue;
            case 'U': out = put_date(out, slot * SLOT_DAYS + SLOT_DAYS); continue;
            case 'W': out = put_wheels(out); continue;
            case 'K': text = event_key(type); break;
            default: text = event_settings(type); break;
        }
        out = put_text(out, text);
    }
    *out = 0;
    return out;
}

static inline void *new_string(const char *text) {
    return FAR(void *(*)(const char *), il2cpp_string_new)(text);
}

#ifdef DEBUG_LOG
static __attribute__((noinline)) void debug_log(void *text) {
    init_class(&Debug_class);
    FAR(void (*)(void *, void *), DebugLog)(text, 0);
}
#define LOG(text) debug_log(text)
#else
#define LOG(text)
#endif

static __attribute__((noinline)) void load_calendar(void) {
    char json[4096];

    u32 slot = divide(utc_ticks(), TICKS_PER_DAY) / SLOT_DAYS;
#ifdef FORCE_TYPE
    u32 type = FORCE_TYPE;
#else
    u32 type = slot % EVENT_TYPES;
#endif
    put_settings(json, slot, type);

    init_class(&JsonConvert_class);
    init_class(&PSFConfigurationManager_class);
    init_class(&LiveOpsEventManager_class);
    void *text = new_string(json);
    LOG(text);
    void *settings = FAR(void *(*)(void *, void *), DeserializeObject)(text, load(&DeserializeSettings_method));
    if (!settings) return;
    void *calendar = FAR(void *(*)(void *, void *), CalendarDataGot)(settings, 0);
    if (!calendar) {
        LOG(new_string("offline events: calendar rejected"));
        return;
    }

    /* The settings of the multi wheel event are only valid if its wheels are known. */
    FAR(void (*)(void *, void *), WheelSetupsDataGot)(settings, 0);

    void *keys = FAR(void *(*)(void *), il2cpp_object_new)(load(&HashSet_class));
    FAR(void (*)(void *, void *), HashSetCtor)(keys, load(&HashSetCtor_method));
    FAR(int (*)(void *, void *, void *), HashSetAdd)(keys, new_string(event_key(type)), load(&HashSetAdd_method));

    FAR(void (*)(void *, void *, void *, void *), ConfigurationsDataGot)(settings, keys, calendar, 0);
    FAR(void (*)(void *), ForceLoadActiveEventConfigs)(0);
    FAR(void (*)(void *, void *, void *), BroadcastToAll)(load(&SettingsReceived_string), 0, 0);
    LOG(new_string("offline events: done"));
}

HIDDEN void *active_event(void) {
    load_calendar();
    return FAR(void *(*)(void *), GetActiveEvent)(0);
}

/*
 * Fortune wheel. The game gives VIP players free spins, everybody else has to watch an ad. Without ads, everybody else
 * gets one free spin per day (UTC). The day of the last one is stored in the preferences of the game.
 */
#ifndef WHEEL_PERIOD /* a shorter period and a lower level are only for tests */
#define WHEEL_PERIOD TICKS_PER_DAY
#endif
#ifndef WHEEL_LEVEL
#define WHEEL_LEVEL 13 /* the limit in AdWheel.IsWheelFeatureAvailableForThisUser() */
#endif

static __attribute__((noinline)) void *wheel_key(void) {
    return new_string("offline_wheel_day");
}

static u32 wheel_last_day(void) {
    return FAR(u32 (*)(void *, u32, void *), PrefsGetInt)(wheel_key(), 0, 0);
}

static void wheel_store_day(u32 day) {
    FAR(void (*)(void *, u32, void *), PrefsSetInt)(wheel_key(), day, 0);
}

static __attribute__((noinline)) int daily_spin_ready(void) {
    return wheel_last_day() != divide(utc_ticks(), WHEEL_PERIOD);
}

/* The free spins that the game gives for some hours as a reward. */
static __attribute__((noinline)) int free_hours_running(void) {
    return (FAR(DateTime (*)(void *), GetFreeSpinsUntil)(0).data & TICKS_MASK) > utc_ticks();
}

static __attribute__((noinline)) int free_spins(void) {
    return FAR(int (*)(void *), IsHavingFreeSpins)(0) & 1;
}

/* VIP or free hours: more than the daily spin. */
static __attribute__((noinline)) int unlimited_spins(void) {
    init_class(&VIPSaleContainer_class);
    return (FAR(int (*)(int, int, void *), IsVIP)(0, 1, 0) & 1) || free_hours_running();
}

/* In place of AdWheel.IsFreeFiendOfFortune(), which IsHavingFreeSpins() calls for players without VIP. */
HIDDEN int wheel_free(void) {
    return free_hours_running() || daily_spin_ready();
}

/* In place of IsHavingFreeSpins() when the player presses "Spin". True starts the spin, false an ad. */
HIDDEN int wheel_spin(void) {
    if (!free_spins()) return 0;
    if (daily_spin_ready()) {
        u32 last = wheel_last_day();
        wheel_store_day(divide(utc_ticks(), WHEEL_PERIOD));
        /* Still free without the daily spin: keep it. */
        if (free_spins()) wheel_store_day(last);
        FAR(void (*)(void *), PrefsSave)(0);
    }
    return 1;
}

/* In place of Advertising.IsEntryPointInCooldown() for the wheel. */
HIDDEN int wheel_cooldown(void *entry_point) {
    if (!free_spins()) return 1;
    if (!unlimited_spins()) return 0;
    return FAR(int (*)(void *, void *), IsEntryPointInCooldown)(entry_point, 0) & 1;
}

/* In place of Advertising.GetTimeUntilAdAvailable() for the wheel. DateTime has the layout of TimeSpan. */
HIDDEN DateTime wheel_time(void *entry_point) {
    if (free_spins()) return FAR(DateTime (*)(void *, void *), GetTimeUntilAdAvailable)(entry_point, 0);
    u64 now = utc_ticks();
    return (DateTime) {(divide(now, WHEEL_PERIOD) + 1ULL) * WHEEL_PERIOD - now};
}

/* In place of TimeSpan.get_Minutes() and get_Seconds() in the countdowns: hours and minutes from one hour on. */
HIDDEN int wheel_time_first(DateTime *time) {
    int hours = FAR(int (*)(DateTime *, void *), TimeSpanHours)(time, 0);
    return hours ? hours : FAR(int (*)(DateTime *, void *), TimeSpanMinutes)(time, 0);
}

HIDDEN int wheel_time_second(DateTime *time) {
    return FAR(int (*)(DateTime *, void *), TimeSpanHours)(time, 0)
        ? FAR(int (*)(DateTime *, void *), TimeSpanMinutes)(time, 0)
        : FAR(int (*)(DateTime *, void *), TimeSpanSeconds)(time, 0);
}

/* In place of IsWheelFeatureAvailableForThisUser() for the wheel buttons. The button of the world map, which does not
   check the cooldown, stays visible after the daily spin and shows the countdown. */
HIDDEN int wheel_button(int vip, int internet, int init, int ready, int cooldown) {
    if (FAR(int (*)(int, int, int, int, int, void *), IsWheelFeatureAvailable)(vip, internet, init, ready, cooldown, 0) & 1)
        return 1;
    return !(cooldown & 1) && FAR(int (*)(void *), GetStoryProgress)(0) >= WHEEL_LEVEL;
}

/* In place of AdWheel.IsDoubleSpin(), which selects the text for one or two spins. */
HIDDEN int wheel_double(void) {
    return unlimited_spins();
}

/* In place of GameObject.SetActive() for the tag "2 spins". */
HIDDEN void wheel_tag(void *tag) {
    FAR(void (*)(void *, int, void *), SetActive)(tag, unlimited_spins(), 0);
}

/* The patches in NativePatches.kt jump to this table, 4 bytes per entry, so their addresses do not change with the
   code. Only add entries at the end. */
__asm__(".section .text.entry,\"ax\",%progbits\n"
        ".globl entry\n.hidden entry\nentry:\n"
        "b active_event\n"
        "b wheel_free\n"        /* +0x04 */
        "b wheel_spin\n"        /* +0x08 */
        "b wheel_cooldown\n"    /* +0x0c */
        "b wheel_time\n"        /* +0x10 */
        "b wheel_time_first\n"  /* +0x14 */
        "b wheel_time_second\n" /* +0x18 */
        "b wheel_button\n"      /* +0x1c */
        "b wheel_double\n"      /* +0x20 */
        "b wheel_tag\n"         /* +0x24 */
        ".text\n");
