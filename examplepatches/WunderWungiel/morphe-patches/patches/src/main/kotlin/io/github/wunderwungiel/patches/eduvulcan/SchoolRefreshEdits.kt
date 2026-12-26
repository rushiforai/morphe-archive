package io.github.wunderwungiel.patches.eduvulcan

/** School screen hooks linked with the shared refresh payload for build 1042. */
internal object SchoolRefreshEdits {
    val edits = listOf(
        // Attendance week: portrait bodies get their indicator inside Scaffold, landscape ones at the return.
        refreshHook(
            "Attendance week vacation wrapper (0xcca570)",
            "223002b8621f71f9227002b86257409142d845f922b002b862df409142b840f9" +
                "22f002b84edcef97a1035ff801b001b861bf4191213c42f901f001b861e74091",
            "745117144edcef977e511714",
        ),
        refreshHook(
            "Attendance week loaded wrapper (0xccafd0)",
            "223002b8621f71f9227002b86257409142d845f922b002b862df409142b840f9" +
                "22f002b8b6d9ef97a1835ff801b001b8a1035ef801f001b861e74091217c40f9",
            "f64e1714b6d9ef97004f1714",
        ),
        refreshHook(
            "Attendance week loading wrapper (0xccbd14)",
            "223002b8621f71f9227002b86257409142d845f922b002b862df409142b840f9" +
                "22f002b865d6ef97a1835ff801b001b861bf4191213c42f901f001b861e74091",
            "bf4b171465d6ef97c94b1714",
        ),
        refreshHook(
            "Attendance week landscape vacation return (0xdd0e80)",
            "5e2e1394e10300aaa0035ff8a1831ff820f000b8400080d220b000b8a01efa97" +
                "a1835ff8017005b861f76bf901b000b8c1c2009101f000b8013002b81fb002f8",
            "87371314",
        ),
        refreshHook(
            "Attendance week landscape vacation wrap (0xdd0ed8)",
            "21d845f901f004b861df409121b840f9013005b861e7409121c040f901b001b8" +
                "ef031daafd79c1a8c0035fd6f821139475ffff17fd79bfa9fd030faa06000094",
            "68371314",
        ),
        refreshHook(
            "Attendance week landscape loaded return (0xdd1e4c)",
            "6b2a1394e10300aaa0035ff8a1831ff820f000b8400080d220b000b8ad1afa97" +
                "a1835ff8017005b861f76bf901b000b8c1c2009101f000b8013002b81fb002f8",
            "aa331314",
        ),
        refreshHook(
            "Attendance week landscape loaded wrap (0xdd1ea4)",
            "21d845f901f004b861df409121b840f9013005b861e7409121c040f901b001b8" +
                "ef031daafd79c1a8c0035fd6051e13946dffff17fd79bfa9fd030faaefa100d1",
            "8b331314",
        ),
        refreshHook(
            "Attendance week landscape loading return (0xdd3150)",
            "aa251394e10300aaa0035ff8a1831ff820f000b8400080d220b000b8ec15fa97" +
                "a1835ff8017005b861f76bf901b000b8c1c2009101f000b8013002b81fb002f8",
            "ff2e1314",
        ),
        refreshHook(
            "Attendance week landscape loading wrap (0xdd31a8)",
            "21d845f901f004b861df409121b840f9013005b861e7409121c040f901b001b8" +
                "ef031daafd79c1a8c0035fd64419139475ffff17fd79bfa9fd030faaef4100d1",
            "e02e1314",
        ),
        // Attendance month and year: wrap what each BlocBuilder returns. Short lists need scrollable physics too.
        refreshHook(
            "Attendance year portrait wrap return (0xc8babc)",
            "e21aec97e10300aaa0835ff820b000b864a741f9b3abf497a0831ff81f000094" +
                "a1835ff801b000b8ef031daafd79c1a8c0035fd6fd361894c8ffff17fd79bfa9",
            "d44c1814",
        ),
        refreshHook(
            "Attendance year portrait wrap epilogue (0xc8bac4)",
            "a0835ff820b000b864a741f9b3abf497a0831ff81f000094a1835ff801b000b8" +
                "ef031daafd79c1a8c0035fd6fd361894c8ffff17fd79bfa9fd030faaef2100d1",
            "cf4c1814",
        ),
        refreshHook(
            "Attendance month list physics (0xd68f88)",
            "b0835ef8f00100f9e10300aaa2835ff8a3035cf864774191840044f9d827f797" +
                "a0035ff8ef031daafd79c1a8c0035fd6cbc114942fffff17824382d24240a0f2",
            "d6d71414",
        ),
        refreshHook(
            "Attendance month empty return (0xdc9de0)",
            "81000054600b419100b446f903000014600b419100b846f9a0831ff8fe01fc97" +
                "e10300aaa0835ff820b000b8c0c2009120f000b8e00301aaef031daafd79c1a8",
            "eb531314",
        ),
        refreshHook(
            "Attendance month empty wrap (0xdc9df8)",
            "a0831ff8fe01fc97e10300aaa0835ff820b000b8c0c2009120f000b8e00301aa" +
                "ef031daafd79c1a8c0035fd610000094a0831ff81f00166b2001005409000094",
            "e2531314",
        ),
        refreshHook(
            "Attendance month populated return (0xdc9e18)",
            "ef031daafd79c1a8c0035fd610000094a0831ff81f00166b2001005409000094" +
                "a1835ff801b000b8ef031daafd79c1a8c0035fd6263e1394d1ffff174c3f1394",
            "ed531314",
        ),
        refreshHook(
            "Attendance month populated wrap (0xdc9e20)",
            "c0035fd610000094a0831ff81f00166b2001005409000094a1835ff801b000b8" +
                "ef031daafd79c1a8c0035fd6263e1394d1ffff174c3f1394822390d24241a0f2",
            "e8531314",
        ),
        refreshHook(
            "Attendance year landscape empty return (0xdd86bc)",
            "4f101394e10300aaa0035ff8a1831ef820f000b8400080d220b000b89100fa97" +
                "e10300aaa0835ef8207005b863f76bf923b000b8c4c2009124f000b8243002b8",
            "e4191314",
        ),
        refreshHook(
            "Attendance year landscape empty wrap (0xdd871c)",
            "26f004b867df4091e7b840f9273005b860e7409100c040f920b001b8e00301aa" +
                "ef031daafd79c1a8c0035fd6a8835ff863f76bf9c4c20091651f71f966574091",
            "c9191314",
        ),
        refreshHook(
            "Attendance year landscape full return (0xdd8a5c)",
            "223002b86257409142ec45f922b002b83ff002f8a2035ff822b000b88b6ff997" +
                "61f76bf901b000b8c1c2009101f000b8a1835ff8013002b8611f71f9017002b8",
            "0f191314",
        ),
        refreshHook(
            "Attendance year landscape full wrap (0xdd8a94)",
            "611f71f9017002b86157409121d845f901b002b861df409121b840f901f002b8" +
                "ef031daafd79c1a8c0035fd609031394bbfeff1782238cd20240a0f2360f1314",
            "fb181314",
        ),
        refreshHook(
            "Attendance year portrait empty return (0xdd9578)",
            "203002b86057409100ec45f920b002b83ff002f8a0035ff820b000b8404df897" +
                "e10300aa60bf419100c842f920f000b8a0835ff820b000b8e00301aaef031daa",
            "5f161314",
        ),
        refreshHook(
            "Attendance year portrait empty wrap (0xdd9594)",
            "404df897e10300aa60bf419100c842f920f000b8a0835ff820b000b8e00301aa" +
                "ef031daafd79c1a8c0035fd6203001b8e30301aa61bf419121cc42f9020880d2",
            "5e161314",
        ),
        refreshHook(
            "Attendance year portrait list physics (0xdd95d8)",
            "a0831ff84a67f597e10300aaa2835ff8a3035bf8a0831ff8641b41f94466f597" +
                "a0835ff8ef031daafd79c1a8c0035fd637001394dcfeff1769234091299547f9",
            "3d161314",
        ),
        // School announcements.
        refreshHook(
            "School announcements context (0xcf1948)",
            "8100005461874091211c40f90300001461874091212040f9a0835ff8a1031ff8" +
                "1e82f397a0831ef8b0035ff8de820091fe4100a9e10300aa62f74091427845f9",
            "77b51614",
        ),
        refreshHook(
            "School announcements allocation (0xcf194c)",
            "61874091211c40f90300001461874091212040f9a0835ff8a1031ff81e82f397" +
                "a0831ef8b0035ff8de820091fe4100a9e10300aa62f74091427845f963f74091",
            "7bb51614",
        ),
        refreshHook(
            "School announcements child (0xcf1960)",
            "a0835ff8a1031ff81e82f397a0831ef8b0035ff8de820091fe4100a9e10300aa" +
                "62f74091427845f963f74091637c45f964ef4091847445f96270f39761f74091",
            "86b51614",
        ),
        // Grades and Notes: wrap each tab, or the body before Screen.
        refreshHook(
            "Grades tabs NestedScrollView return (0xd77efc)",
            "601f71f9207001b800106e1e20b001fc6257409142d845f9223002b8643efc97" +
                "e20300aa60f76bf9a2031ff840f000b8c0c20091403001b8a3835ef861174191",
            "289c1414",
        ),
        refreshHook(
            "Grades diagnostic scroll physics (0xe1b910)",
            "611f71f9417002b86157409121d845f941b002b861df409121b840f941f002b8" +
                "61df4091217c42f93a88f797e30300aa200080d2a3831ff8603001f860df4091",
            "2d0e1214",
        ),
        refreshHook(
            "Grades list screen allocation (0xe1f704)",
            "4000005449f91194fe4ef497e10300aaa2035ef8a0031ff8640741f9eb18fa97" +
                "afcaee97a0831ef8b0835ff8de820091fe4100a9e10300aaa2035ff863ef4091",
            "91fe1114",
        ),
        refreshHook(
            "Grades list screen return (0xe1f708)",
            "49f91194fe4ef497e10300aaa2035ef8a0031ff8640741f9eb18fa97afcaee97" +
                "a0831ef8b0835ff8de820091fe4100a9e10300aaa2035ff863ef409163cc45f9",
            "92fe1114",
        ),
        refreshHook(
            "Notes tabs TabBarView return (0xe466fc)",
            "203002b86057409100ec45f920b002b83ff002f8a0835ff820b000b80e000094" +
                "410080d201b000f81f3001f8a1035ff801f001b8ef031daafd79c1a8c0035fd6",
            "3b621114",
        ),
        refreshHook(
            "Notes empty category scroll (0xe469f0)",
            "21801c8ba1031ff8ff0efa97e10300aaa0035ff820b000b8c0c2009120f000b8" +
                "e00301aa0f000014e30301aa61534191215040f9020880d27c581194a0831ff8",
            "e6611114",
        ),
        refreshHook(
            "Notes tab content return (0xe46a2c)",
            "a0831ff835b2f397e10300aaa2835ff8a3835ef8a0831ff8641b41f92fb1f397" +
                "a0835ff8ef031daafd79c1a8c0035fd6224b1194d8ffff17fd79bfa9fd030faa",
            "dd611114",
        ),
        // Homework and Exams: wrap the list, or the body before Screen.
        refreshHook(
            "Exams landscape selected-date return (0xce39fc)",
            "64ff40f9c33cf097e10300aa7b00009461f74091210442f9a0831ff874000094" +
                "820080d2a0031ff802f000b8a1035ef8013001b8a3835ef86153419121f840f9",
            "6cee1614",
        ),
        refreshHook(
            "Exams landscape screen allocation (0xce3b5c)",
            "00d845f920f004b860df409100b840f9203005b860e7409100c040f920b001b8" +
                "99b9f397a0831ff8d0c20091be835df8fe4100a9e10300aaa2035ff863534191",
            "00ee1614",
        ),
        refreshHook(
            "Exams portrait closure return (0xd70c2c)",
            "020880d2faaf1494a3035ff861134191218843f9a0031df8020880d2f4af1494" +
                "a3035ff861134191218c43f9a0031ff8020880d2eeaf1494a0831cf89cd1fb97",
            "bcb91414",
        ),
        refreshHook(
            "Exams portrait screen allocation (0xd70d7c)",
            "601f71f9207002b86057409100d845f920b002b860df409100b840f920f002b8" +
                "1185f197a0031ff8d0820091be035ef8fe4100a9e10300aaa2835ff863134191",
            "4fb91414",
        ),
        refreshHook(
            "Homework landscape date return (0xd78918)",
            "17e9ed97013041b821801c8b207040b800801c8ba1835ef8a0831ff8b0acfd97" +
                "61f74091210442f9a0031ef8a9acfd97820080d2a0831df802f000b8a1835ff8",
            "589a1414",
        ),
        refreshHook(
            "Homework landscape screen allocation (0xd78a88)",
            "00d845f920f004b860df409100b840f9203005b860e7409100c040f920b001b8" +
                "ce65f197a0831ff8d0c20091f00100f9e10300aaa2035ff86317419163bc40f9",
            "ec991414",
        ),
        refreshHook(
            "Homework portrait empty branch (0xe36274)",
            "6057409100bc45f920f000b860174191006c41f9207001b8a0035ef820b000b8" +
                "e00301aaef031daafd79c1a8c0035fd6614f4191210841f9020880d25a9a1194",
            "d9a31114",
        ),
        refreshHook(
            "Homework portrait populated branch (0xe362bc)",
            "e10300aaa2835ff8a3835df8a0831ff8641b41f90df3f39761df4091217c42f9" +
                "d11df797210080d2013001f861df4091218042f901b001b8a1835ff801b000b8",
            "cba31114",
        ),
        refreshHook(
            "Homework portrait wrap return (0xe362c0)",
            "a2835ff8a3835df8a0831ff8641b41f90df3f39761df4091217c42f9d11df797" +
                "210080d2013001f861df4091218042f901b001b8a1835ff801b000b8ef031daa",
            "d0a31114",
        ),
        // Calendar: one indicator around the screen, with a pullable week switcher.
        refreshHook(
            "Calendar switcher wrap (0xd91734)",
            "8e4dfb978a4dfb97e10300aaa08359f8a1831ff820b000b8a0035cf820f000b8" +
                "7f000094e10300aaa0035ef8a1831ef820b000b877000094e10300aaa0035ef8",
            "30371414",
        ),
        refreshHook(
            "Calendar switcher return (0xd91738)",
            "8a4dfb97e10300aaa08359f8a1831ff820b000b8a0035cf820f000b87f000094" +
                "e10300aaa0035ef8a1831ef820b000b877000094e10300aaa0035ef8a1831cf8",
            "32371414",
        ),
        refreshHook(
            "Calendar column list (0xd91868)",
            "60f34091007c46f960b001b8a0835df860b000b8e10316aa020180d2a6301494" +
                "e20300aaa0035ff8a2831df840f000b8a0835ff8403001b8a0835ef8407001b8",
            "02371414",
        ),
        refreshHook(
            "Calendar screen return (0xd91904)",
            "212440f9013002b86157409121ec45f901b002b81ff002f8a1835ff801b000b8" +
                "ef031daafd79c1a8c0035fd66d1f149442feff1769234091299547f933211494",
            "e1361414",
        ),
        // A pull syncs the selected account, then reloads only a cubit that is still current.
        refreshHook(
            "Account sync domain receiver (0xb2adf0)",
            "403f40f9008855f9504b40f91f00106b81000054625b409142b846f94c791d94" +
                "a1035ff8a0831ef868f0fa97e10316aa420080d2a0031ef83dcb1d94e20300aa",
            "92d21d14",
        ),
        refreshHook(
            "Account sync guarded reload (0xb2ae88)",
            "a1835ef8a2835df864f74091849045f91d020094e10300aaa1831ef87e761d94" +
                "a1035ff808000094e10300aaa1031ff879761d94e00316aad4751d1408ba1d94",
            "74d21d1416d31d94",
        ),
        // These handlers drop their reload Future. Return it to a pull only.
        refreshHook(
            "Attendance week refresh return (0xf529d4)",
            "00010054d0c20091f00100f9a1835ff8e20300aa64034191845844f94b74ee97" +
                "e00316aaef031daafd79c1a8c0035fd6381b0d94f0ffff17fd79bfa9fd030faa",
            "7f340d14",
        ),
        refreshHook(
            "Attendance year refresh domain branch (0xf52a1c)",
            "a1831ff8502740f9ff0110eb8901005461c77df968f4e297703b7df91f00106b" +
                "61000054a1835ff881def497e00316aaef031daafd79c1a8c0035fd6231b0d94",
            "e1010054",
        ),
        refreshHook(
            "Attendance year refresh return (0xf52a28)",
            "8901005461c77df968f4e297703b7df91f00106b61000054a1835ff881def497" +
                "e00316aaef031daafd79c1a8c0035fd6231b0d94f4ffff17fd79bfa9fd030faa",
            "6a340d14",
        ),
        // Calendar reloads after a blocking sync of the visible span.
        refreshHook(
            "Calendar reload span (0xd8fa40)",
            "a0035ef8207000f8e20301aaa1835df8efa1e797a1035ff8a2835df8e30300aa" +
                "11000094e10300aaa1031ff88ce31394e00316aae7e213141b271494d0ffff17",
            "e4401494",
        ),
        refreshHook(
            "Calendar reload phase (0xd8fa44)",
            "207000f8e20301aaa1835df8efa1e797a1035ff8a2835df8e30300aa11000094" +
                "e10300aaa1031ff88ce31394e00316aae7e213141b271494d0ffff17e0000036",
            "ee401414",
        ),
        refreshHook(
            "Calendar reload completion (0xd8fa50)",
            "efa1e797a1035ff8a2835df8e30300aa11000094e10300aaa1031ff88ce31394" +
                "e00316aae7e213141b271494d0ffff17e000003609f05ff8297d4cd331e982d2",
            "fb401414",
        ),
        refreshHook(
            "Calendar sync marker (0xd91f7c)",
            "a3031ef8e30302aaa1031ff8a2831ef8502740f9ff0110eba9070054610080d2" +
                "272a1494e20300aaa1035ff8a2831df841f000b8a3835ef8433001b8a5035ef8",
            "c3371494",
        ),
        refreshHook(
            "Calendar sync options (0xd92000)",
            "a3835ef8a5035ef822000094e10300aaa1031ff822da1394a0031ff884a5eb97" +
                "a3835df86113419121f445f9a0831ef8020880d2f92a1494a3835df861134191",
            "ae371414",
        ),
        refreshHook(
            "Calendar blocking sync (0xd9205c)",
            "6413419184fc45f976a4eb97b0835ef8f00100f9a1035ff864334091840847f9" +
                "6840f197e00316aa63d91314971d1494c3ffff17fd79bfa9fd030faaef0102d1",
            "a5371494",
        ),
        refreshHook(
            "Calendar sync result (0xd92060)",
            "84fc45f976a4eb97b0835ef8f00100f9a1035ff864334091840847f96840f197" +
                "e00316aa63d91314971d1494c3ffff17fd79bfa9fd030faaef0102d1b6831ff8",
            "ab371414",
        ),
        // Lesson plan: the landscape scroll view, then both portrait tabs with their empty results.
        refreshHook(
            "Lesson plan landscape wrapper (0xc67e14)",
            "403005b860e7409100c040f940b001b8611b6ef973b4ed97a2835ff8407000b8" +
                "eba8f597a0031ff8b0835ef8f00100f9e10300aaa2835ff8635f4191635841f9",
            "e7dd1814",
        ),
        refreshHook(
            "Lesson plan landscape return (0xc67e18)",
            "60e7409100c040f940b001b8611b6ef973b4ed97a2835ff8407000b8eba8f597" +
                "a0031ff8b0835ef8f00100f9e10300aaa2835ff8635f4191635841f964db4091",
            "06de1814",
        ),
        refreshHook(
            "Lesson plan lessons vacation (0xe525a8)",
            "c0033fd620050035a00b40f9013042b821801c8b3f00166ba0000054601b6ff9" +
                "ef031daafd79c1a8c0035fd6e2f1e69701f05ff8217c4cd33ff03ef181000054",
            "d8331114",
        ),
        refreshHook(
            "Lesson plan lessons empty (0xe52624)",
            "a0831ef8f3dff997e10300aaa0835ef820b000b8c0c2009120f000b8e00301aa" +
                "ef031daafd79c1a8c0035fd6a3035ff8a0835ff86137409121e047f9513ce897",
            "b9331114",
        ),
        refreshHook(
            "Lesson plan lessons return (0xe526d0)",
            "61774191212042f9e30316aaa0831ff8020880d24d291194a0031ff80683f397" +
                "e10300aaa2835ff8a3035ef8a5035ff8a0831ff8649344f9abdafa97a0835ff8",
            "8a331114",
        ),
        refreshHook(
            "Lesson plan lessons populated (0xe526ec)",
            "0683f397e10300aaa2835ff8a3035ef8a5035ff8a0831ff8649344f9abdafa97" +
                "a0835ff8ef031daafd79c1a8c0035fd6f21b119492ffff17fd79bfa9fd030faa",
            "89331114",
        ),
        refreshHook(
            "Lesson plan substitutions return (0xe54038)",
            "6177419121dc41f9e30316aaa0831ff8020880d2f3221194a0031ff8ac7cf397" +
                "e10300aaa2835ff8a3035ef8a5035ff8a0831ff8649344f951d4fa97a0835ff8",
            "472d1114",
        ),
        refreshHook(
            "Lesson plan substitutions populated (0xe54054)",
            "ac7cf397e10300aaa2835ff8a3035ef8a5035ff8a0831ff8649344f951d4fa97" +
                "a0835ff8ef031daafd79c1a8c0035fd6a00b40f9013042b821801c8b3f00166b",
            "462d1114",
        ),
        refreshHook(
            "Lesson plan substitutions vacation (0xe5407c)",
            "fd79c1a8c0035fd6a00b40f9013042b821801c8b3f00166ba0000054601b6ff9" +
                "ef031daafd79c1a8c0035fd62debe69701f05ff8217c4cd33ff03ef181000054",
            "3a2d1114",
        ),
        refreshHook(
            "Lesson plan substitutions empty (0xe540f0)",
            "6077419100ec41f9a0831ff83ed9f997a1835ff801b000b8c1c2009101f000b8" +
                "ef031daafd79c1a8c0035fd67215119498ffff17fd79bfa9fd030faaef2100d1",
            "1d2d1114",
        ),
    )
}
