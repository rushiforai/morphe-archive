/* Original arm64-v8a libapp.so, version code 1037. Link only for extraction. */
ENTRY(allocate)
SECTIONS {
    .options              0x087c95c : { *(.options) }
    .completion           0x0b3fdb8 : { *(.completion) }
    .reload               0x0b87a34 : { *(.reload) }
    .limit                0x0b87b60 : { *(.limit) }
    .resume               0x0b87c6c : { *(.resume) }
    .sync                 0x0b87c78 : { *(.sync) }
    .rows                 0x0b87cc0 : { *(.rows) }
    .yearPortOuterRet     0x0bc6bc0 : { *(.yearPortOuterRet) }
    .yearPortOuterWrap    0x0bc6bc8 : { *(.yearPortOuterWrap) }
    .week1                0x0c0fc48 : { *(.week1) }
    .week2                0x0c106a8 : { *(.week2) }
    .week3                0x0c113ec : { *(.week3) }
    .schoolAlloc          0x0c37c24 : { *(.schoolAlloc) }
    .schoolRet            0x0c37c28 : { *(.schoolRet) }
    .schoolChild          0x0c37c3c : { *(.schoolChild) }
    .domain               0x0cf4d78 : { *(.domain) }
    .accountReload        0x0cf4e10 : { *(.accountReload) }
    .monthListPhysics     0x0d673b8 : { *(.monthListPhysics) }
    .monthERet            0x0dc85c0 : { *(.monthERet) }
    .monthEWrap           0x0dc85d8 : { *(.monthEWrap) }
    .monthPRet            0x0dc85f8 : { *(.monthPRet) }
    .monthPWrap           0x0dc8600 : { *(.monthPWrap) }
    .weekLs1Alloc         0x0dcf658 : { *(.weekLs1Alloc) }
    .weekLs1Ret           0x0dcf65c : { *(.weekLs1Ret) }
    .weekLs1Wrap          0x0dcf6b4 : { *(.weekLs1Wrap) }
    .weekLs2Alloc         0x0dd0634 : { *(.weekLs2Alloc) }
    .weekLs2Ret           0x0dd0638 : { *(.weekLs2Ret) }
    .weekLs2Wrap          0x0dd0690 : { *(.weekLs2Wrap) }
    .weekLs3Alloc         0x0dd1938 : { *(.weekLs3Alloc) }
    .weekLs3Ret           0x0dd193c : { *(.weekLs3Ret) }
    .weekLs3Wrap          0x0dd1994 : { *(.weekLs3Wrap) }
    .yearLsERet           0x0dd6ea8 : { *(.yearLsERet) }
    .yearLsEWrap          0x0dd6f08 : { *(.yearLsEWrap) }
    .yearLsMRet           0x0dd7248 : { *(.yearLsMRet) }
    .yearLsMWrap          0x0dd7280 : { *(.yearLsMWrap) }
    .yearPortEAlloc       0x0dd7d60 : { *(.yearPortEAlloc) }
    .yearPortERet         0x0dd7d64 : { *(.yearPortERet) }
    .yearPortEWrap        0x0dd7d80 : { *(.yearPortEWrap) }
    .yearPortPopPhysics   0x0dd7dc4 : { *(.yearPortPopPhysics) }
    .empty                0x0e41b14 : { *(.empty) }
    .fallback             0x0e41ba4 : { *(.fallback) }
    .allocation           0x0e41c14 : { *(.allocation) }
    .populated            0x0e41c40 : { *(.populated) }
    .callback             0x0e46448 : { *(.callback) }
    .invoke               0x0e464d0 : { *(.invoke) }
    .weekreturn           0x0f5f5d0 : { *(.weekreturn) }
    .yearnodomain         0x0f5f618 : { *(.yearnodomain) }
    .yearreturn           0x0f5f624 : { *(.yearreturn) }
    .payload              0x129e3c4 : { *(.payload) }
    ASSERT(. <= 0x12a0000, "Refresh payload exceeds RX padding")
}

newList = 0xbcbd18;
newScroll = 0xb63c04;
newContext = 0x129c280;
newClosure = 0x129c660;
newIndicator = 0xb8abc4;
constructList = 0xe41c20;
expand = 0xe41c48;

timeline = 0xe4644c;
throttle = 0x8ee67c;
readCubit = 0x8f6b80;
reload = 0xb878a8;
awaitCallback = 0xe464d8;
normalReload = 0xb87a38;
loadedCount = 0xb87b0c;
normalLimit = 0xb87b64;
offsetZero = 0xb87bdc;
saveDataset = 0xb87c70;
enqueue = 0x9bd470;
blocking = 0x87c86c;
withOptions = 0x87c964;
normalOffset = 0xb87c80;
awaitAgain = 0xb87c68;
readRows = 0xb87c98;
copyState = 0xb87cc4;
finish = 0xb87a00;
catchError = 0x108e48c;
complete = 0xb3fdc4;
scaffoldStub = 0x8c4c80;
week1Body = 0xc0fc54;
week2Body = 0xc106b4;
week3Body = 0xc113f8;
yearNoDomainEpilogue = 0xf5f654;
weekLs1Continue = 0xdcf660;
weekLs2Continue = 0xdd063c;
weekLs3Continue = 0xdd1940;
yearLsEContinue = 0xdd6eac;
yearLsMContinue = 0xdd724c;
yearPortOuterContinue = 0xbc6bc4;
yearPortPopContinue = 0xdd7dc8;
yearPortEContinue = 0xdd7d68;
monthEContinue = 0xdc85c4;
monthPContinue = 0xdc85fc;
monthListContinue = 0xd673bc;
weekOnRefresh = 0xf5f584;
allocCustomScroll = 0xb8abd0;
allocPadding = 0xb17130;
schoolForceRefresh = 0xcf4d30;
yearOnRefresh = 0xf5f5e8;
allocScreen = 0x91a694;
screenContinue = 0xc37c2c;
screenName = 0xc37c44;
domainContinue = 0xcf4d7c;
accountDone = 0xcf4e24;
monthReload = 0xdc74b8;
announcementsReload = 0xcf4e34;
