import unittest

from build import android_asset, pattern, prepare, regex, target_path, validate_card_hooks


class CompilerTest(unittest.TestCase):
    def test_grove_preserves_steamodded_anchors(self):
        header = 'function Card:calculate_joker(context)\n'
        guard = '    if self.debuff then return nil end\n'
        grove = '    if G.MORPHE_CONTENT.cards[self.config.center_key] then return end\n'
        source = (header + grove + guard + 'end\n'
                  "if G.MORPHE_CONTENT.cards[self.config.center_key] or self.ability.name == 'The Hermit' "
                  'or self.ability.consumeable.hand_type then')
        result = prepare('card.lua', source)
        self.assertIn(header + guard + grove, result)
        self.assertIn("if self.ability.name == 'The Hermit' or self.ability.consumeable.hand_type", result)

    def test_other_card_effects_cannot_mask_missing_joker_hook(self):
        source = ('function Card:calculate_enhancement(context)\n'
                  '    obj:calculate(self, context)\nend\n'
                  'function Card:calculate_joker(context)\nend')
        with self.assertRaisesRegex(ValueError, 'calculate_joker'):
            validate_card_hooks(source)

    def test_missing_permanent_mult_rejects_plan(self):
        source = """function Card:calculate_joker(context)
    return obj:calculate(self, context)
end
function Card:can_use_consumeable()
    return obj:can_use(self)
end
function Card:use_consumeable(area, copier)
    obj:use(self, area, copier)
end
function Card:get_chip_mult()
    return self.ability.mult
end"""
        with self.assertRaisesRegex(ValueError, 'get_chip_mult'):
            validate_card_hooks(source)
        validate_card_hooks(source.replace('return self.ability.mult',
                                           'return self.ability.mult + self.ability.perma_mult'))

    def test_collection_restored_before_mobile_save(self):
        source = b"""function SMODS.SAVE_UNLOCKS()
    G:save_progress()
    if not love.filesystem.getInfo(G.SETTINGS.profile .. '') then end
    meta.unlocked = meta.unlocked or {}
    restore_collection(meta)
end
function unrelated()
    G:save_progress()
end
"""
        path = 'assets/Mods/Steamodded/src/utils.lua'
        result = android_asset(path, source)
        restore, unrelated = result.split(b'function unrelated')
        self.assertIn(b"G.FILES[G.SETTINGS.profile .. '/meta.jkr']", restore)
        self.assertEqual(restore.count(b'G:save_progress()'), 1)
        self.assertIn(b'restore_collection(meta)\n    G:save_progress()\nend', restore)
        self.assertEqual(unrelated, source.split(b'function unrelated')[1])
        with self.assertRaisesRegex(ValueError, 'Expected one save'):
            android_asset(path, source.replace(b'G:save_progress()', b''))

    def test_mobile_profile_has_two_metadata_blocks(self):
        rule = dict(pattern='if * then\nend', match_indent=True, position='after', payload='init()', times=1)
        source = '  if a then\n  end\nif b then\nend\n'
        result, matches = pattern(source, rule)
        self.assertEqual(matches, 2)
        self.assertEqual(result, '  if a then\n  end\n  init()\nif b then\nend\n')

    def test_named_target_and_indentation(self):
        rule = dict(pattern=r'(?<indent> +)(?<root>old)', line_prepend='$indent',
                    root_capture='$root', position='at', payload='local value = "$root"')
        self.assertEqual(regex('  old', rule), ('    local value = "old"', 1))

    def test_steamodded_target(self):
        self.assertEqual(target_path('=[SMODS _ "src/utils.lua"]'), 'Mods/Steamodded/src/utils.lua')

    def test_title_shortcut_preserves_steamodded_back(self):
        source = b'back_func = "mods_button", button = "mods_button",'
        result = android_asset('assets/Mods/Steamodded/src/ui.lua', source)
        self.assertIn(b'back_func = "mods_button"', result)
        self.assertIn(b'button = "morphe_open_mods"', result)

    def test_pokermon_back_routes_only_catalog_and_sprite_pages(self):
        back = b'G.ACTIVE_MOD_UI and "openModUI_"..G.ACTIVE_MOD_UI.id or '
        source = (back + b"'your_collection'" + back + b"'exit_overlay_menu'"
                  + b'G.FUNCS.pokermon_individual_sprites = function(e)' + back + b"'exit_overlay_menu'")
        result = android_asset('assets/Mods/Pokermon/pokeui.lua', source)
        self.assertEqual(result.count(b'morphe_poke_back'), 2)
        self.assertEqual(result.count(back), 3)

    def test_loader_runs_after_sprite_initialization(self):
        call = b'require "SMODS.preflight.loader".initSteamodded()'
        anchor = b'G.STAGE_OBJECT_INTERRUPT = false'
        data = android_asset('assets/game.lua', call + b'\n' + anchor)
        self.assertEqual(data.count(call), 1)
        self.assertGreater(data.index(call), data.index(anchor))


if __name__ == '__main__':
    unittest.main()
