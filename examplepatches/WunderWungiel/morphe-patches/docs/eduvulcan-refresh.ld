/* Original arm64-v8a libapp.so, version code 1037. Link only for extraction. */
ENTRY(wrapper)
SECTIONS {
    .options              0x087c95c : { *(.options) }
    .completion           0x0b3fdb8 : { *(.completion) }
    .reload               0x0b87a34 : { *(.reload) }
    .limit                0x0b87b60 : { *(.limit) }
    .resume               0x0b87c6c : { *(.resume) }
    .sync                 0x0b87c78 : { *(.sync) }
    .rows                 0x0b87cc0 : { *(.rows) }
    .planLandCall         0x0b9e548 : { *(.planLandCall) }
    .planLandRet          0x0b9e54c : { *(.planLandRet) }
    .yearPortOuterRet     0x0bc6bc0 : { *(.yearPortOuterRet) }
    .yearPortOuterWrap    0x0bc6bc8 : { *(.yearPortOuterWrap) }
    .week1                0x0c0fc48 : { *(.week1) }
    .week2                0x0c106a8 : { *(.week2) }
    .week3                0x0c113ec : { *(.week3) }
    .exLandRet            0x0c29248 : { *(.exLandRet) }
    .exLandEntry          0x0c293a8 : { *(.exLandEntry) }
    .schoolAlloc          0x0c37c24 : { *(.schoolAlloc) }
    .schoolRet            0x0c37c28 : { *(.schoolRet) }
    .schoolChild          0x0c37c3c : { *(.schoolChild) }
    .domain               0x0cf4d78 : { *(.domain) }
    .accountReload        0x0cf4e10 : { *(.accountReload) }
    .monthListPhysics     0x0d673b8 : { *(.monthListPhysics) }
    .exPortRet            0x0d6f070 : { *(.exPortRet) }
    .exPortEntry          0x0d6f1c0 : { *(.exPortEntry) }
    .gradesTabsRet        0x0d76348 : { *(.gradesTabsRet) }
    .hwLandRet            0x0d76d64 : { *(.hwLandRet) }
    .hwLandEntry          0x0d76ed4 : { *(.hwLandEntry) }
    .warmupSpan           0x0d8e200 : { *(.warmupSpan) }
    .warmupGot            0x0d8e204 : { *(.warmupGot) }
    .warmupDone           0x0d8e210 : { *(.warmupDone) }
    .switcherCall         0x0d8fee4 : { *(.switcherCall) }
    .switcherRet          0x0d8fee8 : { *(.switcherRet) }
    .columnAlloc          0x0d90018 : { *(.columnAlloc) }
    .screenReturn         0x0d900b4 : { *(.screenReturn) }
    .refreshContext       0x0d9072c : { *(.refreshContext) }
    .refreshOptions       0x0d907b0 : { *(.refreshOptions) }
    .refreshSync          0x0d9080c : { *(.refreshSync) }
    .refreshDone          0x0d90810 : { *(.refreshDone) }
    .monthERet            0x0dc85c0 : { *(.monthERet) }
    .monthEWrap           0x0dc85d8 : { *(.monthEWrap) }
    .monthPRet            0x0dc85f8 : { *(.monthPRet) }
    .monthPWrap           0x0dc8600 : { *(.monthPWrap) }
    .weekLs1Ret           0x0dcf65c : { *(.weekLs1Ret) }
    .weekLs1Wrap          0x0dcf6b4 : { *(.weekLs1Wrap) }
    .weekLs2Ret           0x0dd0638 : { *(.weekLs2Ret) }
    .weekLs2Wrap          0x0dd0690 : { *(.weekLs2Wrap) }
    .weekLs3Ret           0x0dd193c : { *(.weekLs3Ret) }
    .weekLs3Wrap          0x0dd1994 : { *(.weekLs3Wrap) }
    .yearLsERet           0x0dd6ea8 : { *(.yearLsERet) }
    .yearLsEWrap          0x0dd6f08 : { *(.yearLsEWrap) }
    .yearLsMRet           0x0dd7248 : { *(.yearLsMRet) }
    .yearLsMWrap          0x0dd7280 : { *(.yearLsMWrap) }
    .yearPortERet         0x0dd7d64 : { *(.yearPortERet) }
    .yearPortEWrap        0x0dd7d80 : { *(.yearPortEWrap) }
    .yearPortPopPhysics   0x0dd7dc4 : { *(.yearPortPopPhysics) }
    .diagnosticPhysics    0x0e19acc : { *(.diagnosticPhysics) }
    .gradesListCall       0x0e1d8c0 : { *(.gradesListCall) }
    .gradesListRet        0x0e1d8c4 : { *(.gradesListRet) }
    .hwPortEmpty          0x0e3443c : { *(.hwPortEmpty) }
    .hwPortPop            0x0e34484 : { *(.hwPortPop) }
    .hwPortRet            0x0e34488 : { *(.hwPortRet) }
    .empty                0x0e41b14 : { *(.empty) }
    .fallback             0x0e41ba4 : { *(.fallback) }
    .allocation           0x0e41c14 : { *(.allocation) }
    .populated            0x0e41c40 : { *(.populated) }
    .notesTabsRet         0x0e44864 : { *(.notesTabsRet) }
    .notesTabEmpty        0x0e44b58 : { *(.notesTabEmpty) }
    .notesTabRet          0x0e44b94 : { *(.notesTabRet) }
    .callback             0x0e46448 : { *(.callback) }
    .invoke               0x0e464d0 : { *(.invoke) }
    .planLessonsVacation  0x0e50710 : { *(.planLessonsVacation) }
    .planLessonsNone      0x0e5078c : { *(.planLessonsNone) }
    .planLessonsRet       0x0e50838 : { *(.planLessonsRet) }
    .planLessonsPop       0x0e50854 : { *(.planLessonsPop) }
    .planChangesRet       0x0e521a0 : { *(.planChangesRet) }
    .planChangesPop       0x0e521bc : { *(.planChangesPop) }
    .planChangesVacation  0x0e521e4 : { *(.planChangesVacation) }
    .planChangesNone      0x0e52258 : { *(.planChangesNone) }
    .weekreturn           0x0f5f5d0 : { *(.weekreturn) }
    .yearnodomain         0x0f5f618 : { *(.yearnodomain) }
    .yearreturn           0x0f5f624 : { *(.yearreturn) }
    .payload              0x129e3c4 : { *(.payload) }
    ASSERT(. <= 0x12a0000, "Refresh payload exceeds RX padding")
}

