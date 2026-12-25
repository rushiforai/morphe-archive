package app.template.patches.hogwartsmystery

import app.morphe.patcher.patch.stringOption

@Suppress("unused")
val changeHogwartsGender = hogwartsPatch(
    name = "Change character gender",
    description = "Experimental. Switches your character to the gender you choose when the game loads. The look is replaced by a random starter look, which you can edit in the wardrobe.",
) {
    val gender = stringOption(
        key = "gender",
        default = "female",
        values = mapOf("Female" to "female", "Male" to "male"),
        title = "Gender",
        description = "Nothing changes if your character already has this gender.",
        required = true,
    ) { it == "female" || it == "male" }

    execute {
        // The added code ends with the gender, a little-endian integer: 1 female, 0 male.
        val genderBytes = if (gender.value == "female") "01000000" else "00000000"

        // One call of HPAvatar::onPlayerLoaded is redirected to code compiled from native/change_gender.c.
        // The code takes the place of duDebugDrawTileCacheContours, a debug routine nothing refers to.
        editPotterLibraries(
            arm64 = listOf(
                PotterEdit(0x02e8ff60, "f0766594", "73f46094"),
                PotterEdit(
                    0x046cd12c,
                    "c01b00b4ff0303d1ef3b026ded33036deb2b046de923056dfd7b06a9fc6f07a9fa6708a9f85f09a9" +
                        "f6570aa9f44f0ba9fd830191080040f90940201e0010201ef50301aa210080522840201e081140f9" +
                        "f40302aaf30300aa00013fd6a80240b9f50700f91f0500712b0e005400102c1ef6031faaf9018052" +
                        "fa99feb05a430591e81300bd2009201ee01f00bd06000014f50740f9d6060091a80280b9df0208eb" +
                        "6a0c005409038052e003162ae11f8052a80640f91f2003d5db22099b1ef60594680340b91f050071" +
                        "4bfeff54c9020012f703002afc031faaf8031faa350500110f00001406e4002f8041201ee71f40bd" +
                        "e141201e4241201ee00313aa6341201e",
                    "ff4305d1fd9300f909000090080040f9fe5713a9f44f14a9f30300aaf40301aa352982b9480400b4" +
                        "08e14039bf02086be0030054a81b00b0090380521f2003d56a04001000c944f91f2003d5a12a299b" +
                        "080040f9081d40f900013fd6800200b408e04039e10300aabf02086b01020054e00313aaffff10a9" +
                        "ff8f00f915099f97e8030091e3230491e003152a21008052e2031faa3ca97897e1030091e00313aa" +
                        "590d9f97e0030091dda67897e00313aae10314aa120c9f97f44f54a9fd9340f9fe5753a9ff430591" +
                        "c0035fd624635f6176617461725f6d616c655f62617365000000000028635f6176617461725f6665" +
                        "6d616c655f62617365000000" +
                        genderBytes,
                ),
            ),
            x64 = listOf(
                PotterEdit(0x02e1342b, "e840e9b001", "e810579e01"),
                PotterEdit(
                    0x047f8b40,
                    "554889e54157415641554154534883ec684885ff0f84d80300004989f648899578fffffff30f1145" +
                        "d4f30f114dcc488b07f30f1005276d09fd48897db8be01000000ff502041833e004c8975880f8e52" +
                        "020000f30f1005d96c09fdf30f5945d4f30f1145d031ffeb1e0f1f8000000000488b7d8048ffc74c" +
                        "8b75884963064839c70f8d1e020000498b5e084c8d347f48897d80beff000000e8336318008945c0" +
                        "428b34f385f67ec84e8d24f3488b45804189c54183e50141ffc54531ffeb25900f57f64889df410f" +
                        "28c0410f28c90f28d7f30f107dd0e845631800496334244939f77d8c4c89f949ffc74489f899f7fe" +
                        "498b4424",
                    "4157415641554154534881ec200100004889f34989fe488b074c633dd00000004885c0747f0fbe40" +
                        "384139c77476488b3d3be23700488b074b8d0c7f488d157d000000488d34caff50384885c074550f" +
                        "be48384139cf754c0f57c04989e4410f29042449c7442410000000004c89f74889c6e8499f61fe4c" +
                        "8d6c24204c89ef4489feba0100000031c94d89e0e8efdcbcfd4c89f74c89eee8c4b061fe4c89efe8" +
                        "8cd2bcfd4c89f74889dee891ab61fe4881c4200100005b415c415d415e415fc324635f6176617461" +
                        "725f6d616c655f62617365000000000028635f6176617461725f66656d616c655f62617365000000" +
                        genderBytes,
                ),
            ),
        )
    }
}
