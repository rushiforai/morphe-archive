/* Original arm64-v8a libapp.so, version code 1042. Link only for extraction. */
ENTRY(wrapper)
SECTIONS {
    .options               0x0008792b8 : { *(.options) }
    .completion            0x000c11cb8 : { *(.completion) }
    .reload                0x000c5575c : { *(.reload) }
    .limit                 0x000c55888 : { *(.limit) }
    .resume                0x000c55994 : { *(.resume) }
    .sync                  0x000c559a0 : { *(.sync) }
    .rows                  0x000c559e8 : { *(.rows) }
    .planLandCall          0x000c67e14 : { *(.planLandCall) }
    .planLandRet           0x000c67e18 : { *(.planLandRet) }
    .yearPortOuterRet      0x000c8babc : { *(.yearPortOuterRet) }
    .yearPortOuterWrap     0x000c8bac4 : { *(.yearPortOuterWrap) }
    .week1                 0x000cca570 : { *(.week1) }
    .week2                 0x000ccafd0 : { *(.week2) }
    .week3                 0x000ccbd14 : { *(.week3) }
    .exLandRet             0x000ce39fc : { *(.exLandRet) }
    .exLandEntry           0x000ce3b5c : { *(.exLandEntry) }
    .schoolAlloc           0x000cf1948 : { *(.schoolAlloc) }
    .schoolRet             0x000cf194c : { *(.schoolRet) }
    .schoolChild           0x000cf1960 : { *(.schoolChild) }
    .domain                0x000b2adf0 : { *(.domain) }
    .accountReload         0x000b2ae88 : { *(.accountReload) }
    .monthListPhysics      0x000d68f88 : { *(.monthListPhysics) }
    .exPortRet             0x000d70c2c : { *(.exPortRet) }
    .exPortEntry           0x000d70d7c : { *(.exPortEntry) }
    .gradesTabsRet         0x000d77efc : { *(.gradesTabsRet) }
    .hwLandRet             0x000d78918 : { *(.hwLandRet) }
    .hwLandEntry           0x000d78a88 : { *(.hwLandEntry) }
    .warmupSpan            0x000d8fa40 : { *(.warmupSpan) }
    .warmupGot             0x000d8fa44 : { *(.warmupGot) }
    .warmupDone            0x000d8fa50 : { *(.warmupDone) }
    .switcherCall          0x000d91734 : { *(.switcherCall) }
    .switcherRet           0x000d91738 : { *(.switcherRet) }
    .columnAlloc           0x000d91868 : { *(.columnAlloc) }
    .screenReturn          0x000d91904 : { *(.screenReturn) }
    .refreshContext        0x000d91f7c : { *(.refreshContext) }
    .refreshOptions        0x000d92000 : { *(.refreshOptions) }
    .refreshSync           0x000d9205c : { *(.refreshSync) }
    .refreshDone           0x000d92060 : { *(.refreshDone) }
    .monthERet             0x000dc9de0 : { *(.monthERet) }
    .monthEWrap            0x000dc9df8 : { *(.monthEWrap) }
    .monthPRet             0x000dc9e18 : { *(.monthPRet) }
    .monthPWrap            0x000dc9e20 : { *(.monthPWrap) }
    .weekLs1Ret            0x000dd0e80 : { *(.weekLs1Ret) }
    .weekLs1Wrap           0x000dd0ed8 : { *(.weekLs1Wrap) }
    .weekLs2Ret            0x000dd1e4c : { *(.weekLs2Ret) }
    .weekLs2Wrap           0x000dd1ea4 : { *(.weekLs2Wrap) }
    .weekLs3Ret            0x000dd3150 : { *(.weekLs3Ret) }
    .weekLs3Wrap           0x000dd31a8 : { *(.weekLs3Wrap) }
    .yearLsERet            0x000dd86bc : { *(.yearLsERet) }
    .yearLsEWrap           0x000dd871c : { *(.yearLsEWrap) }
    .yearLsMRet            0x000dd8a5c : { *(.yearLsMRet) }
    .yearLsMWrap           0x000dd8a94 : { *(.yearLsMWrap) }
    .yearPortERet          0x000dd9578 : { *(.yearPortERet) }
    .yearPortEWrap         0x000dd9594 : { *(.yearPortEWrap) }
    .yearPortPopPhysics    0x000dd95d8 : { *(.yearPortPopPhysics) }
    .diagnosticPhysics     0x000e1b910 : { *(.diagnosticPhysics) }
    .gradesListCall        0x000e1f704 : { *(.gradesListCall) }
    .gradesListRet         0x000e1f708 : { *(.gradesListRet) }
    .hwPortEmpty           0x000e36274 : { *(.hwPortEmpty) }
    .hwPortPop             0x000e362bc : { *(.hwPortPop) }
    .hwPortRet             0x000e362c0 : { *(.hwPortRet) }
    .empty                 0x000e439a8 : { *(.empty) }
    .fallback              0x000e43a38 : { *(.fallback) }
    .allocation            0x000e43aa8 : { *(.allocation) }
    .populated             0x000e43ad4 : { *(.populated) }
    .notesTabsRet          0x000e466fc : { *(.notesTabsRet) }
    .notesTabEmpty         0x000e469f0 : { *(.notesTabEmpty) }
    .notesTabRet           0x000e46a2c : { *(.notesTabRet) }
    .callback              0x000e482e0 : { *(.callback) }
    .invoke                0x000e48368 : { *(.invoke) }
    .planLessonsVacation   0x000e525a8 : { *(.planLessonsVacation) }
    .planLessonsNone       0x000e52624 : { *(.planLessonsNone) }
    .planLessonsRet        0x000e526d0 : { *(.planLessonsRet) }
    .planLessonsPop        0x000e526ec : { *(.planLessonsPop) }
    .planChangesRet        0x000e54038 : { *(.planChangesRet) }
    .planChangesPop        0x000e54054 : { *(.planChangesPop) }
    .planChangesVacation   0x000e5407c : { *(.planChangesVacation) }
    .planChangesNone       0x000e540f0 : { *(.planChangesNone) }
    .weekreturn            0x000f529d4 : { *(.weekreturn) }
    .yearnodomain          0x000f52a1c : { *(.yearnodomain) }
    .yearreturn            0x000f52a28 : { *(.yearreturn) }
    .payload               0x00129e954 : { *(.payload) }
    ASSERT(. <= 0x12a0000, "Refresh payload exceeds RX padding")
}