blocking = 0x87c86c;
withOptions = 0x87c964;
newOptions = 0x87e8bc;
allocScaffold = 0x8c4c80;
throttle = 0x8ee67c;
readCubit = 0x8f6b80;
allocScreen = 0x91a694;
domain = 0x9701cc;
enqueue = 0x9bd470;
queryAttendances = 0x9beb24;
allocExpanded = 0xb284e8;
complete = 0xb3fdc4;
newScroll = 0xb63c04;
reload = 0xb878a8;
finish = 0xb87a00;
normalReload = 0xb87a38;
loadedCount = 0xb87b0c;
normalLimit = 0xb87b64;
offsetZero = 0xb87bdc;
awaitAgain = 0xb87c68;
saveDataset = 0xb87c70;
normalOffset = 0xb87c80;
readRows = 0xb87c98;
copyState = 0xb87cc4;
getNotes = 0xb88b44;
newIndicator = 0xb8abc4;
planLandContinue = 0xb9e550;
getSubstitutions = 0xb9f548;
getLessonPlan = 0xba0450;
yearPortOuterContinue = 0xbc6bc4;
newList = 0xbcbd18;
week1Body = 0xc0fc54;
week2Body = 0xc106b4;
week3Body = 0xc113f8;
exLandNormal = 0xc2924c;
exLandContinue = 0xc293ac;
screenContinue = 0xc37c2c;
screenName = 0xc37c44;
schoolForceRefresh = 0xcf4d30;
domainContinue = 0xcf4d7c;
accountDone = 0xcf4e24;
announcementsReload = 0xcf4e34;
monthListContinue = 0xd673bc;
exPortNormal = 0xd6f074;
exPortContinue = 0xd6f1c4;
getWeekExams = 0xd6f358;
queryExams = 0xd6f4f4;
getDiagnosticGrades = 0xd70348;
getSummaryGrades = 0xd71ca0;
queryGradesSummary = 0xd721d4;
getData = 0xd7291c;
queryGrades = 0xd7487c;
gradesTabsContinue = 0xd7634c;
hwLandNormal = 0xd76d68;
hwLandContinue = 0xd76ed8;
getWeekHomework = 0xd78350;
queryHomework = 0xd78554;
warmup = 0xd8e138;
warmupStore = 0xd8e208;
warmupAwait = 0xd8e20c;
warmupReturn = 0xd8e214;
warmupSpan = 0xd8e244;
holidayContinue = 0xd8feec;
columnContinue = 0xd9001c;
allocHolidayLine = 0xd900e0;
refresh = 0xd906f8;
refreshOptionsContinue = 0xd907b4;
refreshOptionsBuilt = 0xd907f8;
refreshReturnNull = 0xd90814;
monthReload = 0xdc74b8;
monthEContinue = 0xdc85c4;
monthPContinue = 0xdc85fc;
weekLs1Continue = 0xdcf660;
weekLs2Continue = 0xdd063c;
weekLs3Continue = 0xdd1940;
yearLsEContinue = 0xdd6eac;
yearLsMContinue = 0xdd724c;
yearPortEContinue = 0xdd7d68;
yearPortPopContinue = 0xdd7dc8;
diagnosticPhysicsContinue = 0xe19ad0;
getGradesList = 0xe1c7e0;
queryGradesBySubject = 0xe1ccdc;
gradesListContinue = 0xe1d8c8;
hwPortContinue = 0xe3448c;
constructList = 0xe41c20;
expandList = 0xe41c48;
notesTabsContinue = 0xe44868;
timeline = 0xe4644c;
awaitCallback = 0xe464d8;
planLessonsContinue = 0xe5083c;
planChangesContinue = 0xe521a4;
weekOnRefresh = 0xf5f584;
yearOnRefresh = 0xf5f5e8;
yearNoDomainEpilogue = 0xf5f654;
catchError = 0x108e48c;
returnAsync = 0x1288084;
await = 0x12882e4;
newContext = 0x129c280;
newClosure = 0x129c660;
arrayWriteBarrier = 0x129d674;
