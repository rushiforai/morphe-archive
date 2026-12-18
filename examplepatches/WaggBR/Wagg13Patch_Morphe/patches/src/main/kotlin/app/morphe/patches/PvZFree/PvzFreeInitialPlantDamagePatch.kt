package app.morphe.patches.pvzfree

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.rawResourcePatch

// intOption com required=false e validator que aceita null: o campo numerico da UI chama
// setValue(null) ao ser apagado, o que antes lancava ValueRequiredException/
// ValueValidationException e fazia a UI restaurar o ultimo valor ("5" colado na frente).
// Nao trocar para stringOption: o CLI -O converte numeros para Integer e rejeita o valor.

@Suppress("unused")
val pvzFreeInitialPlantDamagePatch = rawResourcePatch(
    name = "Initial plant damage",
    description = "Configures initial damage values for selected plants.",
    default = true,
) {
    val damage20 by intOption(
        key = "damage20",
        default = 20,
        title = "Damage 20",
        description = "Damage for standard shooter projectiles.",
        required = false,
    ) { it == null || it in 1..Int.MAX_VALUE }

    val damage40 by intOption(
        key = "damage40",
        default = 40,
        title = "Damage 40",
        description = "Damage for Chomper.",
        required = false,
    ) { it == null || it in 1..Int.MAX_VALUE }

    val damage60 by intOption(
        key = "damage60",
        default = 60,
        title = "Damage 60",
        description = "Damage for Potato Mine.",
        required = false,
    ) { it == null || it in 1..Int.MAX_VALUE }

    val damage115 by intOption(
        key = "damage115",
        default = 115,
        title = "Damage 115",
        description = "Damage for Cherry Bomb.",
        required = false,
    ) { it == null || it in 1..Int.MAX_VALUE }

    compatibleWith(PVZ_FREE_COMPATIBILITY)
    dependsOn(pvzFreeFixNotificationPatch)

    execute {
        val d20 = damage20 ?: 20
        val d40 = damage40 ?: 40
        val d60 = damage60 ?: 60
        val d115 = damage115 ?: 115
        if (d20 !in 1..Int.MAX_VALUE) throw PatchException("PvZ: invalid damage20.")
        if (d40 !in 1..Int.MAX_VALUE) throw PatchException("PvZ: invalid damage40.")
        if (d60 !in 1..Int.MAX_VALUE) throw PatchException("PvZ: invalid damage60.")
        if (d115 !in 1..Int.MAX_VALUE) throw PatchException("PvZ: invalid damage115.")

        val lib = get(PVZ_LIB) ?: throw PatchException("PvZ: $PVZ_LIB not found.")
        val bytes = lib.readBytes()

        val caveStart = 0x2C0D128
        val shooterStart = caveStart
        val impactStart = shooterStart + 0x3C
        val cherryStart = impactStart + 0x20
        val potatoStart = cherryStart + 0x0C
        val chomperStart = potatoStart + 0x0C

        // Resolve each source by unique byte pattern, then verify expected word.
        val firePattern = hex("e80300aae00b40f9e81b00f9e15340b95be24a94e80b40f9e91b40f9208900b9")
        val impactPattern = hex("290940b9a9031eb8087140b908190071a10000540100001488028052a8031eb8")
        val cherryPattern = hex("640e805228008052e503082a06010012dcbe4a94a0031eb8a8035eb808290071")
        val potatoPattern = hex("84078052e8031f2ae80f00b9e503082a06010012f4bd4a94e20f40b9e80f40f9")
        val chomperPattern = hex("01058052e8031f2ae203082a03010012d2b44a94e90340f988018052285100b9")

        val fireOff = bytes.findUnique(firePattern, "Plant::Fire hook")
        val impactOff = bytes.findUnique(impactPattern, "Projectile::DoImpact hook")
        val cherryOff = bytes.findUnique(cherryPattern, "Cherry Bomb hook")
        val potatoOff = bytes.findUnique(potatoPattern, "Potato Mine hook")
        val chomperOff = bytes.findUnique(chomperPattern, "Chomper hook")

        if (bytes.readWord(fireOff) != 0xAA0003E8.toInt()) throw PatchException("PvZ: unexpected source word at fire hook.")
        if (bytes.readWord(impactOff) != 0xB9400929.toInt()) throw PatchException("PvZ: unexpected source word at impact hook.")
        if (bytes.readWord(cherryOff) != 0x52800E64) throw PatchException("PvZ: unexpected source word at cherry hook.")
        if (bytes.readWord(potatoOff) != 0x52800784) throw PatchException("PvZ: unexpected source word at potato hook.")
        if (bytes.readWord(chomperOff) != 0x52800501) throw PatchException("PvZ: unexpected source word at chomper hook.")

        bytes.requirePvzCodeCave(caveStart, 0x80)

        // Shooter stub (0x3C bytes).
        val shooterWords = mutableListOf<Int>()
        shooterWords += A64.ldrXFromSp(1, 0x10)
        shooterWords += A64.ldrW(2, 1, 0x38)
        shooterWords += A64.cmpW(2, 0)
        shooterWords += A64.bEq(0x1C)
        shooterWords += A64.cmpW(2, 5)
        shooterWords += A64.bEq(0x14)
        shooterWords += A64.cmpW(2, 7)
        shooterWords += A64.bEq(0x0C)
        shooterWords += A64.MOV_X8_X0
        shooterWords += A64.RET
        shooterWords += A64.loadW(3, d20)[0]
        shooterWords += A64.loadW(3, d20)[1]
        shooterWords += A64.strW(3, 0, 0x20)
        shooterWords += A64.MOV_X8_X0
        shooterWords += A64.RET
        bytes.writeWords(shooterStart, *shooterWords.toIntArray())

        // Impact stub.
        val impactWords = mutableListOf<Int>()
        impactWords += A64.ldrXFromSp(10, 0x18)
        impactWords += A64.ldrW(11, 10, 0x20)
        impactWords += A64.cmpW(11, 0)
        impactWords += A64.bEq(0x0C)
        impactWords += A64.movW(9, 11)
        impactWords += A64.RET
        impactWords += A64.ldrW(9, 9, 0x08)
        impactWords += A64.RET
        bytes.writeWords(impactStart, *impactWords.toIntArray())

        // Cherry Bomb stub.
        bytes.writeWords(cherryStart, A64.loadW(4, d115)[0], A64.loadW(4, d115)[1], A64.RET)
        // Potato Mine stub.
        bytes.writeWords(potatoStart, A64.loadW(4, d60)[0], A64.loadW(4, d60)[1], A64.RET)
        // Chomper stub.
        bytes.writeWords(chomperStart, A64.loadW(1, d40)[0], A64.loadW(1, d40)[1], A64.RET)

        // Hooks.
        bytes.writePvzBl(fireOff, shooterStart)
        bytes.writePvzBl(impactOff, impactStart)
        bytes.writePvzBl(cherryOff, cherryStart)
        bytes.writePvzBl(potatoOff, potatoStart)
        bytes.writePvzBl(chomperOff, chomperStart)

        lib.writeBytes(bytes)
    }
}