blocking = 0x8791c8;
withOptions = 0x8792c0;
newOptions = 0x87b21c;
allocScaffold = 0x8c16ac;
throttle = 0x8eb024;
readCubit = 0x8f2cec;
allocScreen = 0x9d21c0;
domain = 0x9e6f98;
enqueue = 0x9e21fc;
queryAttendances = 0x9e3840;
allocExpanded = 0xbfda00;
complete = 0xc11cc4;
newScroll = 0xc34884;
reload = 0xc555d0;
finish = 0xc55728;
normalReload = 0xc55760;
loadedCount = 0xc55834;
normalLimit = 0xc5588c;
offsetZero = 0xc55904;
awaitAgain = 0xc55990;
saveDataset = 0xc55998;
normalOffset = 0xc559a8;
readRows = 0xc559c0;
copyState = 0xc559ec;
getNotes = 0xc56870;
newIndicator = 0xc588f0;
planLandContinue = 0xc67e1c;
getSubstitutions = 0xaf2c2c;
getLessonPlan = 0xaf4080;
yearPortOuterContinue = 0xc8bac0;
newList = 0xb332e4;
week1Body = 0xcca57c;
week2Body = 0xccafdc;
week3Body = 0xccbd20;
exLandNormal = 0xce3a00;
exLandContinue = 0xce3b60;
screenContinue = 0xcf1950;
screenName = 0xcf1968;
schoolForceRefresh = 0xb2ada8;
domainContinue = 0xb2adf4;
accountDone = 0xb2ae9c;
announcementsReload = 0xb2aeac;
monthListContinue = 0xd68f8c;
exPortNormal = 0xd70c30;
exPortContinue = 0xd70d80;
getWeekExams = 0xd70f14;
queryExams = 0xd710b0;
getDiagnosticGrades = 0xd71f04;
getSummaryGrades = 0xd73860;
queryGradesSummary = 0xd73d98;
getData = 0xd744e0;
queryGrades = 0xd76438;
gradesTabsContinue = 0xd77f00;
hwLandNormal = 0xd7891c;
hwLandContinue = 0xd78a8c;
getWeekHomework = 0xd79f04;
queryHomework = 0xd7a108;
warmup = 0xd8f978;
warmupStore = 0xd8fa48;
warmupAwait = 0xd8fa4c;
warmupReturn = 0xd8fa54;
warmupSpan = 0xd8fa84;
holidayContinue = 0xd9173c;
columnContinue = 0xd9186c;
allocHolidayLine = 0xd91930;
refresh = 0xd91f48;
refreshOptionsContinue = 0xd92004;
refreshOptionsBuilt = 0xd92048;
refreshReturnNull = 0xd92064;
monthReload = 0xdc8cd8;
monthEContinue = 0xdc9de4;
monthPContinue = 0xdc9e1c;
weekLs1Continue = 0xdd0e84;
weekLs2Continue = 0xdd1e50;
weekLs3Continue = 0xdd3154;
yearLsEContinue = 0xdd86c0;
yearLsMContinue = 0xdd8a60;
yearPortEContinue = 0xdd957c;
yearPortPopContinue = 0xdd95dc;
diagnosticPhysicsContinue = 0xe1b914;
getGradesList = 0xe1e624;
queryGradesBySubject = 0xe1eb20;
gradesListContinue = 0xe1f70c;
hwPortContinue = 0xe362c4;
constructList = 0xe43ab4;
expandList = 0xe43adc;
notesTabsContinue = 0xe46700;
timeline = 0xe482e4;
awaitCallback = 0xe48370;
planLessonsContinue = 0xe526d4;
planChangesContinue = 0xe5403c;
weekOnRefresh = 0xf52988;
yearOnRefresh = 0xf529ec;
yearNoDomainEpilogue = 0xf52a58;
catchError = 0x108a084;
returnAsync = 0x128861c;
await = 0x128887c;
newContext = 0x129c818;
newClosure = 0x129cbf8;
arrayWriteBarrier = 0x129dc0c;
