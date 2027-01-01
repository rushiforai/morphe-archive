## [1.6.0](https://github.com/HagiaHaya/morphe-patches/compare/v1.5.1...v1.6.0) (2026-12-31)

### 🐛 Bug Fixes

* **Aethric:** a finished upgrade card is only matched to the step it finished (no bogus log rows, next step stays known) ([851d723](https://github.com/HagiaHaya/morphe-patches/commit/851d7239db252dd1765303b695cb7e0c2e99d228))
* **Aethric:** a flee in which nobody hit anybody is not a Skip Losing Monsters result ([e4eb742](https://github.com/HagiaHaya/morphe-patches/commit/e4eb742ee3872f346bc77bf6711019a5289d9d2d))
* **Aethric:** Always take quests from NPCs met outside towns ([56c18c5](https://github.com/HagiaHaya/morphe-patches/commit/56c18c52f29de0c4a57ee0db48754fecea9912f0))
* **Aethric:** Auto Battle always fights packs; fix Interaction Range and Teleport pictures ([fb882b9](https://github.com/HagiaHaya/morphe-patches/commit/fb882b9cb8e9b9b74d6cd95b0fc6a79918764fd3))
* **Aethric:** Auto Battle engages mobs directly instead of tapping markers ([61352b6](https://github.com/HagiaHaya/morphe-patches/commit/61352b690ea59ffbc73f99de9e6636f3155753dd))
* **Aethric:** Auto Battle keeps finding monsters ([a4420a0](https://github.com/HagiaHaya/morphe-patches/commit/a4420a0e357effc6a69fb2695490252f3fc313bb))
* **Aethric:** Auto Battle never starts a fight ([c2ea6f8](https://github.com/HagiaHaya/morphe-patches/commit/c2ea6f8d8dc0f6b41f2ba547fe3281ed20ab47a4))
* **Aethric:** Auto Battle never starts a fight ([b3f1cf2](https://github.com/HagiaHaya/morphe-patches/commit/b3f1cf20007b584a7ba7d4aacc9b0237c7c381bc))
* **Aethric:** Auto Battle never travels to the tapped mob ([c96766c](https://github.com/HagiaHaya/morphe-patches/commit/c96766c3ee5954e6a9acb9951b16ec10d235f4d5))
* **Aethric:** Auto Battle stalls in fights and never finishes them ([08a4903](https://github.com/HagiaHaya/morphe-patches/commit/08a4903434ea2a6967544ee6f1ddd067f966b60e))
* **Aethric:** Auto Battle waits instead of starting fights it would flee at once when out of mana and mana potions ([395da1f](https://github.com/HagiaHaya/morphe-patches/commit/395da1f5cfe1d4947fa86135f5d5445a901e6781))
* **Aethric:** Auto Continue closes game cards; Battle Action is saved ([7c7f009](https://github.com/HagiaHaya/morphe-patches/commit/7c7f009446885c643f78bcadb7ffe2364f52fa90))
* **Aethric:** Auto Continue doesn't dismiss the battle result screen ([cb125fb](https://github.com/HagiaHaya/morphe-patches/commit/cb125fb7f37b1e2506ef1f9807928368989b9c3e))
* **Aethric:** Auto Fisher only fights fishing battles ([54ca573](https://github.com/HagiaHaya/morphe-patches/commit/54ca57310060b082ae54621bf10fdaa5ab21fbeb))
* **Aethric:** Auto Heal never finds its HUD component ([9823dd3](https://github.com/HagiaHaya/morphe-patches/commit/9823dd32b310e0aa8f672e25efbc76f52619a6d8))
* **Aethric:** Auto Heal, Auto Continue and session stats fixes from a play test ([2f296af](https://github.com/HagiaHaya/morphe-patches/commit/2f296afe75df6a95ceee01fc7255a7529f8a073d))
* **Aethric:** Auto Quests no longer keeps the hero from fighting ([d101cc2](https://github.com/HagiaHaya/morphe-patches/commit/d101cc2ce39ae7d57265a2035d3276140d7d2c26))
* **Aethric:** Auto Rematch holds Hold to Battle in the Arena of Blades ([4f433d4](https://github.com/HagiaHaya/morphe-patches/commit/4f433d437241ee2aee85102bc5575dce8f9ba62d))
* **Aethric:** Auto Upgrade collects upgrades finishing close together on one trip ([ab5ffe3](https://github.com/HagiaHaya/morphe-patches/commit/ab5ffe3e2e01a8a2610c257f31976adea93f4f69))
* **Aethric:** Auto Upgrade judges swaps on the hero's real fights in town too; 1% margin, one swap per check, 6 h per slot, player refresh ([7cc41cd](https://github.com/HagiaHaya/morphe-patches/commit/7cc41cdc56994ee484dbbb7a17e000cc93ed3cbe))
* **Aethric:** Auto Upgrade retries a check the game could not answer; wears a spare only if better now and next tier ([9aa1f9b](https://github.com/HagiaHaya/morphe-patches/commit/9aa1f9b338c07b7338a18ad37244d74589dafc89))
* **Aethric:** Auto Upgrade shares the material stock across a trip's steps and keeps the worn items' next-step materials ([64c0dac](https://github.com/HagiaHaya/morphe-patches/commit/64c0dacf267de84c52f4a51d1c88e5030bf48ad1))
* **Aethric:** Auto Upgrade starts a due Blacksmith trip once the current fight ends ([67e4730](https://github.com/HagiaHaya/morphe-patches/commit/67e47303a0bbf2df69d98f7b7dd2fe7bba91df84))
* **Aethric:** Auto Upgrade starts nothing else in a slot whose spare is upgrading ([3933be3](https://github.com/HagiaHaya/morphe-patches/commit/3933be39c6fedbf506d884dfa3bfe2f452a36ea6))
* **Aethric:** Best for my tier leaves a region with no monsters ([7c46b53](https://github.com/HagiaHaya/morphe-patches/commit/7c46b5347a906e0c5940676cb5a4fac66ec88ef8))
* **Aethric:** Claim Rewards collects satisfied goals ([4b2a2fb](https://github.com/HagiaHaya/morphe-patches/commit/4b2a2fbd2f38bf90c57113ad6bd45e12c01b0b67))
* **Aethric:** Claim Rewards opens event loot bags full ([9f29a92](https://github.com/HagiaHaya/morphe-patches/commit/9f29a92d47c36cb4ebb518f91ba26b9961c4f0c0))
* **Aethric:** Daily upkeep survives a request that never answers ([bde6529](https://github.com/HagiaHaya/morphe-patches/commit/bde65294ccf7ae248aa178ea6c67a167480e340d))
* **Aethric:** Dungeon fights share one battle id: per-foe fight memory and log rows ([55d859b](https://github.com/HagiaHaya/morphe-patches/commit/55d859b12d95b1c1844dfd458b9aafed3203ceec))
* **Aethric:** Edge Fights rates monsters for a healed hero ([6473a78](https://github.com/HagiaHaya/morphe-patches/commit/6473a78f8a9ca7fb541ad313cd84e9a5b24d7281))
* **Aethric:** Edge Fights rates monsters with the hero's current mana ([e53552f](https://github.com/HagiaHaya/morphe-patches/commit/e53552f8f4728acb9f4c93d42998e6de84ac666b))
* **Aethric:** Fix Potion Refill shop lookup and Auto Quests targets ([88cccd2](https://github.com/HagiaHaya/morphe-patches/commit/88cccd2161a23fc9208c35e6cf851cbe5982e4fc))
* **Aethric:** Fourth play test: dungeon floor breaks, easy runs, guild hunt tiers ([de7b19e](https://github.com/HagiaHaya/morphe-patches/commit/de7b19eb4caa2860c76981da4e6070200a3424f6))
* **Aethric:** Harden Auto Quests buying, item hunts and walks ([aeca141](https://github.com/HagiaHaya/morphe-patches/commit/aeca1410ada94280d071bf50ccac1bf1b01f02a2))
* **Aethric:** Harden Auto Quests state machine ([078d2f4](https://github.com/HagiaHaya/morphe-patches/commit/078d2f4d2d3b6e04ad9de5002ae59d2e9feb4b0f))
* **Aethric:** Improve auto battle timing, healing and quest targeting ([3f3b688](https://github.com/HagiaHaya/morphe-patches/commit/3f3b688475df1ed1ea2396aa120a8e54136b1229))
* **Aethric:** In-Battle Potions skips potions that cannot help ([9c7ed81](https://github.com/HagiaHaya/morphe-patches/commit/9c7ed81a5100562dfd7382540187466026ca8d58))
* **Aethric:** Keep map bridge teleports and walks out of water ([7a3176f](https://github.com/HagiaHaya/morphe-patches/commit/7a3176fa6d8571b4bafb502dde163c6701279dbc))
* **Aethric:** Log receiver matches rows by time and Battle Log id ([908b963](https://github.com/HagiaHaya/morphe-patches/commit/908b96311e929c12d476d250877276fd891a424b)), closes [1-#5](https://github.com/HagiaHaya/1-/issues/5)
* **Aethric:** Potion Refill tries a refused buy once more ([889d187](https://github.com/HagiaHaya/morphe-patches/commit/889d187952f6ea24400845f2e64731fd7109a9de))
* **Aethric:** Quick fights counted as flees ([e48f732](https://github.com/HagiaHaya/morphe-patches/commit/e48f73242ead6a17f3e5ade2645a490f8f47d016))
* **Aethric:** Record fights as they open; retrain Win Chance with the player's mage ([23a0679](https://github.com/HagiaHaya/morphe-patches/commit/23a067932234537eba013ea5f2735ba8ee2d5164))
* **Aethric:** Regions the hero was just in are never marked unreachable ([74d78e6](https://github.com/HagiaHaya/morphe-patches/commit/74d78e69cc41880765e8e8fbb8f2388cd5769f6f)), closes [#134](https://github.com/HagiaHaya/morphe-patches/issues/134)
* **Aethric:** Remember empty XP regions; a session refresh no longer ends the fight on screen ([329308c](https://github.com/HagiaHaya/morphe-patches/commit/329308c95f1a909ed951a82be7aed3811b08b9a7))
* **Aethric:** Restore PairIP strings and methods in bypass ([29f8e84](https://github.com/HagiaHaya/morphe-patches/commit/29f8e847b810d871cdb217bb8b21949e528e4623))
* **Aethric:** Restore quest timer merge guards ([b3433fd](https://github.com/HagiaHaya/morphe-patches/commit/b3433fd4bfd55629f76dce71304c6aced4bf47f8))
* **Aethric:** Return after a defeat; fights left unplayed after an old battle closed ([80c4357](https://github.com/HagiaHaya/morphe-patches/commit/80c4357b7b24cdd1bdd98a4e34d3b6bc9c8db9ba))
* **Aethric:** Save every Quick Hacks setting across restarts ([690a833](https://github.com/HagiaHaya/morphe-patches/commit/690a833593ffd1239a5b959d2c4823a29c4818aa))
* **Aethric:** Skip Losing Monsters ignores world raid and arena fights ([72fac4b](https://github.com/HagiaHaya/morphe-patches/commit/72fac4ba11583b671c0bb1f03f979a1ec69c02f4))
* **Aethric:** Stop sending the hero and session id to a third-party server ([93c7224](https://github.com/HagiaHaya/morphe-patches/commit/93c7224e807de5fe63d5d1b1d74e70bb2d171124))
* **Aethric:** Take NPC quests on the world map and in towns in Auto Quests ([4484a4f](https://github.com/HagiaHaya/morphe-patches/commit/4484a4fdb5b4038519334641f7e9582231798559))
* **Aethric:** Take quests from Adventurer's Guild halls in Auto Quests ([fdb5bf9](https://github.com/HagiaHaya/morphe-patches/commit/fdb5bf9b47837f6911bc6a5f3be87f381fac8a3f))
* **Aethric:** Take traveler quests in Auto Quests ([3522fc4](https://github.com/HagiaHaya/morphe-patches/commit/3522fc408b8f56b45e793293bacfaf1bb4cd5159))
* **Aethric:** Tapping the map starts fights with unseen mobs ([896d6a7](https://github.com/HagiaHaya/morphe-patches/commit/896d6a7c543fd64c940936252ce3532e285e2986)), closes [#giga-right-bar](https://github.com/HagiaHaya/morphe-patches/issues/giga-right-bar)
* **Aethric:** Teleport and Auto Walk never find the game scene ([85a7a92](https://github.com/HagiaHaya/morphe-patches/commit/85a7a92fcd747cae5912a39b54903141f1b5a44c))
* **Aethric:** Third play test: Origin Town upgrade order, guild hunt focus, manual moves ([9ffe543](https://github.com/HagiaHaya/morphe-patches/commit/9ffe543e23d077841ba197ac8b4322e27a416c4e))
* **Aethric:** Town tour review fixes ([5276703](https://github.com/HagiaHaya/morphe-patches/commit/527670316c9e4034e2c2da417835c06137943293))
* **Aethric:** Upgrade Planner keeps the worn item's row in every slot ([668e5ff](https://github.com/HagiaHaya/morphe-patches/commit/668e5ff5bb84ea7b3fff6faa1c4208298ef76670))
* **Aethric:** Upgrade Planner weighs resistance from all three gear tests (tier-8 weapon test); one spare worn per slot ([a0e404d](https://github.com/HagiaHaya/morphe-patches/commit/a0e404dd8b2cf11d3a1248f8264f63dcc9a4144c))
* **Aethric:** Upgrade Planner: HP lost per fight grows with fight length ([0ee87e8](https://github.com/HagiaHaya/morphe-patches/commit/0ee87e85c8790e265bd2748124343e08e12a9eea))
* **Aethric:** Walk instead of teleporting when Auto Quests Teleport is off ([65edb08](https://github.com/HagiaHaya/morphe-patches/commit/65edb087addee7bced71f169498e68fb87c3a144))
* **Aethric:** Walk through quest regions in Auto Quests ([41c2ed6](https://github.com/HagiaHaya/morphe-patches/commit/41c2ed6ba756046e3eab1ebe895f192c6ea58c70))
* **Aethric:** Win Chance trainer drops ghost fights logged with one turn; retrain checked, not shipped ([69b36bd](https://github.com/HagiaHaya/morphe-patches/commit/69b36bda9c95d2609f13fa4764afbb28e5ef4073))
* **Aethric:** Win Chance trainer drops no-contact flees whatever they lasted when hits are logged; tier-8 retrain checked, not shipped ([7cce661](https://github.com/HagiaHaya/morphe-patches/commit/7cce6611b66aa51da527464792e59b29152a5261))
* **Aethric:** XP Region leaves empty regions despite edge steps, goes at most one tier down and waits there; farmed regions never get the day-long empty skip ([bf5be26](https://github.com/HagiaHaya/morphe-patches/commit/bf5be26a1a53c71107b8d5b07db26a98e815189d))
* **Aethric:** XP Region retries an ignored teleport and waits in towns ([7b58ee8](https://github.com/HagiaHaya/morphe-patches/commit/7b58ee8548f59d9c43c549acd01a3823857a7500))
* **Aethric:** XP Region skips regions the hero cannot reach; Edge Fights band 35-85% ([a0baeab](https://github.com/HagiaHaya/morphe-patches/commit/a0baeaba57ff4aafe0c2c7bd3082225c6d68a0e8))
* **Aethric:** XP Region walks when teleports are undone ([3dc1193](https://github.com/HagiaHaya/morphe-patches/commit/3dc119344bc12e1000ed96dc9ba05b33cfc4d19b))
* **GmsCore support:** Use Morphe MicroG 8.0, which has a new package name ([085ce89](https://github.com/HagiaHaya/morphe-patches/commit/085ce891ed2e4b14436882920eaac818741bb689))
* **Jakdojade:** Also skip setMapType in the Fix map crash patch ([94a018f](https://github.com/HagiaHaya/morphe-patches/commit/94a018f8cea02efdd06541838b1743dc1159b84d))
* **Jakdojade:** Remove the Fix map crash patch, which kept the app from using its own map style ([ee5304c](https://github.com/HagiaHaya/morphe-patches/commit/ee5304cb9285e0d41364b88c734cfe988df6116f))

### ✨ New Features

* **Aethric:** Add Auto Fisher automation ([fcd8e30](https://github.com/HagiaHaya/morphe-patches/commit/fcd8e3061650bb02fb8a1c8b6fd0561cf89d2e58))
* **Aethric:** Add Auto Quests settings and toggles ([b6be3cd](https://github.com/HagiaHaya/morphe-patches/commit/b6be3cdede4358fb3f99c7b36de1b602ac8541d8))
* **Aethric:** Add GigaAethric mod patch ([8531ddf](https://github.com/HagiaHaya/morphe-patches/commit/8531ddf8431685ac80fba3ac3f2eac44039ad9dd))
* **Aethric:** Add PairIP bypass patch ([22caec7](https://github.com/HagiaHaya/morphe-patches/commit/22caec79aac7d9d6d3302927745320debc2f9ad5))
* **Aethric:** Add Potion Refill settings and tab ([0a1ece0](https://github.com/HagiaHaya/morphe-patches/commit/0a1ece0f1c443ada33557620e2c2b014f6cca458))
* **Aethric:** Add Quest Kills Only to Auto Battle, fix Auto Gather ([f45807e](https://github.com/HagiaHaya/morphe-patches/commit/f45807efbb8da30951b571b73642732f2b1151ab))
* **Aethric:** Add town and Market bridges for Potion Refill ([8842496](https://github.com/HagiaHaya/morphe-patches/commit/8842496458143b74a131eb70092477b7c16c919e))
* **Aethric:** Astral Tree, Claim Rewards and Auto Class Upgrade ([41bc983](https://github.com/HagiaHaya/morphe-patches/commit/41bc9838d18bd823467f192230230cc44b01f07c))
* **Aethric:** Auto Battle targets the nearest mob, with a distance cap ([f4d2e2e](https://github.com/HagiaHaya/morphe-patches/commit/f4d2e2ead7569df2d73f5b95a060ff306a30a5eb))
* **Aethric:** Auto Equip Best Gear ([41cc273](https://github.com/HagiaHaya/morphe-patches/commit/41cc27397321fca842a9c530c82039b839f00470))
* **Aethric:** Auto Junk marks weak spare gear and sells junk at shops ([c82f1d3](https://github.com/HagiaHaya/morphe-patches/commit/c82f1d340faeb73e500696fec86fec4d419c6621))
* **Aethric:** Auto Quests dismantles items when the story asks ([c140f48](https://github.com/HagiaHaya/morphe-patches/commit/c140f48d5259fc8baa802043dcb27ea0f5a73f15))
* **Aethric:** Auto Quests visits towns, talks to NPCs and accepts quests ([237a4a4](https://github.com/HagiaHaya/morphe-patches/commit/237a4a4f785dca79a8a2e903caf519d336d8c008))
* **Aethric:** Auto Upgrade Daily Budget offers 50M and 100M ([f549d62](https://github.com/HagiaHaya/morphe-patches/commit/f549d6234f32589a59075b92e7c2da917e07738c))
* **Aethric:** Auto Upgrade Paths Per Slot: upgrade up to 3 items per slot at once ([596c8de](https://github.com/HagiaHaya/morphe-patches/commit/596c8dea07f36144c3c7363aed36df583a948e20))
* **Aethric:** Auto Upgrade records steps the Blacksmith refuses ([32c2ddf](https://github.com/HagiaHaya/morphe-patches/commit/32c2ddf493109655d11459c6757e929b3455a2a9))
* **Aethric:** Auto Upgrade uses every whetstone by default (Keep Whetstones 0) ([d5c4716](https://github.com/HagiaHaya/morphe-patches/commit/d5c471614ab3fddcb6773869e502ffeb6c5801ae))
* **Aethric:** Auto Upgrade: choosing actions and dismantling within rules; quality from quality_id ([20df353](https://github.com/HagiaHaya/morphe-patches/commit/20df353d5ba3c4c91f7621e84d91830620c7f160))
* **Aethric:** Auto Upgrade: settings, profile, status line ([be95d4f](https://github.com/HagiaHaya/morphe-patches/commit/be95d4f5fde3432c6794b17dcfdd210996b260de))
* **Aethric:** Auto Upgrade: the check, Blacksmith trips, one path per slot ([762cabe](https://github.com/HagiaHaya/morphe-patches/commit/762cabeecede15943afe2b66b6c378ae23aa48da))
* **Aethric:** Auto World Raid; Potion Refill enters Origin Town reliably ([ef1c45d](https://github.com/HagiaHaya/morphe-patches/commit/ef1c45d9715091a0ff87af604a2207748fae2083))
* **Aethric:** Automatically refill potions at the Origin Town Market ([726d348](https://github.com/HagiaHaya/morphe-patches/commit/726d3488869e88abf14cb4968ba0a921f04814da))
* **Aethric:** Battle Dungeons ([c05e746](https://github.com/HagiaHaya/morphe-patches/commit/c05e746d28d41b8e5053b02e218b37b17c8dc077))
* **Aethric:** Battle Dungeons does Complete dungeons quest tasks on the easiest dungeon ([d2f634b](https://github.com/HagiaHaya/morphe-patches/commit/d2f634b9e1804d0e4d9d02b8a373213311caedb7))
* **Aethric:** Battle Log copy in parts, and only new fights ([c6bb17f](https://github.com/HagiaHaya/morphe-patches/commit/c6bb17f0f1ba4d07b000eee098ce1f2c6e87f8b2))
* **Aethric:** Battle Log for a fight model, and a monster search on Filters ([e9e6201](https://github.com/HagiaHaya/morphe-patches/commit/e9e6201da9a1c7197ac389eb6bb4573fdfa4f5c3))
* **Aethric:** Battle Log records the gear worn and every hit ([96eb66f](https://github.com/HagiaHaya/morphe-patches/commit/96eb66f0df50753b7aff31677c0af453b146ab5b))
* **Aethric:** Best for my tier steps down a tier the hero keeps fleeing in ([eb9934c](https://github.com/HagiaHaya/morphe-patches/commit/eb9934c0f8a35703a333d707fd478ca8c55a4384))
* **Aethric:** Chase and complete quest objectives ([7f31560](https://github.com/HagiaHaya/morphe-patches/commit/7f31560cc0544980b74b60dae8e5d67c241ebace))
* **Aethric:** Collect quest items and tour towns in Auto Quests ([5457e6f](https://github.com/HagiaHaya/morphe-patches/commit/5457e6fd85f6bbb0762372d8793188767f4ae49d))
* **Aethric:** Develop Origin Town ([cd35a36](https://github.com/HagiaHaya/morphe-patches/commit/cd35a3641e4696b9746a82ef31f559c4b08f77b1))
* **Aethric:** Edge Fights, for a test hero to log close fights and losses ([be4310e](https://github.com/HagiaHaya/morphe-patches/commit/be4310e84cdafa02921981a7097a270ea316e6c1))
* **Aethric:** Event Houses ([5fe5b4f](https://github.com/HagiaHaya/morphe-patches/commit/5fe5b4f6c28d8ab33b0c939dde38bac7ab6e804d))
* **Aethric:** Expose quest and town bridges for Auto Quests ([c90b981](https://github.com/HagiaHaya/morphe-patches/commit/c90b981d4f5a7a8d5760a8715c140c35f7b3c336))
* **Aethric:** Guild hunts, Prefer Best Monsters, Recover When Stuck, session stats ([1509506](https://github.com/HagiaHaya/morphe-patches/commit/1509506cfdc66e89110f3f01fdd3a3b3a4346813))
* **Aethric:** Guild Quests; XP Region keeps reaching tier-5 regions ([27e26c7](https://github.com/HagiaHaya/morphe-patches/commit/27e26c7f683f89b58b3978e9003181e4f99466e8))
* **Aethric:** Heal Before Fights ([e0d79b5](https://github.com/HagiaHaya/morphe-patches/commit/e0d79b5ee2850aa106cc2426412743ea15700308))
* **Aethric:** Import complete GigaAethric bundle mods ([5e1decd](https://github.com/HagiaHaya/morphe-patches/commit/5e1decd8d8feca1aae05b2e643a47dce676f658f))
* **Aethric:** Item Finder shows what is stored before a search ([c098372](https://github.com/HagiaHaya/morphe-patches/commit/c09837256c7dc108fbe50a634facbd25f9897a2c))
* **Aethric:** Move Auto Quests to a Quests tab with Teleport, Buy and Tour switches ([f3a5c49](https://github.com/HagiaHaya/morphe-patches/commit/f3a5c49e8781fb2c91f4c8aa68bdf01c974ffd6c))
* **Aethric:** Origin Town Builder ([776b4ff](https://github.com/HagiaHaya/morphe-patches/commit/776b4ff5c7d3fc2e1b84a2776d667d5741693a5b))
* **Aethric:** Parse quest objectives for Auto Quests ([00b2eaf](https://github.com/HagiaHaya/morphe-patches/commit/00b2eaf9a4fe6d4707f6f9cd15ea5e26ffccaa3c))
* **Aethric:** Potion Refill falls back to the nearest known shop ([93d2e9d](https://github.com/HagiaHaya/morphe-patches/commit/93d2e9dc185a61300d4d6d309090ebfea0c23747))
* **Aethric:** Quests tab gets Tour All Towns and an Item Finder ([c87deb1](https://github.com/HagiaHaya/morphe-patches/commit/c87deb197c77c53aab410b81cc0c41d5a955c882))
* **Aethric:** Quick Upgrade at the Blacksmith ([ff53885](https://github.com/HagiaHaya/morphe-patches/commit/ff538858eaffb0d5de716d44def2d6fb59c8bf25))
* **Aethric:** Raid rewards in the Battle Log, raid limits, level-matched monsters, skip Arisen ([dda92a8](https://github.com/HagiaHaya/morphe-patches/commit/dda92a8ddf5b6929335aa10d3a6f27d9262be344))
* **Aethric:** Retrain Win Chance on 17,819 fights; berserk monsters rated right ([1f770b2](https://github.com/HagiaHaya/morphe-patches/commit/1f770b239337a7ee25d4a09630c338423a9d21f0))
* **Aethric:** Retrain Win Chance on 47,798 fights with sign-limited weights ([7492d43](https://github.com/HagiaHaya/morphe-patches/commit/7492d4340ffa532515d60d335d8ab1adbba881ce))
* **Aethric:** Send the Battle Log to your own receiver on the home network ([1d9f01c](https://github.com/HagiaHaya/morphe-patches/commit/1d9f01cbcd77c9071026cc1a6a6e631fcb3729a5))
* **Aethric:** Shop catalog keeps Herbalist recipes and an Item Finder lookup ([70d412c](https://github.com/HagiaHaya/morphe-patches/commit/70d412c7e43773787138ec43559fe48993043c6b))
* **Aethric:** Skip Losing Monsters ([74d1950](https://github.com/HagiaHaya/morphe-patches/commit/74d19509162b1be16294711912af9146178851c6))
* **Aethric:** Target Mobs filter and region hunts for Auto Battle ([0ed7377](https://github.com/HagiaHaya/morphe-patches/commit/0ed73779a654a3b4652eda273a7f3afccc4bfbf0))
* **Aethric:** Teleport to Monsters ([5bd2e12](https://github.com/HagiaHaya/morphe-patches/commit/5bd2e12b949d7e20d0a0e018593210f66d63d1ee))
* **Aethric:** Tour All Towns notes traveling traders near the hero ([a9aa616](https://github.com/HagiaHaya/morphe-patches/commit/a9aa6161887fee81c083871dfad787ae0f00edd6))
* **Aethric:** Tour All Towns reads every town's item shops into the shop catalog ([d7df2c7](https://github.com/HagiaHaya/morphe-patches/commit/d7df2c77a30811a5dc4fbaf118f002f6f59e1bac))
* **Aethric:** Trust Win Chance; engage when the position refresh is refused ([813a63f](https://github.com/HagiaHaya/morphe-patches/commit/813a63f1111617c8d921282aaf54b97a6b24d002))
* **Aethric:** upgrade a spare only if it overtakes the worn item at its planned level while still below it ([5b0db3c](https://github.com/HagiaHaya/morphe-patches/commit/5b0db3c3f4c47649944ce06abe33c8786a18d1e6))
* **Aethric:** Upgrade Planner marks next-tier gains as estimated without fights there ([7dbf436](https://github.com/HagiaHaya/morphe-patches/commit/7dbf43697274888f4afeb15c03259183fbaafa14))
* **Aethric:** Upgrade Planner: next-tier fallback from the mage's tier-8 run (77% won) ([3c763a7](https://github.com/HagiaHaya/morphe-patches/commit/3c763a7ab5685e565aa84046554895844535cb3b))
* **Aethric:** Upgrade Planner: ranked plan ([e8129c7](https://github.com/HagiaHaya/morphe-patches/commit/e8129c7f457d4c6f2a4cad37278328cc7327a685))
* **Aethric:** Upgrade Planner: region stats from the Battle Log ([fb4a595](https://github.com/HagiaHaya/morphe-patches/commit/fb4a59597a768d13bb39978659ed4ffafa8f93c0))
* **Aethric:** Upgrade Planner: running upgrades, upgrade log, next step ([d1b3a2f](https://github.com/HagiaHaya/morphe-patches/commit/d1b3a2f070472afe06e0dce1a1ce7d443d889f80))
* **Aethric:** Upgrade Planner: upgrade paths and candidates ([bebcc71](https://github.com/HagiaHaya/morphe-patches/commit/bebcc71bbfaa7484c63d08685108d9dd2d54764f))
* **Aethric:** Upgrade Planner: Upgrades section and Blacksmith rank ([f83f0f3](https://github.com/HagiaHaya/morphe-patches/commit/f83f0f38045bed70fb1cff898aa4b58126fdcfe3))
* **Aethric:** Upgrade Planner: value of a gear change ([73e7d27](https://github.com/HagiaHaya/morphe-patches/commit/73e7d273ebb9634072f44286c55d7b289e7a5a9c))
* **Aethric:** Use EXP Potions, and Elixirs for mana and in battle ([bab3061](https://github.com/HagiaHaya/morphe-patches/commit/bab3061218a1fe8c828c70d1b7f14b9226f72a94))
* **Aethric:** Win Chance on the battle screen, from a model trained on the Battle Log ([df06763](https://github.com/HagiaHaya/morphe-patches/commit/df06763d77747b89bdbddb2f2d8ace7687514b23))
* **Aethric:** XP Region "One tier up" ([f8b7226](https://github.com/HagiaHaya/morphe-patches/commit/f8b72261f8b8df8d8aaf6913092021ddc7ec7d38))
* **Aethric:** XP Region and fight range for Auto Battle ([8c2cd74](https://github.com/HagiaHaya/morphe-patches/commit/8c2cd740dc1a47e7b239bc205ec9fbe5f10876ec))
* **Aethric:** XP Region Deeper Waves: when everything is cleared, fight 20 levels further down per wave, highest first ([41f4810](https://github.com/HagiaHaya/morphe-patches/commit/41f481046c7740ee20284713274be432caac5f48))
* build standalone quick hacks menu ([ce1575b](https://github.com/HagiaHaya/morphe-patches/commit/ce1575bfd3cfeb130926a3116a684cb7c7be3648))
* **Jakdojade:** Add the Fix map crash patch ([5a532f4](https://github.com/HagiaHaya/morphe-patches/commit/5a532f469f0ee9b5c64eada416133b765619b37a))
* **Pepper:** Sanitize the links of deal descriptions and comments ([e4085b2](https://github.com/HagiaHaya/morphe-patches/commit/e4085b2b5adee1618710dc6e30db84b596ff4e13)), closes [#57](https://github.com/HagiaHaya/morphe-patches/issues/57)
* **Pixel Art:** Add support with Remove ads ([cd8d08d](https://github.com/HagiaHaya/morphe-patches/commit/cd8d08dc5f1eae22ae07bb1d599de0bd2127402a))
* **Pixel Art:** Add the GmsCore support patch ([80353d9](https://github.com/HagiaHaya/morphe-patches/commit/80353d90d17cb2637e624ccc91ab55ae9b88cd2c))
* **Pixel Art:** Add Unlock premium ([952a199](https://github.com/HagiaHaya/morphe-patches/commit/952a1996a317b85c79c3a3d25c43d71183db92d2)), closes [#1](https://github.com/HagiaHaya/morphe-patches/issues/1)

### 🚀 Updated App Support

* **Aethric:** Support version 4.0.12 ([a814bac](https://github.com/HagiaHaya/morphe-patches/commit/a814bacc8be47eaec3ae045c58d77dddc367c667))
* **Happy Color:** Re-derive Unlimited hints signature for 2.24.3 ([0418e01](https://github.com/HagiaHaya/morphe-patches/commit/0418e01d0a814530caad845bf26897f3f00a80e2))
* **Happy Color:** Support version 2.24.3 ([4d37741](https://github.com/HagiaHaya/morphe-patches/commit/4d37741254a8ef2c539df21e2064ccd4b5513308))
* **Jakdojade:** Support version 7.3.12 ([6f72765](https://github.com/HagiaHaya/morphe-patches/commit/6f727658180ced7ee8833a59886a3f7633510680))
* **Pepper:** Support version 8.23.02 ([3d566a1](https://github.com/HagiaHaya/morphe-patches/commit/3d566a1c56f21aacc481647871d309ce30e0003a))
* **Slack:** Support version 26.12.30.0 ([507aa20](https://github.com/HagiaHaya/morphe-patches/commit/507aa20938fce881bcc6c0088f4b89ed53997862))
* **Slack:** Support version 26.12.40.0 ([d3f3bac](https://github.com/HagiaHaya/morphe-patches/commit/d3f3bac44207989ecb53f3b67785cabaf68e5a1f))

## [1.6.0-dev.85](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.84...v1.6.0-dev.85) (2026-12-31)

### 🐛 Bug Fixes

* **Jakdojade:** Remove the Fix map crash patch, which kept the app from using its own map style ([ee5304c](https://github.com/HagiaHaya/morphe-patches/commit/ee5304cb9285e0d41364b88c734cfe988df6116f))

### ✨ New Features

* **Pixel Art:** Add the GmsCore support patch ([80353d9](https://github.com/HagiaHaya/morphe-patches/commit/80353d90d17cb2637e624ccc91ab55ae9b88cd2c))

## [1.6.0-dev.84](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.83...v1.6.0-dev.84) (2026-12-31)

### 🐛 Bug Fixes

* **GmsCore support:** Use Morphe MicroG 8.0, which has a new package name ([085ce89](https://github.com/HagiaHaya/morphe-patches/commit/085ce891ed2e4b14436882920eaac818741bb689))

## [1.6.0-dev.83](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.82...v1.6.0-dev.83) (2026-12-31)

### 🐛 Bug Fixes

* **Aethric:** Win Chance trainer drops no-contact flees whatever they lasted when hits are logged; tier-8 retrain checked, not shipped ([7cce661](https://github.com/HagiaHaya/morphe-patches/commit/7cce6611b66aa51da527464792e59b29152a5261))

## [1.6.0-dev.82](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.81...v1.6.0-dev.82) (2026-12-31)

### ✨ New Features

* **Aethric:** Auto Upgrade Daily Budget offers 50M and 100M ([f549d62](https://github.com/HagiaHaya/morphe-patches/commit/f549d6234f32589a59075b92e7c2da917e07738c))
* **Aethric:** Auto Upgrade Paths Per Slot: upgrade up to 3 items per slot at once ([596c8de](https://github.com/HagiaHaya/morphe-patches/commit/596c8dea07f36144c3c7363aed36df583a948e20))
* **Aethric:** upgrade a spare only if it overtakes the worn item at its planned level while still below it ([5b0db3c](https://github.com/HagiaHaya/morphe-patches/commit/5b0db3c3f4c47649944ce06abe33c8786a18d1e6))

## [1.6.0-dev.81](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.80...v1.6.0-dev.81) (2026-12-31)

### 🐛 Bug Fixes

* **Aethric:** a flee in which nobody hit anybody is not a Skip Losing Monsters result ([e4eb742](https://github.com/HagiaHaya/morphe-patches/commit/e4eb742ee3872f346bc77bf6711019a5289d9d2d))
* **Aethric:** Auto Battle waits instead of starting fights it would flee at once when out of mana and mana potions ([395da1f](https://github.com/HagiaHaya/morphe-patches/commit/395da1f5cfe1d4947fa86135f5d5445a901e6781))

## [1.6.0-dev.80](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.79...v1.6.0-dev.80) (2026-12-31)

### 🐛 Bug Fixes

* **Aethric:** Auto Upgrade shares the material stock across a trip's steps and keeps the worn items' next-step materials ([64c0dac](https://github.com/HagiaHaya/morphe-patches/commit/64c0dacf267de84c52f4a51d1c88e5030bf48ad1))

## [1.6.0-dev.79](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.78...v1.6.0-dev.79) (2026-12-30)

### 🐛 Bug Fixes

* **Aethric:** Auto Upgrade judges swaps on the hero's real fights in town too; 1% margin, one swap per check, 6 h per slot, player refresh ([7cc41cd](https://github.com/HagiaHaya/morphe-patches/commit/7cc41cdc56994ee484dbbb7a17e000cc93ed3cbe))
* **Aethric:** Auto Upgrade starts a due Blacksmith trip once the current fight ends ([67e4730](https://github.com/HagiaHaya/morphe-patches/commit/67e47303a0bbf2df69d98f7b7dd2fe7bba91df84))

## [1.6.0-dev.78](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.77...v1.6.0-dev.78) (2026-12-30)

### 🐛 Bug Fixes

* **Aethric:** Upgrade Planner weighs resistance from all three gear tests (tier-8 weapon test); one spare worn per slot ([a0e404d](https://github.com/HagiaHaya/morphe-patches/commit/a0e404dd8b2cf11d3a1248f8264f63dcc9a4144c))
* **Aethric:** Win Chance trainer drops ghost fights logged with one turn; retrain checked, not shipped ([69b36bd](https://github.com/HagiaHaya/morphe-patches/commit/69b36bda9c95d2609f13fa4764afbb28e5ef4073))

## [1.6.0-dev.77](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.76...v1.6.0-dev.77) (2026-12-30)

### 🐛 Bug Fixes

* **Aethric:** a finished upgrade card is only matched to the step it finished (no bogus log rows, next step stays known) ([851d723](https://github.com/HagiaHaya/morphe-patches/commit/851d7239db252dd1765303b695cb7e0c2e99d228))

## [1.6.0-dev.76](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.75...v1.6.0-dev.76) (2026-12-30)

### 🐛 Bug Fixes

* **Aethric:** Auto Upgrade collects upgrades finishing close together on one trip ([ab5ffe3](https://github.com/HagiaHaya/morphe-patches/commit/ab5ffe3e2e01a8a2610c257f31976adea93f4f69))
* **Aethric:** Log receiver matches rows by time and Battle Log id ([908b963](https://github.com/HagiaHaya/morphe-patches/commit/908b96311e929c12d476d250877276fd891a424b)), closes [1-#5](https://github.com/HagiaHaya/1-/issues/5)
* **Aethric:** XP Region leaves empty regions despite edge steps, goes at most one tier down and waits there; farmed regions never get the day-long empty skip ([bf5be26](https://github.com/HagiaHaya/morphe-patches/commit/bf5be26a1a53c71107b8d5b07db26a98e815189d))

### ✨ New Features

* **Aethric:** XP Region Deeper Waves: when everything is cleared, fight 20 levels further down per wave, highest first ([41f4810](https://github.com/HagiaHaya/morphe-patches/commit/41f481046c7740ee20284713274be432caac5f48))

## [1.6.0-dev.75](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.74...v1.6.0-dev.75) (2026-12-30)

### 🐛 Bug Fixes

* **Aethric:** Auto Upgrade retries a check the game could not answer; wears a spare only if better now and next tier ([9aa1f9b](https://github.com/HagiaHaya/morphe-patches/commit/9aa1f9b338c07b7338a18ad37244d74589dafc89))
* **Aethric:** Auto Upgrade starts nothing else in a slot whose spare is upgrading ([3933be3](https://github.com/HagiaHaya/morphe-patches/commit/3933be39c6fedbf506d884dfa3bfe2f452a36ea6))

### ✨ New Features

* **Aethric:** Auto Upgrade records steps the Blacksmith refuses ([32c2ddf](https://github.com/HagiaHaya/morphe-patches/commit/32c2ddf493109655d11459c6757e929b3455a2a9))
* **Aethric:** Auto Upgrade uses every whetstone by default (Keep Whetstones 0) ([d5c4716](https://github.com/HagiaHaya/morphe-patches/commit/d5c471614ab3fddcb6773869e502ffeb6c5801ae))
* **Aethric:** Auto Upgrade: choosing actions and dismantling within rules; quality from quality_id ([20df353](https://github.com/HagiaHaya/morphe-patches/commit/20df353d5ba3c4c91f7621e84d91830620c7f160))
* **Aethric:** Auto Upgrade: settings, profile, status line ([be95d4f](https://github.com/HagiaHaya/morphe-patches/commit/be95d4f5fde3432c6794b17dcfdd210996b260de))
* **Aethric:** Auto Upgrade: the check, Blacksmith trips, one path per slot ([762cabe](https://github.com/HagiaHaya/morphe-patches/commit/762cabeecede15943afe2b66b6c378ae23aa48da))

## [1.6.0-dev.74](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.73...v1.6.0-dev.74) (2026-12-30)

### 🐛 Bug Fixes

* **Aethric:** Upgrade Planner keeps the worn item's row in every slot ([668e5ff](https://github.com/HagiaHaya/morphe-patches/commit/668e5ff5bb84ea7b3fff6faa1c4208298ef76670))
* **Aethric:** Upgrade Planner: HP lost per fight grows with fight length ([0ee87e8](https://github.com/HagiaHaya/morphe-patches/commit/0ee87e85c8790e265bd2748124343e08e12a9eea))

### ✨ New Features

* **Aethric:** Upgrade Planner marks next-tier gains as estimated without fights there ([7dbf436](https://github.com/HagiaHaya/morphe-patches/commit/7dbf43697274888f4afeb15c03259183fbaafa14))
* **Aethric:** Upgrade Planner: next-tier fallback from the mage's tier-8 run (77% won) ([3c763a7](https://github.com/HagiaHaya/morphe-patches/commit/3c763a7ab5685e565aa84046554895844535cb3b))
* **Aethric:** Upgrade Planner: ranked plan ([e8129c7](https://github.com/HagiaHaya/morphe-patches/commit/e8129c7f457d4c6f2a4cad37278328cc7327a685))
* **Aethric:** Upgrade Planner: region stats from the Battle Log ([fb4a595](https://github.com/HagiaHaya/morphe-patches/commit/fb4a59597a768d13bb39978659ed4ffafa8f93c0))
* **Aethric:** Upgrade Planner: running upgrades, upgrade log, next step ([d1b3a2f](https://github.com/HagiaHaya/morphe-patches/commit/d1b3a2f070472afe06e0dce1a1ce7d443d889f80))
* **Aethric:** Upgrade Planner: upgrade paths and candidates ([bebcc71](https://github.com/HagiaHaya/morphe-patches/commit/bebcc71bbfaa7484c63d08685108d9dd2d54764f))
* **Aethric:** Upgrade Planner: Upgrades section and Blacksmith rank ([f83f0f3](https://github.com/HagiaHaya/morphe-patches/commit/f83f0f38045bed70fb1cff898aa4b58126fdcfe3))
* **Aethric:** Upgrade Planner: value of a gear change ([73e7d27](https://github.com/HagiaHaya/morphe-patches/commit/73e7d273ebb9634072f44286c55d7b289e7a5a9c))

## [1.6.0-dev.73](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.72...v1.6.0-dev.73) (2026-12-28)

### 🐛 Bug Fixes

* **Aethric:** Regions the hero was just in are never marked unreachable ([74d78e6](https://github.com/HagiaHaya/morphe-patches/commit/74d78e69cc41880765e8e8fbb8f2388cd5769f6f)), closes [#134](https://github.com/HagiaHaya/morphe-patches/issues/134)

### ✨ New Features

* **Aethric:** Retrain Win Chance on 47,798 fights with sign-limited weights ([7492d43](https://github.com/HagiaHaya/morphe-patches/commit/7492d4340ffa532515d60d335d8ab1adbba881ce))

## [1.6.0-dev.72](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.71...v1.6.0-dev.72) (2026-12-26)

### ✨ New Features

* **Aethric:** Send the Battle Log to your own receiver on the home network ([1d9f01c](https://github.com/HagiaHaya/morphe-patches/commit/1d9f01cbcd77c9071026cc1a6a6e631fcb3729a5))

## [1.6.0-dev.71](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.70...v1.6.0-dev.71) (2026-12-26)

### 🐛 Bug Fixes

* **Aethric:** Edge Fights rates monsters for a healed hero ([6473a78](https://github.com/HagiaHaya/morphe-patches/commit/6473a78f8a9ca7fb541ad313cd84e9a5b24d7281))
* **Aethric:** Edge Fights rates monsters with the hero's current mana ([e53552f](https://github.com/HagiaHaya/morphe-patches/commit/e53552f8f4728acb9f4c93d42998e6de84ac666b))
* **Aethric:** XP Region skips regions the hero cannot reach; Edge Fights band 35-85% ([a0baeab](https://github.com/HagiaHaya/morphe-patches/commit/a0baeaba57ff4aafe0c2c7bd3082225c6d68a0e8))

### ✨ New Features

* **Aethric:** Retrain Win Chance on 17,819 fights; berserk monsters rated right ([1f770b2](https://github.com/HagiaHaya/morphe-patches/commit/1f770b239337a7ee25d4a09630c338423a9d21f0))

## [1.6.0-dev.70](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.69...v1.6.0-dev.70) (2026-12-26)

### ✨ New Features

* **Aethric:** XP Region "One tier up" ([f8b7226](https://github.com/HagiaHaya/morphe-patches/commit/f8b72261f8b8df8d8aaf6913092021ddc7ec7d38))

## [1.6.0-dev.69](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.68...v1.6.0-dev.69) (2026-12-26)

### ✨ New Features

* **Aethric:** Edge Fights, for a test hero to log close fights and losses ([be4310e](https://github.com/HagiaHaya/morphe-patches/commit/be4310e84cdafa02921981a7097a270ea316e6c1))

## [1.6.0-dev.68](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.67...v1.6.0-dev.68) (2026-12-26)

### ✨ New Features

* **Aethric:** Battle Log records the gear worn and every hit ([96eb66f](https://github.com/HagiaHaya/morphe-patches/commit/96eb66f0df50753b7aff31677c0af453b146ab5b))

## [1.6.0-dev.67](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.66...v1.6.0-dev.67) (2026-12-26)

### 🐛 Bug Fixes

* **Aethric:** Auto Battle keeps finding monsters ([a4420a0](https://github.com/HagiaHaya/morphe-patches/commit/a4420a0e357effc6a69fb2695490252f3fc313bb))

## [1.6.0-dev.66](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.65...v1.6.0-dev.66) (2026-12-26)

### 🐛 Bug Fixes

* **Aethric:** Remember empty XP regions; a session refresh no longer ends the fight on screen ([329308c](https://github.com/HagiaHaya/morphe-patches/commit/329308c95f1a909ed951a82be7aed3811b08b9a7))

## [1.6.0-dev.65](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.64...v1.6.0-dev.65) (2026-12-26)

### 🐛 Bug Fixes

* **Aethric:** Record fights as they open; retrain Win Chance with the player's mage ([23a0679](https://github.com/HagiaHaya/morphe-patches/commit/23a067932234537eba013ea5f2735ba8ee2d5164))

## [1.6.0-dev.64](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.63...v1.6.0-dev.64) (2026-12-25)

### ✨ New Features

* **Aethric:** Battle Log copy in parts, and only new fights ([c6bb17f](https://github.com/HagiaHaya/morphe-patches/commit/c6bb17f0f1ba4d07b000eee098ce1f2c6e87f8b2))

## [1.6.0-dev.63](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.62...v1.6.0-dev.63) (2026-12-25)

### ✨ New Features

* **Aethric:** Trust Win Chance; engage when the position refresh is refused ([813a63f](https://github.com/HagiaHaya/morphe-patches/commit/813a63f1111617c8d921282aaf54b97a6b24d002))

## [1.6.0-dev.62](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.61...v1.6.0-dev.62) (2026-12-25)

### 🐛 Bug Fixes

* **Aethric:** Dungeon fights share one battle id: per-foe fight memory and log rows ([55d859b](https://github.com/HagiaHaya/morphe-patches/commit/55d859b12d95b1c1844dfd458b9aafed3203ceec))

## [1.6.0-dev.61](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.60...v1.6.0-dev.61) (2026-12-25)

### 🐛 Bug Fixes

* **Aethric:** Return after a defeat; fights left unplayed after an old battle closed ([80c4357](https://github.com/HagiaHaya/morphe-patches/commit/80c4357b7b24cdd1bdd98a4e34d3b6bc9c8db9ba))

## [1.6.0-dev.60](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.59...v1.6.0-dev.60) (2026-12-25)

### ✨ New Features

* **Aethric:** Win Chance on the battle screen, from a model trained on the Battle Log ([df06763](https://github.com/HagiaHaya/morphe-patches/commit/df06763d77747b89bdbddb2f2d8ace7687514b23))

## [1.6.0-dev.59](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.58...v1.6.0-dev.59) (2026-12-25)

### 🐛 Bug Fixes

* **Aethric:** Quick fights counted as flees ([e48f732](https://github.com/HagiaHaya/morphe-patches/commit/e48f73242ead6a17f3e5ade2645a490f8f47d016))

## [1.6.0-dev.58](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.57...v1.6.0-dev.58) (2026-12-25)

### ✨ New Features

* **Aethric:** Teleport to Monsters ([5bd2e12](https://github.com/HagiaHaya/morphe-patches/commit/5bd2e12b949d7e20d0a0e018593210f66d63d1ee))

## [1.6.0-dev.57](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.56...v1.6.0-dev.57) (2026-12-25)

### 🐛 Bug Fixes

* **Aethric:** Fourth play test: dungeon floor breaks, easy runs, guild hunt tiers ([de7b19e](https://github.com/HagiaHaya/morphe-patches/commit/de7b19eb4caa2860c76981da4e6070200a3424f6))

## [1.6.0-dev.56](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.55...v1.6.0-dev.56) (2026-12-25)

### ✨ New Features

* **Aethric:** Raid rewards in the Battle Log, raid limits, level-matched monsters, skip Arisen ([dda92a8](https://github.com/HagiaHaya/morphe-patches/commit/dda92a8ddf5b6929335aa10d3a6f27d9262be344))

## [1.6.0-dev.55](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.54...v1.6.0-dev.55) (2026-12-25)

### ✨ New Features

* **Aethric:** Heal Before Fights ([e0d79b5](https://github.com/HagiaHaya/morphe-patches/commit/e0d79b5ee2850aa106cc2426412743ea15700308))

## [1.6.0-dev.54](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.53...v1.6.0-dev.54) (2026-12-25)

### ✨ New Features

* **Aethric:** Battle Log for a fight model, and a monster search on Filters ([e9e6201](https://github.com/HagiaHaya/morphe-patches/commit/e9e6201da9a1c7197ac389eb6bb4573fdfa4f5c3))

## [1.6.0-dev.53](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.52...v1.6.0-dev.53) (2026-12-25)

### 🐛 Bug Fixes

* **Aethric:** In-Battle Potions skips potions that cannot help ([9c7ed81](https://github.com/HagiaHaya/morphe-patches/commit/9c7ed81a5100562dfd7382540187466026ca8d58))

### ✨ New Features

* **Aethric:** Battle Dungeons does Complete dungeons quest tasks on the easiest dungeon ([d2f634b](https://github.com/HagiaHaya/morphe-patches/commit/d2f634b9e1804d0e4d9d02b8a373213311caedb7))

## [1.6.0-dev.52](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.51...v1.6.0-dev.52) (2026-12-25)

### 🐛 Bug Fixes

* **Aethric:** Third play test: Origin Town upgrade order, guild hunt focus, manual moves ([9ffe543](https://github.com/HagiaHaya/morphe-patches/commit/9ffe543e23d077841ba197ac8b4322e27a416c4e))

## [1.6.0-dev.51](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.50...v1.6.0-dev.51) (2026-12-25)

### 🐛 Bug Fixes

* **Aethric:** Potion Refill tries a refused buy once more ([889d187](https://github.com/HagiaHaya/morphe-patches/commit/889d187952f6ea24400845f2e64731fd7109a9de))

### ✨ New Features

* **Aethric:** Battle Dungeons ([c05e746](https://github.com/HagiaHaya/morphe-patches/commit/c05e746d28d41b8e5053b02e218b37b17c8dc077))

## [1.6.0-dev.50](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.49...v1.6.0-dev.50) (2026-12-25)

### 🐛 Bug Fixes

* **Aethric:** Auto Quests no longer keeps the hero from fighting ([d101cc2](https://github.com/HagiaHaya/morphe-patches/commit/d101cc2ce39ae7d57265a2035d3276140d7d2c26))
* **Aethric:** Claim Rewards opens event loot bags full ([9f29a92](https://github.com/HagiaHaya/morphe-patches/commit/9f29a92d47c36cb4ebb518f91ba26b9961c4f0c0))

### ✨ New Features

* **Aethric:** Event Houses ([5fe5b4f](https://github.com/HagiaHaya/morphe-patches/commit/5fe5b4f6c28d8ab33b0c939dde38bac7ab6e804d))

## [1.6.0-dev.49](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.48...v1.6.0-dev.49) (2026-12-25)

### ✨ New Features

* **Aethric:** Auto Quests dismantles items when the story asks ([c140f48](https://github.com/HagiaHaya/morphe-patches/commit/c140f48d5259fc8baa802043dcb27ea0f5a73f15))
* **Aethric:** Develop Origin Town ([cd35a36](https://github.com/HagiaHaya/morphe-patches/commit/cd35a3641e4696b9746a82ef31f559c4b08f77b1))

## [1.6.0-dev.48](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.47...v1.6.0-dev.48) (2026-12-25)

### 🐛 Bug Fixes

* **Aethric:** Skip Losing Monsters ignores world raid and arena fights ([72fac4b](https://github.com/HagiaHaya/morphe-patches/commit/72fac4ba11583b671c0bb1f03f979a1ec69c02f4))

## [1.6.0-dev.47](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.46...v1.6.0-dev.47) (2026-12-25)

### 🐛 Bug Fixes

* **Aethric:** Auto Heal, Auto Continue and session stats fixes from a play test ([2f296af](https://github.com/HagiaHaya/morphe-patches/commit/2f296afe75df6a95ceee01fc7255a7529f8a073d))
* **Aethric:** Stop sending the hero and session id to a third-party server ([93c7224](https://github.com/HagiaHaya/morphe-patches/commit/93c7224e807de5fe63d5d1b1d74e70bb2d171124))

### ✨ New Features

* **Aethric:** Skip Losing Monsters ([74d1950](https://github.com/HagiaHaya/morphe-patches/commit/74d19509162b1be16294711912af9146178851c6))
* **Aethric:** Use EXP Potions, and Elixirs for mana and in battle ([bab3061](https://github.com/HagiaHaya/morphe-patches/commit/bab3061218a1fe8c828c70d1b7f14b9226f72a94))

## [1.6.0-dev.46](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.45...v1.6.0-dev.46) (2026-12-25)

### 🐛 Bug Fixes

* **Aethric:** Auto Rematch holds Hold to Battle in the Arena of Blades ([4f433d4](https://github.com/HagiaHaya/morphe-patches/commit/4f433d437241ee2aee85102bc5575dce8f9ba62d))

## [1.6.0-dev.45](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.44...v1.6.0-dev.45) (2026-12-24)

### 🐛 Bug Fixes

* **Aethric:** Claim Rewards collects satisfied goals ([4b2a2fb](https://github.com/HagiaHaya/morphe-patches/commit/4b2a2fbd2f38bf90c57113ad6bd45e12c01b0b67))

## [1.6.0-dev.44](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.43...v1.6.0-dev.44) (2026-12-24)

### 🐛 Bug Fixes

* **Aethric:** Daily upkeep survives a request that never answers ([bde6529](https://github.com/HagiaHaya/morphe-patches/commit/bde65294ccf7ae248aa178ea6c67a167480e340d))

## [1.6.0-dev.43](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.42...v1.6.0-dev.43) (2026-12-24)

### ✨ New Features

* **Aethric:** Guild hunts, Prefer Best Monsters, Recover When Stuck, session stats ([1509506](https://github.com/HagiaHaya/morphe-patches/commit/1509506cfdc66e89110f3f01fdd3a3b3a4346813))

## [1.6.0-dev.42](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.41...v1.6.0-dev.42) (2026-12-24)

### ✨ New Features

* **Aethric:** Guild Quests; XP Region keeps reaching tier-5 regions ([27e26c7](https://github.com/HagiaHaya/morphe-patches/commit/27e26c7f683f89b58b3978e9003181e4f99466e8))

## [1.6.0-dev.41](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.40...v1.6.0-dev.41) (2026-12-24)

### ✨ New Features

* **Aethric:** Auto World Raid; Potion Refill enters Origin Town reliably ([ef1c45d](https://github.com/HagiaHaya/morphe-patches/commit/ef1c45d9715091a0ff87af604a2207748fae2083))

## [1.6.0-dev.40](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.39...v1.6.0-dev.40) (2026-12-24)

### ✨ New Features

* **Aethric:** Origin Town Builder ([776b4ff](https://github.com/HagiaHaya/morphe-patches/commit/776b4ff5c7d3fc2e1b84a2776d667d5741693a5b))

## [1.6.0-dev.39](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.38...v1.6.0-dev.39) (2026-12-24)

### ✨ New Features

* **Aethric:** Astral Tree, Claim Rewards and Auto Class Upgrade ([41bc983](https://github.com/HagiaHaya/morphe-patches/commit/41bc9838d18bd823467f192230230cc44b01f07c))

## [1.6.0-dev.38](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.37...v1.6.0-dev.38) (2026-12-24)

### ✨ New Features

* **Aethric:** Auto Junk marks weak spare gear and sells junk at shops ([c82f1d3](https://github.com/HagiaHaya/morphe-patches/commit/c82f1d340faeb73e500696fec86fec4d419c6621))

## [1.6.0-dev.37](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.36...v1.6.0-dev.37) (2026-12-24)

### 🐛 Bug Fixes

* **Aethric:** Save every Quick Hacks setting across restarts ([690a833](https://github.com/HagiaHaya/morphe-patches/commit/690a833593ffd1239a5b959d2c4823a29c4818aa))

## [1.6.0-dev.36](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.35...v1.6.0-dev.36) (2026-12-24)

### 🐛 Bug Fixes

* **Aethric:** Best for my tier leaves a region with no monsters ([7c46b53](https://github.com/HagiaHaya/morphe-patches/commit/7c46b5347a906e0c5940676cb5a4fac66ec88ef8))

## [1.6.0-dev.35](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.34...v1.6.0-dev.35) (2026-12-24)

### 🐛 Bug Fixes

* **Aethric:** Auto Continue closes game cards; Battle Action is saved ([7c7f009](https://github.com/HagiaHaya/morphe-patches/commit/7c7f009446885c643f78bcadb7ffe2364f52fa90))

## [1.6.0-dev.34](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.33...v1.6.0-dev.34) (2026-12-24)

### 🚀 Updated App Support

* **Jakdojade:** Support version 7.3.12 ([6f72765](https://github.com/HagiaHaya/morphe-patches/commit/6f727658180ced7ee8833a59886a3f7633510680))

## [1.6.0-dev.33](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.32...v1.6.0-dev.33) (2026-12-23)

### ✨ New Features

* **Aethric:** Best for my tier steps down a tier the hero keeps fleeing in ([eb9934c](https://github.com/HagiaHaya/morphe-patches/commit/eb9934c0f8a35703a333d707fd478ca8c55a4384))

## [1.6.0-dev.32](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.31...v1.6.0-dev.32) (2026-12-23)

### 🐛 Bug Fixes

* **Aethric:** XP Region walks when teleports are undone ([3dc1193](https://github.com/HagiaHaya/morphe-patches/commit/3dc119344bc12e1000ed96dc9ba05b33cfc4d19b))

## [1.6.0-dev.31](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.30...v1.6.0-dev.31) (2026-12-23)

### ✨ New Features

* **Aethric:** Quick Upgrade at the Blacksmith ([ff53885](https://github.com/HagiaHaya/morphe-patches/commit/ff538858eaffb0d5de716d44def2d6fb59c8bf25))

## [1.6.0-dev.30](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.29...v1.6.0-dev.30) (2026-12-23)

### 🐛 Bug Fixes

* **Aethric:** XP Region retries an ignored teleport and waits in towns ([7b58ee8](https://github.com/HagiaHaya/morphe-patches/commit/7b58ee8548f59d9c43c549acd01a3823857a7500))

## [1.6.0-dev.29](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.28...v1.6.0-dev.29) (2026-12-23)

### ✨ New Features

* **Aethric:** Potion Refill falls back to the nearest known shop ([93d2e9d](https://github.com/HagiaHaya/morphe-patches/commit/93d2e9dc185a61300d4d6d309090ebfea0c23747))

## [1.6.0-dev.28](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.27...v1.6.0-dev.28) (2026-12-23)

### ✨ New Features

* **Aethric:** XP Region and fight range for Auto Battle ([8c2cd74](https://github.com/HagiaHaya/morphe-patches/commit/8c2cd740dc1a47e7b239bc205ec9fbe5f10876ec))

## [1.6.0-dev.27](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.26...v1.6.0-dev.27) (2026-12-23)

### ✨ New Features

* **Aethric:** Auto Equip Best Gear ([41cc273](https://github.com/HagiaHaya/morphe-patches/commit/41cc27397321fca842a9c530c82039b839f00470))

## [1.6.0-dev.26](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.25...v1.6.0-dev.26) (2026-12-23)

### ✨ New Features

* **Aethric:** Item Finder shows what is stored before a search ([c098372](https://github.com/HagiaHaya/morphe-patches/commit/c09837256c7dc108fbe50a634facbd25f9897a2c))
* **Aethric:** Target Mobs filter and region hunts for Auto Battle ([0ed7377](https://github.com/HagiaHaya/morphe-patches/commit/0ed73779a654a3b4652eda273a7f3afccc4bfbf0))

## [1.6.0-dev.25](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.24...v1.6.0-dev.25) (2026-12-23)

### 🐛 Bug Fixes

* **Aethric:** Auto Fisher only fights fishing battles ([54ca573](https://github.com/HagiaHaya/morphe-patches/commit/54ca57310060b082ae54621bf10fdaa5ab21fbeb))
* **Aethric:** Town tour review fixes ([5276703](https://github.com/HagiaHaya/morphe-patches/commit/527670316c9e4034e2c2da417835c06137943293))

### ✨ New Features

* **Aethric:** Quests tab gets Tour All Towns and an Item Finder ([c87deb1](https://github.com/HagiaHaya/morphe-patches/commit/c87deb197c77c53aab410b81cc0c41d5a955c882))
* **Aethric:** Shop catalog keeps Herbalist recipes and an Item Finder lookup ([70d412c](https://github.com/HagiaHaya/morphe-patches/commit/70d412c7e43773787138ec43559fe48993043c6b))
* **Aethric:** Tour All Towns notes traveling traders near the hero ([a9aa616](https://github.com/HagiaHaya/morphe-patches/commit/a9aa6161887fee81c083871dfad787ae0f00edd6))
* **Aethric:** Tour All Towns reads every town's item shops into the shop catalog ([d7df2c7](https://github.com/HagiaHaya/morphe-patches/commit/d7df2c77a30811a5dc4fbaf118f002f6f59e1bac))

## [1.6.0-dev.24](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.23...v1.6.0-dev.24) (2026-12-23)

### 🚀 Updated App Support

* **Aethric:** Support version 4.0.12 ([a814bac](https://github.com/HagiaHaya/morphe-patches/commit/a814bacc8be47eaec3ae045c58d77dddc367c667))

## [1.6.0-dev.23](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.22...v1.6.0-dev.23) (2026-12-23)

### 🚀 Updated App Support

* **Pepper:** Support version 8.23.02 ([3d566a1](https://github.com/HagiaHaya/morphe-patches/commit/3d566a1c56f21aacc481647871d309ce30e0003a))

## [1.6.0-dev.22](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.21...v1.6.0-dev.22) (2026-12-23)

### 🐛 Bug Fixes

* **Aethric:** Take quests from Adventurer's Guild halls in Auto Quests ([fdb5bf9](https://github.com/HagiaHaya/morphe-patches/commit/fdb5bf9b47837f6911bc6a5f3be87f381fac8a3f))
* **Aethric:** Take traveler quests in Auto Quests ([3522fc4](https://github.com/HagiaHaya/morphe-patches/commit/3522fc408b8f56b45e793293bacfaf1bb4cd5159))

### 🚀 Updated App Support

* **Slack:** Support version 26.12.40.0 ([d3f3bac](https://github.com/HagiaHaya/morphe-patches/commit/d3f3bac44207989ecb53f3b67785cabaf68e5a1f))

## [1.6.0-dev.21](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.20...v1.6.0-dev.21) (2026-12-22)

### 🐛 Bug Fixes

* **Aethric:** Always take quests from NPCs met outside towns ([56c18c5](https://github.com/HagiaHaya/morphe-patches/commit/56c18c52f29de0c4a57ee0db48754fecea9912f0))

## [1.6.0-dev.20](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.19...v1.6.0-dev.20) (2026-12-22)

### 🐛 Bug Fixes

* **Aethric:** Harden Auto Quests buying, item hunts and walks ([aeca141](https://github.com/HagiaHaya/morphe-patches/commit/aeca1410ada94280d071bf50ccac1bf1b01f02a2))
* **Aethric:** Keep map bridge teleports and walks out of water ([7a3176f](https://github.com/HagiaHaya/morphe-patches/commit/7a3176fa6d8571b4bafb502dde163c6701279dbc))
* **Aethric:** Take NPC quests on the world map and in towns in Auto Quests ([4484a4f](https://github.com/HagiaHaya/morphe-patches/commit/4484a4fdb5b4038519334641f7e9582231798559))
* **Aethric:** Walk instead of teleporting when Auto Quests Teleport is off ([65edb08](https://github.com/HagiaHaya/morphe-patches/commit/65edb087addee7bced71f169498e68fb87c3a144))

### ✨ New Features

* **Aethric:** Collect quest items and tour towns in Auto Quests ([5457e6f](https://github.com/HagiaHaya/morphe-patches/commit/5457e6fd85f6bbb0762372d8793188767f4ae49d))
* **Aethric:** Move Auto Quests to a Quests tab with Teleport, Buy and Tour switches ([f3a5c49](https://github.com/HagiaHaya/morphe-patches/commit/f3a5c49e8781fb2c91f4c8aa68bdf01c974ffd6c))

## [1.6.0-dev.19](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.18...v1.6.0-dev.19) (2026-12-22)

### 🐛 Bug Fixes

* **Aethric:** Walk through quest regions in Auto Quests ([41c2ed6](https://github.com/HagiaHaya/morphe-patches/commit/41c2ed6ba756046e3eab1ebe895f192c6ea58c70))

## [1.6.0-dev.18](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.17...v1.6.0-dev.18) (2026-12-22)

### 🐛 Bug Fixes

* **Aethric:** Fix Potion Refill shop lookup and Auto Quests targets ([88cccd2](https://github.com/HagiaHaya/morphe-patches/commit/88cccd2161a23fc9208c35e6cf851cbe5982e4fc))

## [1.6.0-dev.17](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.16...v1.6.0-dev.17) (2026-12-21)

### 🐛 Bug Fixes

* **Aethric:** Harden Auto Quests state machine ([078d2f4](https://github.com/HagiaHaya/morphe-patches/commit/078d2f4d2d3b6e04ad9de5002ae59d2e9feb4b0f))
* **Aethric:** Restore quest timer merge guards ([b3433fd](https://github.com/HagiaHaya/morphe-patches/commit/b3433fd4bfd55629f76dce71304c6aced4bf47f8))

### ✨ New Features

* **Aethric:** Add Auto Quests settings and toggles ([b6be3cd](https://github.com/HagiaHaya/morphe-patches/commit/b6be3cdede4358fb3f99c7b36de1b602ac8541d8))
* **Aethric:** Auto Quests visits towns, talks to NPCs and accepts quests ([237a4a4](https://github.com/HagiaHaya/morphe-patches/commit/237a4a4f785dca79a8a2e903caf519d336d8c008))
* **Aethric:** Chase and complete quest objectives ([7f31560](https://github.com/HagiaHaya/morphe-patches/commit/7f31560cc0544980b74b60dae8e5d67c241ebace))
* **Aethric:** Expose quest and town bridges for Auto Quests ([c90b981](https://github.com/HagiaHaya/morphe-patches/commit/c90b981d4f5a7a8d5760a8715c140c35f7b3c336))
* **Aethric:** Parse quest objectives for Auto Quests ([00b2eaf](https://github.com/HagiaHaya/morphe-patches/commit/00b2eaf9a4fe6d4707f6f9cd15ea5e26ffccaa3c))

## [1.6.0-dev.16](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.15...v1.6.0-dev.16) (2026-12-21)

### ✨ New Features

* **Aethric:** Add Potion Refill settings and tab ([0a1ece0](https://github.com/HagiaHaya/morphe-patches/commit/0a1ece0f1c443ada33557620e2c2b014f6cca458))
* **Aethric:** Add town and Market bridges for Potion Refill ([8842496](https://github.com/HagiaHaya/morphe-patches/commit/8842496458143b74a131eb70092477b7c16c919e))
* **Aethric:** Automatically refill potions at the Origin Town Market ([726d348](https://github.com/HagiaHaya/morphe-patches/commit/726d3488869e88abf14cb4968ba0a921f04814da))

## [1.6.0-dev.15](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.14...v1.6.0-dev.15) (2026-12-21)

### ✨ New Features

* **Aethric:** Add Auto Fisher automation ([fcd8e30](https://github.com/HagiaHaya/morphe-patches/commit/fcd8e3061650bb02fb8a1c8b6fd0561cf89d2e58))

## [1.6.0-dev.14](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.13...v1.6.0-dev.14) (2026-12-21)

### 🐛 Bug Fixes

* **Aethric:** Improve auto battle timing, healing and quest targeting ([3f3b688](https://github.com/HagiaHaya/morphe-patches/commit/3f3b688475df1ed1ea2396aa120a8e54136b1229))

## [1.6.0-dev.13](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.12...v1.6.0-dev.13) (2026-12-20)

### 🐛 Bug Fixes

* **Aethric:** Auto Battle always fights packs; fix Interaction Range and Teleport pictures ([fb882b9](https://github.com/HagiaHaya/morphe-patches/commit/fb882b9cb8e9b9b74d6cd95b0fc6a79918764fd3))
* **Aethric:** Auto Battle never starts a fight ([c2ea6f8](https://github.com/HagiaHaya/morphe-patches/commit/c2ea6f8d8dc0f6b41f2ba547fe3281ed20ab47a4))
* **Aethric:** Auto Battle stalls in fights and never finishes them ([08a4903](https://github.com/HagiaHaya/morphe-patches/commit/08a4903434ea2a6967544ee6f1ddd067f966b60e))
* **Aethric:** Tapping the map starts fights with unseen mobs ([896d6a7](https://github.com/HagiaHaya/morphe-patches/commit/896d6a7c543fd64c940936252ce3532e285e2986)), closes [#giga-right-bar](https://github.com/HagiaHaya/morphe-patches/issues/giga-right-bar)

### ✨ New Features

* **Aethric:** Add Quest Kills Only to Auto Battle, fix Auto Gather ([f45807e](https://github.com/HagiaHaya/morphe-patches/commit/f45807efbb8da30951b571b73642732f2b1151ab))

## [1.6.0-dev.12](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.11...v1.6.0-dev.12) (2026-12-19)

### ✨ New Features

* **Aethric:** Auto Battle targets the nearest mob, with a distance cap ([f4d2e2e](https://github.com/HagiaHaya/morphe-patches/commit/f4d2e2ead7569df2d73f5b95a060ff306a30a5eb))

## [1.6.0-dev.11](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.10...v1.6.0-dev.11) (2026-12-19)

### 🐛 Bug Fixes

* **Aethric:** Auto Battle engages mobs directly instead of tapping markers ([61352b6](https://github.com/HagiaHaya/morphe-patches/commit/61352b690ea59ffbc73f99de9e6636f3155753dd))

## [1.6.0-dev.10](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.9...v1.6.0-dev.10) (2026-12-19)

### 🐛 Bug Fixes

* **Aethric:** Auto Battle never travels to the tapped mob ([c96766c](https://github.com/HagiaHaya/morphe-patches/commit/c96766c3ee5954e6a9acb9951b16ec10d235f4d5))
* **Aethric:** Auto Continue doesn't dismiss the battle result screen ([cb125fb](https://github.com/HagiaHaya/morphe-patches/commit/cb125fb7f37b1e2506ef1f9807928368989b9c3e))

## [1.6.0-dev.9](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.8...v1.6.0-dev.9) (2026-12-19)

### 🐛 Bug Fixes

* **Aethric:** Auto Battle never starts a fight ([b3f1cf2](https://github.com/HagiaHaya/morphe-patches/commit/b3f1cf20007b584a7ba7d4aacc9b0237c7c381bc))
* **Aethric:** Auto Heal never finds its HUD component ([9823dd3](https://github.com/HagiaHaya/morphe-patches/commit/9823dd32b310e0aa8f672e25efbc76f52619a6d8))
* **Aethric:** Teleport and Auto Walk never find the game scene ([85a7a92](https://github.com/HagiaHaya/morphe-patches/commit/85a7a92fcd747cae5912a39b54903141f1b5a44c))

## [1.6.0-dev.8](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.7...v1.6.0-dev.8) (2026-12-19)

### ✨ New Features

* build standalone quick hacks menu ([ce1575b](https://github.com/HagiaHaya/morphe-patches/commit/ce1575bfd3cfeb130926a3116a684cb7c7be3648))

## [1.6.0-dev.7](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.6...v1.6.0-dev.7) (2026-12-19)

### 🐛 Bug Fixes

* **Aethric:** Restore PairIP strings and methods in bypass ([29f8e84](https://github.com/HagiaHaya/morphe-patches/commit/29f8e847b810d871cdb217bb8b21949e528e4623))

### ✨ New Features

* **Aethric:** Add PairIP bypass patch ([22caec7](https://github.com/HagiaHaya/morphe-patches/commit/22caec79aac7d9d6d3302927745320debc2f9ad5))

## [1.6.0-dev.6](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.5...v1.6.0-dev.6) (2026-12-19)

### ✨ New Features

* **Aethric:** Add GigaAethric mod patch ([8531ddf](https://github.com/HagiaHaya/morphe-patches/commit/8531ddf8431685ac80fba3ac3f2eac44039ad9dd))
* **Aethric:** Import complete GigaAethric bundle mods ([5e1decd](https://github.com/HagiaHaya/morphe-patches/commit/5e1decd8d8feca1aae05b2e643a47dce676f658f))

## [1.6.0-dev.5](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.4...v1.6.0-dev.5) (2026-12-19)

### ✨ New Features

* **Pixel Art:** Add support with Remove ads ([cd8d08d](https://github.com/HagiaHaya/morphe-patches/commit/cd8d08dc5f1eae22ae07bb1d599de0bd2127402a))
* **Pixel Art:** Add Unlock premium ([952a199](https://github.com/HagiaHaya/morphe-patches/commit/952a1996a317b85c79c3a3d25c43d71183db92d2)), closes [#1](https://github.com/HagiaHaya/morphe-patches/issues/1)

## [1.6.0-dev.4](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.3...v1.6.0-dev.4) (2026-12-19)

### ✨ New Features

* **Pepper:** Sanitize the links of deal descriptions and comments ([e4085b2](https://github.com/HagiaHaya/morphe-patches/commit/e4085b2b5adee1618710dc6e30db84b596ff4e13)), closes [#57](https://github.com/HagiaHaya/morphe-patches/issues/57)

## [1.6.0-dev.3](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.2...v1.6.0-dev.3) (2026-12-14)

### 🚀 Updated App Support

* **Slack:** Support version 26.12.30.0 ([507aa20](https://github.com/HagiaHaya/morphe-patches/commit/507aa20938fce881bcc6c0088f4b89ed53997862))

## [1.6.0-dev.2](https://github.com/HagiaHaya/morphe-patches/compare/v1.6.0-dev.1...v1.6.0-dev.2) (2026-12-13)

### 🐛 Bug Fixes

* **Jakdojade:** Also skip setMapType in the Fix map crash patch ([94a018f](https://github.com/HagiaHaya/morphe-patches/commit/94a018f8cea02efdd06541838b1743dc1159b84d))

## [1.6.0-dev.1](https://github.com/HagiaHaya/morphe-patches/compare/v1.5.2-dev.1...v1.6.0-dev.1) (2026-12-13)

### ✨ New Features

* **Jakdojade:** Add the Fix map crash patch ([5a532f4](https://github.com/HagiaHaya/morphe-patches/commit/5a532f469f0ee9b5c64eada416133b765619b37a))

## [1.5.2-dev.1](https://github.com/HagiaHaya/morphe-patches/compare/v1.5.1...v1.5.2-dev.1) (2026-12-13)

### 🚀 Updated App Support

* **Happy Color:** Re-derive Unlimited hints signature for 2.24.3 ([0418e01](https://github.com/HagiaHaya/morphe-patches/commit/0418e01d0a814530caad845bf26897f3f00a80e2))
* **Happy Color:** Support version 2.24.3 ([4d37741](https://github.com/HagiaHaya/morphe-patches/commit/4d37741254a8ef2c539df21e2064ccd4b5513308))

## [1.5.1](https://github.com/HagiaHaya/morphe-patches/compare/v1.5.0...v1.5.1) (2026-12-10)

### 🚀 Updated App Support

* **Happy Color:** Re-derive Unlimited hints signature for 2.24.2 ([1daed9b](https://github.com/HagiaHaya/morphe-patches/commit/1daed9b663e454657a35135c59b4c554170383cc)), closes [#0x20](https://github.com/HagiaHaya/morphe-patches/issues/0x20)
* **Happy Color:** Support version 2.24.2 ([e54fb34](https://github.com/HagiaHaya/morphe-patches/commit/e54fb34700656d36dfc803b6796d9447fdc1be89))
* **Jakdojade:** Support version 7.3.11 ([1310f7b](https://github.com/HagiaHaya/morphe-patches/commit/1310f7b06c28840b7b81c75a838df320b55b92c6))
* **Slack:** Support version 26.12.20.0 ([b218384](https://github.com/HagiaHaya/morphe-patches/commit/b218384e7eb47316e987c5eb9a8be1445a74c880))

## [1.5.1-dev.1](https://github.com/HagiaHaya/morphe-patches/compare/v1.5.0...v1.5.1-dev.1) (2026-12-10)

### 🚀 Updated App Support

* **Happy Color:** Re-derive Unlimited hints signature for 2.24.2 ([1daed9b](https://github.com/HagiaHaya/morphe-patches/commit/1daed9b663e454657a35135c59b4c554170383cc)), closes [#0x20](https://github.com/HagiaHaya/morphe-patches/issues/0x20)
* **Happy Color:** Support version 2.24.2 ([e54fb34](https://github.com/HagiaHaya/morphe-patches/commit/e54fb34700656d36dfc803b6796d9447fdc1be89))
* **Jakdojade:** Support version 7.3.11 ([1310f7b](https://github.com/HagiaHaya/morphe-patches/commit/1310f7b06c28840b7b81c75a838df320b55b92c6))
* **Slack:** Support version 26.12.20.0 ([b218384](https://github.com/HagiaHaya/morphe-patches/commit/b218384e7eb47316e987c5eb9a8be1445a74c880))

## [1.5.0-dev.24](https://github.com/HagiaHaya/morphe-patches/compare/v1.5.0-dev.23...v1.5.0-dev.24) (2026-12-10)

### 🚀 Updated App Support

* **Happy Color:** Re-derive Unlimited hints signature for 2.24.2 ([1daed9b](https://github.com/HagiaHaya/morphe-patches/commit/1daed9b663e454657a35135c59b4c554170383cc)), closes [#0x20](https://github.com/HagiaHaya/morphe-patches/issues/0x20)
* **Happy Color:** Support version 2.24.2 ([e54fb34](https://github.com/HagiaHaya/morphe-patches/commit/e54fb34700656d36dfc803b6796d9447fdc1be89))

## [1.5.0-dev.23](https://github.com/HagiaHaya/morphe-patches/compare/v1.5.0-dev.22...v1.5.0-dev.23) (2026-12-09)

### 🚀 Updated App Support

* **Slack:** Support version 26.12.20.0 ([b218384](https://github.com/HagiaHaya/morphe-patches/commit/b218384e7eb47316e987c5eb9a8be1445a74c880))

## [1.5.0-dev.22](https://github.com/HagiaHaya/morphe-patches/compare/v1.5.0-dev.21...v1.5.0-dev.22) (2026-12-09)

### 🚀 Updated App Support

* **Jakdojade:** Support version 7.3.11 ([1310f7b](https://github.com/HagiaHaya/morphe-patches/commit/1310f7b06c28840b7b81c75a838df320b55b92c6))

## [1.5.0](https://github.com/HagiaHaya/morphe-patches/compare/v1.4.0...v1.5.0) (2026-12-04)

### 🐛 Bug Fixes

* Get the notifications of apps with `GmsCore support` without opening a patched app ([26c3c5d](https://github.com/HagiaHaya/morphe-patches/commit/26c3c5db91c0b4d68eaede5ae55f8e939dde47ca))
* **GmsCore support:** Find the location through MicroG-RE ([9323990](https://github.com/HagiaHaya/morphe-patches/commit/9323990ce25d0df5d3aa5d738520e95e88f62fb4))
* **GmsCore support:** Keep notifications coming after updating the patches ([a72f4e4](https://github.com/HagiaHaya/morphe-patches/commit/a72f4e4440691d72376f5c52e6cd7ed099212b71))
* **GmsCore support:** Spoof the Firebase certificate also when it is sent over gRPC ([ffda72f](https://github.com/HagiaHaya/morphe-patches/commit/ffda72f996f8e13bb276d6c0c2bbffcd5edc7dec))
* **Jakdojade - GmsCore support:** Ask to let MicroG-RE access the location ([e28e00b](https://github.com/HagiaHaya/morphe-patches/commit/e28e00b1dd46237b3c6e4978879204366276ea9c))
* **Jakdojade:** Sign in with Google on Android 14 and newer ([fa8c7da](https://github.com/HagiaHaya/morphe-patches/commit/fa8c7da2895f2b89b570702a7901cc3655928000))
* **Pepper - GmsCore support:** Show notifications when Pepper registered for them through Google Play services ([3ffcce4](https://github.com/HagiaHaya/morphe-patches/commit/3ffcce4245d90f1ea3c6e0af6f0f6f90de2653a9)), closes [#18](https://github.com/HagiaHaya/morphe-patches/issues/18)
* **Pepper:** Do not check for price errors while the alerts are off ([f789334](https://github.com/HagiaHaya/morphe-patches/commit/f7893348b953367d3044d11dc3e1f4a63b861905))
* **Pepper:** Do not poll for Flamedeers while the hunt is off ([e0fd3f2](https://github.com/HagiaHaya/morphe-patches/commit/e0fd3f2d3a99f6418a3e4d8e19fe7a572d12ab76))
* **Pepper:** Keep a seasonal app icon after its sales event ([e3f9369](https://github.com/HagiaHaya/morphe-patches/commit/e3f9369846ae2ace857435e176a0e6190b187d6a))
* **Slack - GmsCore support:** Show notifications when Slack registered for them through Google Play services ([9556e6a](https://github.com/HagiaHaya/morphe-patches/commit/9556e6a7756c4064badc0300fcee21b31a1a8782))
* **Slack - Hide history limit banner:** Fix the code that hides the banner failing to compile ([99b24bd](https://github.com/HagiaHaya/morphe-patches/commit/99b24bda49d852bad6dc6249ebb565d79103ee52))
* **Slack - Message logger:** Log edits and deletions without crashing ([777a853](https://github.com/HagiaHaya/morphe-patches/commit/777a8536f4f8a6c454bbeb35d8c35f1d468d199b))
* **Slack - Standard Markdown:** Format italic and strikethrough text without crashing ([89f308f](https://github.com/HagiaHaya/morphe-patches/commit/89f308f31afc207145ac3995bb8a9c4e1a13b7fe))
* **Slack:** Do nothing in Message logger and Keep message history while they are off ([d2a03ea](https://github.com/HagiaHaya/morphe-patches/commit/d2a03eacf1e4f3cd065febfa688a955ced0527c0))
* **Slack:** Open Preferences without crashing ([0904c6e](https://github.com/HagiaHaya/morphe-patches/commit/0904c6edfd1021a72ea233dbe5c4e4ebc72ddf73))
* **Slack:** Open the patch settings without crashing ([04172c1](https://github.com/HagiaHaya/morphe-patches/commit/04172c1ccd555b0ea85ed978523982730da16c44))
* **Slack:** Pass the member to Nicknames instead of a boolean ([7ad33ff](https://github.com/HagiaHaya/morphe-patches/commit/7ad33ff4c8f0a8e590b04d4ad5a2385dbd71d1fd))
* **Slack:** Show archived messages next to a message Slack opens at ([596dbdd](https://github.com/HagiaHaya/morphe-patches/commit/596dbdd71d63505027801e984bcf459d3708618c))
* **Wykop.pl - GmsCore support:** Get notifications, which Google refused to the patched app ([d567ff9](https://github.com/HagiaHaya/morphe-patches/commit/d567ff908f2c77d5275cc17abbcfda32f62248f4))

### ✨ New Features

* Ask to let MicroG-RE run in the background in apps with `GmsCore support`, so notifications arrive ([42d21b1](https://github.com/HagiaHaya/morphe-patches/commit/42d21b16844604097e2d09d6be72bc01882ff842))
* **Happy Color - GmsCore support:** Sign in with Google through MicroG-RE ([8a22281](https://github.com/HagiaHaya/morphe-patches/commit/8a22281911e90ca66ef86a86f08ae947584bd5be))
* **Happy Color - Remove ads:** Stop banner, interstitial and app-open ads from loading ([89e7f4e](https://github.com/HagiaHaya/morphe-patches/commit/89e7f4e9096e4783a978d5319484e51594ec4ba1))
* **Happy Color - Unlimited hints:** Use hints without lowering the hint balance ([87010f5](https://github.com/HagiaHaya/morphe-patches/commit/87010f50cb53894499942259ba1345db64b2ffcc))
* **Jakdojade - GmsCore support:** Support MicroG-RE for sign-in and notifications ([a96138a](https://github.com/HagiaHaya/morphe-patches/commit/a96138a379b440149a71fc6887529935e525e0a1))
* **Jakdojade - Mini-game shortcut:** Add launcher shortcut ([a9c35ae](https://github.com/HagiaHaya/morphe-patches/commit/a9c35ae5e9ad2ad5596b73a8248162675036b0cb))
* **Jakdojade - Unlock premium:** Unlock premium without a subscription ([0f09718](https://github.com/HagiaHaya/morphe-patches/commit/0f097185f26ef3b1f4b351e0e40d211300200743))
* **Jakdojade:** Add the Block tracking patch ([ddc95bb](https://github.com/HagiaHaya/morphe-patches/commit/ddc95bb3552af7f69adfae0a0c47b7e6aa43b569))
* **Jakdojade:** Add the Location from Google Play services patch ([e1d3239](https://github.com/HagiaHaya/morphe-patches/commit/e1d3239aae5de9a6b39e6730937bbea6b1e881fa))
* **Jakdojade:** Add the Skip consent form patch ([effddb3](https://github.com/HagiaHaya/morphe-patches/commit/effddb3832b7677221c2328c76ba5c49a3268620))
* **Pepper - Add deals to calendar:** Add the start or the end of a deal to the calendar ([f115f2a](https://github.com/HagiaHaya/morphe-patches/commit/f115f2a53960f16f30878f00a90ea4ce412a42df))
* **Pepper - Block tracking:** Stop the analytics of Pepper and of third-party SDKs ([058f3d5](https://github.com/HagiaHaya/morphe-patches/commit/058f3d57311e10da30eb49047135d3bceeff6bf8))
* **Pepper - Catch Flamedeer:** Get a notification for a Flamedeer of the Flamedeer hunt, or catch it at once ([4a09758](https://github.com/HagiaHaya/morphe-patches/commit/4a09758cc1773d7feb8e917b78679bf63a0510be))
* **Pepper - Catch Flamedeer:** Look for Flamedeers in the background and open the collection from the settings ([142df69](https://github.com/HagiaHaya/morphe-patches/commit/142df694e56119bc0b68b1cec1e63a6489b26686))
* **Pepper - Enable debug menu:** Show the hidden debug menu of the developers of Pepper ([c8491c9](https://github.com/HagiaHaya/morphe-patches/commit/c8491c9deec26d90619dcd275641275d4a3b8ee1))
* **Pepper - Filter comments:** Hide comments that contain chosen words ([84dba47](https://github.com/HagiaHaya/morphe-patches/commit/84dba474b905bd92513ef87a96fc9f1628e47d87))
* **Pepper - Filter deals:** Hide deals by keyword, store, member, category, price or temperature ([c2031b8](https://github.com/HagiaHaya/morphe-patches/commit/c2031b8d5807489727ebf0657ce7b3948d3689d6))
* **Pepper - Price error alerts:** Get a notification for new deals with a big discount ([2a43efd](https://github.com/HagiaHaya/morphe-patches/commit/2a43efd7ba0c702ed59fdcc3ef1ea7a5c8b58c5b))
* **Pepper - Search comments:** Search the comments of a deal from its menu ([da1cae9](https://github.com/HagiaHaya/morphe-patches/commit/da1cae926186181256d60f5dee8ec18cf7e510d3))
* **Pepper - Show price with shipping:** Show the total price next to the shipping costs ([decc7a9](https://github.com/HagiaHaya/morphe-patches/commit/decc7a9dff794c635a09e60a1dfef65838027ec8))
* **Pepper:** Add `Hide deal vote prompt` patch ([b38e2e2](https://github.com/HagiaHaya/morphe-patches/commit/b38e2e20535c3073c9b2850d400cd1c5aad9e724))
* **Pepper:** Add `Spoof contributor level` patch ([3fb3add](https://github.com/HagiaHaya/morphe-patches/commit/3fb3add54cd53aabd1220783d5708ca5b2457ec0))
* **Pepper:** Add `Unlock custom app icons` patch ([a37047c](https://github.com/HagiaHaya/morphe-patches/commit/a37047c73c005c173b3d8b1037afb4f3cb66f00d))
* **Pepper:** Add experimental support for the other apps built from the code of Pepper ([f84c399](https://github.com/HagiaHaya/morphe-patches/commit/f84c399f182981dc7abba4ff6ce6b2a2310b47c5))
* **Pepper:** Add settings of the patches ([1043a52](https://github.com/HagiaHaya/morphe-patches/commit/1043a52e85eaa0cd39d6d5a7166e6f48dd9bcb44))
* **Pepper:** Ask to restart Pepper after turning a patch on or off in the settings ([f80b128](https://github.com/HagiaHaya/morphe-patches/commit/f80b12820cd7939fe00244feccdfb79802d28a9e))
* **Slack - Anonymize file names:** Upload files under random names ([4c4decb](https://github.com/HagiaHaya/morphe-patches/commit/4c4decb080b694465d605005092fc9a7a5ecd96a))
* **Slack - Block telemetry:** Block usage tracking, traces and crash reports ([3e83f57](https://github.com/HagiaHaya/morphe-patches/commit/3e83f573bdaceb4ef7a6a7d54c4ca0250a9bdc07))
* **Slack - Feature flags:** Turn the feature flags of Slack on or off ([187b177](https://github.com/HagiaHaya/morphe-patches/commit/187b17763752917af597aa105d01242b1766f211))
* **Slack - Message logger:** Keep the messages others delete and earlier versions of edits ([dd42389](https://github.com/HagiaHaya/morphe-patches/commit/dd423892b2cf8be09994decfb4ca7ca9c3256abd))
* **Slack - Nicknames:** Give members nicknames that only you see ([c733091](https://github.com/HagiaHaya/morphe-patches/commit/c733091c55b399d06643a57498721f6e963a9bce))
* **Slack - Sanitize links:** Remove tracking parameters from the links you send ([6784998](https://github.com/HagiaHaya/morphe-patches/commit/678499803d75cb250b2c23593cb52d124ec6187b))
* **Slack - Silent typing:** Don't show others that you are typing ([e7006c6](https://github.com/HagiaHaya/morphe-patches/commit/e7006c65062563cb53f1bc201f31c6c7ed76e9ba))
* **Slack - Standard Markdown:** Format standard Markdown as you type ([6d203a9](https://github.com/HagiaHaya/morphe-patches/commit/6d203a98d69ce81d2e525a58d934ec1b14c9d83d))
* **Slack:** Add `Fix Google sign-in` patch ([9545a73](https://github.com/HagiaHaya/morphe-patches/commit/9545a732fe232a949625525c88533638e1463015))
* **Slack:** Add `GmsCore support` patch ([d40b09b](https://github.com/HagiaHaya/morphe-patches/commit/d40b09bc950da75a7bdc787cac6b58402736d769))
* **Slack:** Add `Hide history limit banner` patch ([fe07e7c](https://github.com/HagiaHaya/morphe-patches/commit/fe07e7cd9595124077e4338911044716794626e4))
* **Slack:** Add `Keep message history` patch ([35b0fab](https://github.com/HagiaHaya/morphe-patches/commit/35b0fab899839ad13d5012387542725b9b3e797e))
* **Slack:** Add search of archived messages ([cdaf7ff](https://github.com/HagiaHaya/morphe-patches/commit/cdaf7ff3b151be96b441816839377a5feb2a4457))
* **Slack:** Add settings of the patches ([57abe9d](https://github.com/HagiaHaya/morphe-patches/commit/57abe9d17fb6329c8427c594b2cab23d5726cc94))
* **Slack:** Ask to restart Slack after turning a patch on or off in the settings ([ed4de7b](https://github.com/HagiaHaya/morphe-patches/commit/ed4de7b51f2fddf5c29d22c67161053a5a077d18))

### 🚀 Updated App Support

* **Pepper:** Support version 8.22.05 ([1913546](https://github.com/HagiaHaya/morphe-patches/commit/191354610648fe396fc4588d422e79cc7b523436))
* **Slack:** Support version 26.12.10.0 ([d06ba2b](https://github.com/HagiaHaya/morphe-patches/commit/d06ba2beac45a0540773c3d1a1ef6f49d44b5baa))

## [1.5.0-dev.21](https://github.com/HagiaHaya/morphe-patches/compare/v1.5.0-dev.20...v1.5.0-dev.21) (2026-12-04)

### 🚀 Updated App Support

* **Slack:** Support version 26.12.10.0 ([d06ba2b](https://github.com/HagiaHaya/morphe-patches/commit/d06ba2beac45a0540773c3d1a1ef6f49d44b5baa))

## [1.5.0-dev.20](https://github.com/HagiaHaya/morphe-patches/compare/v1.5.0-dev.19...v1.5.0-dev.20) (2026-11-29)

### ✨ New Features

* **Jakdojade:** Add the Location from Google Play services patch ([e1d3239](https://github.com/HagiaHaya/morphe-patches/commit/e1d3239aae5de9a6b39e6730937bbea6b1e881fa))

## [1.5.0-dev.19](https://github.com/HagiaHaya/morphe-patches/compare/v1.5.0-dev.18...v1.5.0-dev.19) (2026-11-29)

### ✨ New Features

* **Jakdojade:** Add the Skip consent form patch ([effddb3](https://github.com/HagiaHaya/morphe-patches/commit/effddb3832b7677221c2328c76ba5c49a3268620))

## [1.5.0-dev.18](https://github.com/HagiaHaya/morphe-patches/compare/v1.5.0-dev.17...v1.5.0-dev.18) (2026-11-29)

### 🐛 Bug Fixes

* **Pepper:** Keep a seasonal app icon after its sales event ([e3f9369](https://github.com/HagiaHaya/morphe-patches/commit/e3f9369846ae2ace857435e176a0e6190b187d6a))
* **Slack:** Open the patch settings without crashing ([04172c1](https://github.com/HagiaHaya/morphe-patches/commit/04172c1ccd555b0ea85ed978523982730da16c44))

## [1.5.0-dev.17](https://github.com/HagiaHaya/morphe-patches/compare/v1.5.0-dev.16...v1.5.0-dev.17) (2026-11-29)

### 🐛 Bug Fixes

* **Slack:** Pass the member to Nicknames instead of a boolean ([7ad33ff](https://github.com/HagiaHaya/morphe-patches/commit/7ad33ff4c8f0a8e590b04d4ad5a2385dbd71d1fd))

### ✨ New Features

* **Jakdojade:** Add the Block tracking patch ([ddc95bb](https://github.com/HagiaHaya/morphe-patches/commit/ddc95bb3552af7f69adfae0a0c47b7e6aa43b569))

## [1.5.0-dev.16](https://github.com/HagiaHaya/morphe-patches/compare/v1.5.0-dev.15...v1.5.0-dev.16) (2026-11-29)

### 🐛 Bug Fixes

* **Jakdojade:** Sign in with Google on Android 14 and newer ([fa8c7da](https://github.com/HagiaHaya/morphe-patches/commit/fa8c7da2895f2b89b570702a7901cc3655928000))

### ✨ New Features

* **Pepper:** Add experimental support for the other apps built from the code of Pepper ([f84c399](https://github.com/HagiaHaya/morphe-patches/commit/f84c399f182981dc7abba4ff6ce6b2a2310b47c5))

## [1.5.0-dev.15](https://github.com/HagiaHaya/morphe-patches/compare/v1.5.0-dev.14...v1.5.0-dev.15) (2026-11-28)

### 🐛 Bug Fixes

* **GmsCore support:** Keep notifications coming after updating the patches ([a72f4e4](https://github.com/HagiaHaya/morphe-patches/commit/a72f4e4440691d72376f5c52e6cd7ed099212b71))
* **Pepper:** Do not check for price errors while the alerts are off ([f789334](https://github.com/HagiaHaya/morphe-patches/commit/f7893348b953367d3044d11dc3e1f4a63b861905))
* **Pepper:** Do not poll for Flamedeers while the hunt is off ([e0fd3f2](https://github.com/HagiaHaya/morphe-patches/commit/e0fd3f2d3a99f6418a3e4d8e19fe7a572d12ab76))
* **Slack:** Do nothing in Message logger and Keep message history while they are off ([d2a03ea](https://github.com/HagiaHaya/morphe-patches/commit/d2a03eacf1e4f3cd065febfa688a955ced0527c0))

## [1.5.0-dev.14](https://github.com/HagiaHaya/morphe-patches/compare/v1.5.0-dev.13...v1.5.0-dev.14) (2026-11-26)

### 🐛 Bug Fixes

* **GmsCore support:** Find the location through MicroG-RE ([9323990](https://github.com/HagiaHaya/morphe-patches/commit/9323990ce25d0df5d3aa5d738520e95e88f62fb4))
* **Jakdojade - GmsCore support:** Ask to let MicroG-RE access the location ([e28e00b](https://github.com/HagiaHaya/morphe-patches/commit/e28e00b1dd46237b3c6e4978879204366276ea9c))

## [1.5.0-dev.13](https://github.com/HagiaHaya/morphe-patches/compare/v1.5.0-dev.12...v1.5.0-dev.13) (2026-11-25)

### 🐛 Bug Fixes

* **GmsCore support:** Spoof the Firebase certificate also when it is sent over gRPC ([ffda72f](https://github.com/HagiaHaya/morphe-patches/commit/ffda72f996f8e13bb276d6c0c2bbffcd5edc7dec))

### ✨ New Features

* **Jakdojade - GmsCore support:** Support MicroG-RE for sign-in and notifications ([a96138a](https://github.com/HagiaHaya/morphe-patches/commit/a96138a379b440149a71fc6887529935e525e0a1))
* **Jakdojade - Mini-game shortcut:** Add launcher shortcut ([a9c35ae](https://github.com/HagiaHaya/morphe-patches/commit/a9c35ae5e9ad2ad5596b73a8248162675036b0cb))
* **Jakdojade - Unlock premium:** Unlock premium without a subscription ([0f09718](https://github.com/HagiaHaya/morphe-patches/commit/0f097185f26ef3b1f4b351e0e40d211300200743))

## [1.5.0-dev.12](https://github.com/HagiaHaya/morphe-patches/compare/v1.5.0-dev.11...v1.5.0-dev.12) (2026-11-25)

### 🐛 Bug Fixes

* **Slack - Message logger:** Log edits and deletions without crashing ([777a853](https://github.com/HagiaHaya/morphe-patches/commit/777a8536f4f8a6c454bbeb35d8c35f1d468d199b))
* **Slack - Standard Markdown:** Format italic and strikethrough text without crashing ([89f308f](https://github.com/HagiaHaya/morphe-patches/commit/89f308f31afc207145ac3995bb8a9c4e1a13b7fe))
* **Slack:** Open Preferences without crashing ([0904c6e](https://github.com/HagiaHaya/morphe-patches/commit/0904c6edfd1021a72ea233dbe5c4e4ebc72ddf73))

## [1.5.0-dev.11](https://github.com/HagiaHaya/morphe-patches/compare/v1.5.0-dev.10...v1.5.0-dev.11) (2026-11-25)

### 🐛 Bug Fixes

* Get the notifications of apps with `GmsCore support` without opening a patched app ([26c3c5d](https://github.com/HagiaHaya/morphe-patches/commit/26c3c5db91c0b4d68eaede5ae55f8e939dde47ca))

### 🚀 Updated App Support

* **Pepper:** Support version 8.22.05 ([1913546](https://github.com/HagiaHaya/morphe-patches/commit/191354610648fe396fc4588d422e79cc7b523436))
* **Slack:** Support version 26.11.40.0 ([f3c8f6c](https://github.com/HagiaHaya/morphe-patches/commit/f3c8f6c65670d91721224973d466b8ab5661d039))

## [1.5.0-dev.10](https://github.com/HagiaHaya/morphe-patches/compare/v1.5.0-dev.9...v1.5.0-dev.10) (2026-11-03)

### ✨ New Features

* **Happy Color - GmsCore support:** Sign in with Google through MicroG-RE ([8a22281](https://github.com/HagiaHaya/morphe-patches/commit/8a22281911e90ca66ef86a86f08ae947584bd5be))

## [1.5.0-dev.9](https://github.com/HagiaHaya/morphe-patches/compare/v1.5.0-dev.8...v1.5.0-dev.9) (2026-11-03)

### ✨ New Features

* **Happy Color - Remove ads:** Stop banner, interstitial and app-open ads from loading ([89e7f4e](https://github.com/HagiaHaya/morphe-patches/commit/89e7f4e9096e4783a978d5319484e51594ec4ba1))
* **Happy Color - Unlimited hints:** Use hints without lowering the hint balance ([87010f5](https://github.com/HagiaHaya/morphe-patches/commit/87010f50cb53894499942259ba1345db64b2ffcc))

## [1.5.0-dev.8](https://github.com/HagiaHaya/morphe-patches/compare/v1.5.0-dev.7...v1.5.0-dev.8) (2026-10-26)

### 🐛 Bug Fixes

* **Pepper - GmsCore support:** Show notifications when Pepper registered for them through Google Play services ([3ffcce4](https://github.com/HagiaHaya/morphe-patches/commit/3ffcce4245d90f1ea3c6e0af6f0f6f90de2653a9)), closes [#18](https://github.com/HagiaHaya/morphe-patches/issues/18)
* **Wykop.pl - GmsCore support:** Get notifications, which Google refused to the patched app ([d567ff9](https://github.com/HagiaHaya/morphe-patches/commit/d567ff908f2c77d5275cc17abbcfda32f62248f4))

### ✨ New Features

* Ask to let MicroG-RE run in the background in apps with `GmsCore support`, so notifications arrive ([42d21b1](https://github.com/HagiaHaya/morphe-patches/commit/42d21b16844604097e2d09d6be72bc01882ff842))
* **Pepper:** Ask to restart Pepper after turning a patch on or off in the settings ([f80b128](https://github.com/HagiaHaya/morphe-patches/commit/f80b12820cd7939fe00244feccdfb79802d28a9e))
* **Slack:** Ask to restart Slack after turning a patch on or off in the settings ([ed4de7b](https://github.com/HagiaHaya/morphe-patches/commit/ed4de7b51f2fddf5c29d22c67161053a5a077d18))

## [1.5.0-dev.7](https://github.com/HagiaHaya/morphe-patches/compare/v1.5.0-dev.6...v1.5.0-dev.7) (2026-10-26)

### ✨ New Features

* **Pepper - Add deals to calendar:** Add the start or the end of a deal to the calendar ([f115f2a](https://github.com/HagiaHaya/morphe-patches/commit/f115f2a53960f16f30878f00a90ea4ce412a42df))
* **Pepper - Block tracking:** Stop the analytics of Pepper and of third-party SDKs ([058f3d5](https://github.com/HagiaHaya/morphe-patches/commit/058f3d57311e10da30eb49047135d3bceeff6bf8))
* **Pepper - Filter comments:** Hide comments that contain chosen words ([84dba47](https://github.com/HagiaHaya/morphe-patches/commit/84dba474b905bd92513ef87a96fc9f1628e47d87))
* **Pepper - Filter deals:** Hide deals by keyword, store, member, category, price or temperature ([c2031b8](https://github.com/HagiaHaya/morphe-patches/commit/c2031b8d5807489727ebf0657ce7b3948d3689d6))
* **Pepper - Price error alerts:** Get a notification for new deals with a big discount ([2a43efd](https://github.com/HagiaHaya/morphe-patches/commit/2a43efd7ba0c702ed59fdcc3ef1ea7a5c8b58c5b))
* **Pepper - Search comments:** Search the comments of a deal from its menu ([da1cae9](https://github.com/HagiaHaya/morphe-patches/commit/da1cae926186181256d60f5dee8ec18cf7e510d3))
* **Pepper - Show price with shipping:** Show the total price next to the shipping costs ([decc7a9](https://github.com/HagiaHaya/morphe-patches/commit/decc7a9dff794c635a09e60a1dfef65838027ec8))

## [1.5.0-dev.6](https://github.com/HagiaHaya/morphe-patches/compare/v1.5.0-dev.5...v1.5.0-dev.6) (2026-10-25)

### ✨ New Features

* **Pepper - Catch Flamedeer:** Get a notification for a Flamedeer of the Flamedeer hunt, or catch it at once ([4a09758](https://github.com/HagiaHaya/morphe-patches/commit/4a09758cc1773d7feb8e917b78679bf63a0510be))
* **Pepper - Catch Flamedeer:** Look for Flamedeers in the background and open the collection from the settings ([142df69](https://github.com/HagiaHaya/morphe-patches/commit/142df694e56119bc0b68b1cec1e63a6489b26686))
* **Pepper - Enable debug menu:** Show the hidden debug menu of the developers of Pepper ([c8491c9](https://github.com/HagiaHaya/morphe-patches/commit/c8491c9deec26d90619dcd275641275d4a3b8ee1))

## [1.5.0-dev.5](https://github.com/HagiaHaya/morphe-patches/compare/v1.5.0-dev.4...v1.5.0-dev.5) (2026-10-23)

### 🐛 Bug Fixes

* **Slack - GmsCore support:** Show notifications when Slack registered for them through Google Play services ([9556e6a](https://github.com/HagiaHaya/morphe-patches/commit/9556e6a7756c4064badc0300fcee21b31a1a8782))

## [1.5.0-dev.4](https://github.com/HagiaHaya/morphe-patches/compare/v1.5.0-dev.3...v1.5.0-dev.4) (2026-10-23)

### 🐛 Bug Fixes

* **Slack - Hide history limit banner:** Fix the code that hides the banner failing to compile ([99b24bd](https://github.com/HagiaHaya/morphe-patches/commit/99b24bda49d852bad6dc6249ebb565d79103ee52))

### ✨ New Features

* **Slack - Anonymize file names:** Upload files under random names ([4c4decb](https://github.com/HagiaHaya/morphe-patches/commit/4c4decb080b694465d605005092fc9a7a5ecd96a))
* **Slack - Block telemetry:** Block usage tracking, traces and crash reports ([3e83f57](https://github.com/HagiaHaya/morphe-patches/commit/3e83f573bdaceb4ef7a6a7d54c4ca0250a9bdc07))
* **Slack - Feature flags:** Turn the feature flags of Slack on or off ([187b177](https://github.com/HagiaHaya/morphe-patches/commit/187b17763752917af597aa105d01242b1766f211))
* **Slack - Message logger:** Keep the messages others delete and earlier versions of edits ([dd42389](https://github.com/HagiaHaya/morphe-patches/commit/dd423892b2cf8be09994decfb4ca7ca9c3256abd))
* **Slack - Nicknames:** Give members nicknames that only you see ([c733091](https://github.com/HagiaHaya/morphe-patches/commit/c733091c55b399d06643a57498721f6e963a9bce))
* **Slack - Sanitize links:** Remove tracking parameters from the links you send ([6784998](https://github.com/HagiaHaya/morphe-patches/commit/678499803d75cb250b2c23593cb52d124ec6187b))
* **Slack - Silent typing:** Don't show others that you are typing ([e7006c6](https://github.com/HagiaHaya/morphe-patches/commit/e7006c65062563cb53f1bc201f31c6c7ed76e9ba))
* **Slack - Standard Markdown:** Format standard Markdown as you type ([6d203a9](https://github.com/HagiaHaya/morphe-patches/commit/6d203a98d69ce81d2e525a58d934ec1b14c9d83d))
* **Slack:** Add settings of the patches ([57abe9d](https://github.com/HagiaHaya/morphe-patches/commit/57abe9d17fb6329c8427c594b2cab23d5726cc94))

## [1.5.0-dev.3](https://github.com/HagiaHaya/morphe-patches/compare/v1.5.0-dev.2...v1.5.0-dev.3) (2026-10-22)

### 🐛 Bug Fixes

* **Slack:** Show archived messages next to a message Slack opens at ([596dbdd](https://github.com/HagiaHaya/morphe-patches/commit/596dbdd71d63505027801e984bcf459d3708618c))

### ✨ New Features

* **Slack:** Add `Fix Google sign-in` patch ([9545a73](https://github.com/HagiaHaya/morphe-patches/commit/9545a732fe232a949625525c88533638e1463015))
* **Slack:** Add `GmsCore support` patch ([d40b09b](https://github.com/HagiaHaya/morphe-patches/commit/d40b09bc950da75a7bdc787cac6b58402736d769))
* **Slack:** Add `Hide history limit banner` patch ([fe07e7c](https://github.com/HagiaHaya/morphe-patches/commit/fe07e7cd9595124077e4338911044716794626e4))
* **Slack:** Add `Keep message history` patch ([35b0fab](https://github.com/HagiaHaya/morphe-patches/commit/35b0fab899839ad13d5012387542725b9b3e797e))
* **Slack:** Add search of archived messages ([cdaf7ff](https://github.com/HagiaHaya/morphe-patches/commit/cdaf7ff3b151be96b441816839377a5feb2a4457))

## [1.5.0-dev.2](https://github.com/HagiaHaya/morphe-patches/compare/v1.5.0-dev.1...v1.5.0-dev.2) (2026-10-22)

### ✨ New Features

* **Pepper:** Add settings of the patches ([1043a52](https://github.com/HagiaHaya/morphe-patches/commit/1043a52e85eaa0cd39d6d5a7166e6f48dd9bcb44))

## [1.5.0-dev.1](https://github.com/HagiaHaya/morphe-patches/compare/v1.4.0...v1.5.0-dev.1) (2026-10-22)

### ✨ New Features

* **Pepper:** Add `Hide deal vote prompt` patch ([b38e2e2](https://github.com/HagiaHaya/morphe-patches/commit/b38e2e20535c3073c9b2850d400cd1c5aad9e724))
* **Pepper:** Add `Spoof contributor level` patch ([3fb3add](https://github.com/HagiaHaya/morphe-patches/commit/3fb3add54cd53aabd1220783d5708ca5b2457ec0))
* **Pepper:** Add `Unlock custom app icons` patch ([a37047c](https://github.com/HagiaHaya/morphe-patches/commit/a37047c73c005c173b3d8b1037afb4f3cb66f00d))

## [1.4.0](https://github.com/HagiaHaya/morphe-patches/compare/v1.3.1...v1.4.0) (2026-10-22)

### ✨ New Features

* **Wykop.pl:** Add `Fix sidebar layout` patch ([7886f8a](https://github.com/HagiaHaya/morphe-patches/commit/7886f8a0112cd4d2f7ef112d0361ff8350cae6a4))

## [1.4.0-dev.1](https://github.com/HagiaHaya/morphe-patches/compare/v1.3.1-dev.1...v1.4.0-dev.1) (2026-10-22)

### ✨ New Features

* **Wykop.pl:** Add `Fix sidebar layout` patch ([7886f8a](https://github.com/HagiaHaya/morphe-patches/commit/7886f8a0112cd4d2f7ef112d0361ff8350cae6a4))

## [1.3.1](https://github.com/HagiaHaya/morphe-patches/compare/v1.3.0...v1.3.1) (2026-10-21)

### 🐛 Bug Fixes

* **Pepper:** Sign in with Google on Android 14 and newer ([b083298](https://github.com/HagiaHaya/morphe-patches/commit/b0832988d6f5a460a1c21cb402035111b46bb325))

## [1.3.1-dev.1](https://github.com/HagiaHaya/morphe-patches/compare/v1.3.0...v1.3.1-dev.1) (2026-10-21)

### 🐛 Bug Fixes

* **Pepper:** Sign in with Google on Android 14 and newer ([b083298](https://github.com/HagiaHaya/morphe-patches/commit/b0832988d6f5a460a1c21cb402035111b46bb325))

## [1.3.0](https://github.com/HagiaHaya/morphe-patches/compare/v1.2.0...v1.3.0) (2026-10-21)

### ✨ New Features

* **Pepper:** Add `GmsCore support` patch ([098c487](https://github.com/HagiaHaya/morphe-patches/commit/098c487d7ac5348eed6d0f3e1a8173f1628664a6))

## [1.3.0-dev.1](https://github.com/HagiaHaya/morphe-patches/compare/v1.2.0...v1.3.0-dev.1) (2026-10-21)

### ✨ New Features

* **Pepper:** Add `GmsCore support` patch ([098c487](https://github.com/HagiaHaya/morphe-patches/commit/098c487d7ac5348eed6d0f3e1a8173f1628664a6))

## [1.2.0-dev.2](https://github.com/HagiaHaya/morphe-patches/compare/v1.2.0-dev.1...v1.2.0-dev.2) (2026-10-21)

### ✨ New Features

* **Pepper:** Add `GmsCore support` patch ([098c487](https://github.com/HagiaHaya/morphe-patches/commit/098c487d7ac5348eed6d0f3e1a8173f1628664a6))

## [1.2.0](https://github.com/HagiaHaya/morphe-patches/compare/v1.1.1...v1.2.0) (2026-10-21)

### ✨ New Features

* **Wykop.pl:** Add `Hide newsletter prompt` patch ([65e0ed9](https://github.com/HagiaHaya/morphe-patches/commit/65e0ed9f3ac4a263d22b970853c5d4144d105240))
* **Pepper:** Add `Remove ads` patch ([aa1cb55](https://github.com/HagiaHaya/morphe-patches/commit/aa1cb55c23b01d14f3de898c320e93d5f4b9cd20))
* **Pepper:** Add `Sanitize deal links` patch ([d4e97f9](https://github.com/HagiaHaya/morphe-patches/commit/d4e97f924c08aec9fc2165e69d1c83a4e3c5bfb2))
* **Pepper:** Add `Sanitize sharing links` patch ([26d164a](https://github.com/HagiaHaya/morphe-patches/commit/26d164a27ffd76ceb676583017925e8c1000a255))

## [1.2.0-dev.1](https://github.com/HagiaHaya/morphe-patches/compare/v1.1.1-dev.1...v1.2.0-dev.1) (2026-10-21)

### ✨ New Features

* **Wykop.pl:** Add `Hide newsletter prompt` patch ([65e0ed9](https://github.com/HagiaHaya/morphe-patches/commit/65e0ed9f3ac4a263d22b970853c5d4144d105240))
* **Pepper:** Add `Remove ads` patch ([aa1cb55](https://github.com/HagiaHaya/morphe-patches/commit/aa1cb55c23b01d14f3de898c320e93d5f4b9cd20))
* **Pepper:** Add `Sanitize deal links` patch ([d4e97f9](https://github.com/HagiaHaya/morphe-patches/commit/d4e97f924c08aec9fc2165e69d1c83a4e3c5bfb2))
* **Pepper:** Add `Sanitize sharing links` patch ([26d164a](https://github.com/HagiaHaya/morphe-patches/commit/26d164a27ffd76ceb676583017925e8c1000a255))

## [1.1.1](https://github.com/HagiaHaya/morphe-patches/compare/v1.1.0...v1.1.1) (2026-10-21)

### 🐛 Bug Fixes

* Fail patching when the extension is outdated ([9e69f38](https://github.com/HagiaHaya/morphe-patches/commit/9e69f38ce9969a3e4163e9cb69b87d3b194e0c97))

## [1.1.1-dev.1](https://github.com/HagiaHaya/morphe-patches/compare/v1.1.0...v1.1.1-dev.1) (2026-10-21)

### 🐛 Bug Fixes

* Fail patching when the extension is outdated ([9e69f38](https://github.com/HagiaHaya/morphe-patches/commit/9e69f38ce9969a3e4163e9cb69b87d3b194e0c97))

## [1.1.0](https://github.com/HagiaHaya/morphe-patches/compare/v1.0.0...v1.1.0) (2026-10-21)

### ✨ New Features

* **Wykop.pl:** Add `GmsCore support` patch ([ad24d18](https://github.com/HagiaHaya/morphe-patches/commit/ad24d18d1c098e85d6c321b385c2fb71b31e7949))

## [1.1.0-dev.1](https://github.com/HagiaHaya/morphe-patches/compare/v1.0.0...v1.1.0-dev.1) (2026-10-21)

### ✨ New Features

* **Wykop.pl:** Add `GmsCore support` patch ([ad24d18](https://github.com/HagiaHaya/morphe-patches/commit/ad24d18d1c098e85d6c321b385c2fb71b31e7949))

## 1.0.0 (2026-10-21)

### ✨ New Features

* **Wykop.pl:** Add `Remove ads` patch ([4c8fc18](https://github.com/HagiaHaya/morphe-patches/commit/4c8fc1870172924594a95998d88c068c706fe581))

## 1.0.0-dev.1 (2026-10-21)

### ✨ New Features

* **Wykop.pl:** Add `Remove ads` patch ([4c8fc18](https://github.com/HagiaHaya/morphe-patches/commit/4c8fc1870172924594a95998d88c068c706fe581))
