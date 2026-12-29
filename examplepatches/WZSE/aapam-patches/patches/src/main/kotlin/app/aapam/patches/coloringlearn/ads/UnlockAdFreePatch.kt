package app.aapam.patches.coloringlearn.ads

import app.aapam.patches.coloringlearn.shared.Constants
import app.aapam.patches.coloringlearn.shared.CoronaRuntimeWillLoadMainFingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

@Suppress("unused")
val unlockAdFreePatch = patch(
    name = "Unlock ad-free",
    description = "Unlocks the ad-free experience and hides promo and ad buttons.",
) {
    compatibleWith(Constants.COMPATIBILITY_COLORING_LEARN)

    execute {
        val luaScript = """
local function patchTienda(mod)
    if type(mod) == 'table' then
        mod.ProductoComprado = function(...)
            return 'S'
        end
    end
    return mod
end

local function patchLibads(mod)
    if type(mod) == 'table' then
        mod.ShowRope = function(...)
            return false
        end
        mod.ShowAds = function(...)
            return false
        end
    end
    return mod
end

local default_tienda = patchTienda({})

local cur_mt = getmetatable(_G)
local orig_index = cur_mt and cur_mt.__index
local orig_newindex = cur_mt and cur_mt.__newindex
local new_mt = cur_mt or {}

new_mt.__index = function(t, k)
    if k == 'Tienda' or k == 'tienda' then
        return default_tienda
    end
    if type(orig_index) == 'function' then
        return orig_index(t, k)
    elseif type(orig_index) == 'table' then
        return orig_index[k]
    end
    return nil
end

new_mt.__newindex = function(t, k, v)
    if k == 'Tienda' or k == 'tienda' then
        patchTienda(v)
    end
    if type(orig_newindex) == 'function' then
        orig_newindex(t, k, v)
    elseif type(orig_newindex) == 'table' then
        orig_newindex[k] = v
    else
        rawset(t, k, v)
    end
end

setmetatable(_G, new_mt)

if _G.Tienda then patchTienda(_G.Tienda) end
if _G.tienda then patchTienda(_G.tienda) end

local orig_require = require
_G.require = function(modname)
    local ok, res = pcall(orig_require, modname)
    local lower = type(modname) == 'string' and string.lower(modname) or ''
    if lower == 'purchases.tienda' or lower == 'tienda' then
        if not ok or type(res) ~= 'table' then
            res = {}
        end
        patchTienda(res)
        if package and type(package.loaded) == 'table' then
            package.loaded[modname] = res
        end
        return res
    elseif lower == 'libadsorange.libads_orange' or lower == 'libads_orange' or lower == 'libads' then
        if not ok or type(res) ~= 'table' then
            res = {}
        end
        patchLibads(res)
        if package and type(package.loaded) == 'table' then
            package.loaded[modname] = res
        end
        return res
    end
    if ok then
        return res
    else
        error(res)
    end
end

local function checkFilename(...)
    local n = select('#', ...)
    for i = 1, math.min(n, 3) do
        local a = select(i, ...)
        if type(a) == 'string' then
            local lower = string.lower(a)
            if string.find(lower, 'btn_rope', 1, true) or
               string.find(lower, 'more_games', 1, true) or
               string.find(lower, 'btn_download', 1, true) or
               string.find(lower, 'remove_ads', 1, true) then
                return true, a
            end
        end
    end
    return false, nil
end

if display then
    local orig_newImage = display.newImage
    if orig_newImage then
        display.newImage = function(...)
            local matched = checkFilename(...)
            if matched then
                local g = display.newGroup()
                g.isVisible = false
                return g
            end
            return orig_newImage(...)
        end
    end

    local orig_newImageRect = display.newImageRect
    if orig_newImageRect then
        display.newImageRect = function(...)
            local matched = checkFilename(...)
            if matched then
                local g = display.newGroup()
                g.isVisible = false
                return g
            end
            return orig_newImageRect(...)
        end
    end
end
""".trimIndent()

        val method = CoronaRuntimeWillLoadMainFingerprint.method
        val impl = method.implementation
            ?: error("CoronaRuntime.onWillLoadMain() has no implementation")
        check(impl.registerCount >= 3) {
            "Expected at least 3 registers in onWillLoadMain(), found ${impl.registerCount}"
        }

        val luaStateReg = 0
        val scratchReg = 1
        val thisReg = impl.registerCount - 1
        val skipBootstrapLabel = impl.newLabelForIndex(0)

        val fLuaStateRef = ImmutableFieldReference(
            "Lcom/ansca/corona/CoronaRuntime;",
            "fLuaState",
            "Lcom/naef/jnlua/LuaState;",
        )
        val luaLoadRef = ImmutableMethodReference(
            "Lcom/naef/jnlua/LuaState;",
            "load",
            listOf("Ljava/lang/String;", "Ljava/lang/String;"),
            "V",
        )
        val luaCallRef = ImmutableMethodReference(
            "Lcom/naef/jnlua/LuaState;",
            "call",
            listOf("I", "I"),
            "V",
        )

        method.addInstructions(
            0,
            listOf(
                BuilderInstruction22c(Opcode.IGET_OBJECT, luaStateReg, thisReg, fLuaStateRef),
                BuilderInstruction21t(Opcode.IF_EQZ, luaStateReg, skipBootstrapLabel),
                BuilderInstruction21c(
                    Opcode.CONST_STRING,
                    scratchReg,
                    ImmutableStringReference(luaScript),
                ),
                BuilderInstruction35c(
                    Opcode.INVOKE_VIRTUAL,
                    3,
                    luaStateReg,
                    scratchReg,
                    scratchReg,
                    0,
                    0,
                    luaLoadRef,
                ),
                BuilderInstruction11n(Opcode.CONST_4, scratchReg, 0),
                BuilderInstruction35c(
                    Opcode.INVOKE_VIRTUAL,
                    3,
                    luaStateReg,
                    scratchReg,
                    scratchReg,
                    0,
                    0,
                    luaCallRef,
                ),
            ),
        )
    }
}
