"""Compile the supplied Steamodded and Pokermon rules into an Android asset overlay."""
import argparse
import csv
import json
import re
import tomllib
from pathlib import Path
from tempfile import TemporaryDirectory
from zipfile import ZipFile


def substitute(text, match):
    def group(token):
        name = token[1] or token[2]
        if not name:
            return '$'
        try:
            return match[int(name) if name.isdigit() else name] or ''
        except IndexError:
            return ''
    return re.sub(r'\$(?:\{(\w+)\}|(\w+)|\$)', group, text)


def replace(text, start, end, position, payload):
    if position == 'before':
        end = start
    elif position == 'after':
        start = end
    elif position != 'at':
        raise ValueError(position)
    if re.search(r'\w$', text[:start]) and re.match(r'\w', payload):
        payload = ' ' + payload
    if re.search(r'\w$', payload) and re.match(r'\w', text[end:]):
        payload += ' '
    return text[:start] + payload + text[end:]


def regex(text, rule):
    if rule['pattern'].startswith('if glass_cards > 0 then'):
        # Android nests two events. Match the outer callback.
        rule = dict(rule, pattern=rule['pattern'] + r'(?=\s*end\s*return)')
    pattern = re.sub(r'\(\?<([a-zA-Z_]\w*)>', r'(?P<\1>', rule['pattern'])
    root = rule.get('root_capture', '0').strip('$')
    matches = list(re.finditer(pattern, text))
    for match in reversed(matches[:rule.get('times')]):
        start, end = match.span(int(root) if root.isdigit() else root)
        if start < 0:
            continue
        prefix = substitute(rule.get('line_prepend', ''), match)
        body = ''.join(prefix + s for s in rule['payload'].splitlines(True))
        text = replace(text, start, end, rule['position'], substitute(body, match))
    return text, len(matches)


def pattern(text, rule):
    lines = text.splitlines()
    tests = [re.compile(re.escape(s.strip()).replace(r'\*', '.*').replace(r'\?', '.')).fullmatch
             for s in rule['pattern'].splitlines()]
    width = len(tests)
    matches = [i for i in range(len(lines) - width + 1)
               if tests[0](lines[i].strip()) and all(test(lines[i + j].strip()) for j, test in enumerate(tests))]
    for i in reversed(matches[:rule.get('times')]):
        indent = re.match(r'\s*', lines[i])[0] if rule['match_indent'] else ''
        body = [indent + s for s in rule['payload'].splitlines()]
        start = i + width if rule['position'] == 'after' else i
        end = i if rule['position'] == 'before' else i + width
        lines[start:end] = body
    return '\n'.join(lines) + '\n', len(matches)


def target_path(name):
    if name.startswith('=['):
        return 'Mods/Steamodded/' + name.split('"')[1]
    if name.endswith('.fs'):
        return 'resources/shaders/' + name
    return 'engine/event.lua' if name == 'event.lua' else name


def prepare(name, source):
    if name == 'card.lua' and 'G.MORPHE_CONTENT' in source:
        # Steamodded matches the function header and debuff check as a pair.
        # Move the Grove-only branch past that pair before applying Lovely rules.
        header = 'function Card:calculate_joker(context)\n'
        guard = '    if self.debuff then return nil end\n'
        start = source.index(header) + len(header)
        end = source.index(guard, start)
        grove = source[start:end]
        if not grove.strip().startswith('if G.MORPHE_CONTENT.cards['):
            raise ValueError('Unexpected Pocket Grove Joker hook')
        source = source[:start] + guard + grove + source[end + len(guard):]

        # Leave the vanilla Hermit condition intact for the center.can_use hook.
        source = source.replace("if G.MORPHE_CONTENT.cards[self.config.center_key] or self.ability.name == 'The Hermit'",
                                "if G.MORPHE_CONTENT.cards[self.config.center_key] then return true end\n"
                                "        if self.ability.name == 'The Hermit'")
        # Keep the Grove branch ahead of the Steamodded booster factory.
        source = source.replace("elseif self.ability.name:find('Arcana') then",
                                "end\n        if self.ability.name:find('Arcana') then")
    if name == 'functions/UI_definitions.lua':
        icon = "{n=G.UIT.O, config={object = temp_blind, focus_with_object = true}}"
        source = source.replace("G.UIDEF.morphe_icon(" + icon + ", v, 'blinds')", icon)
    return source


def validate_card_hooks(source):
    for method, call in (
        ('calculate_joker', 'obj:calculate(self, context)'),
        ('can_use_consumeable', 'obj:can_use(self)'),
        ('use_consumeable', 'obj:use(self, area, copier)'),
        ('get_chip_mult', 'self.ability.perma_mult'),
    ):
        body = source.partition('function Card:' + method + '(')[2].partition('\nfunction ')[0]
        if body.count(call) != 1:
            raise ValueError(f'Expected one Steamodded {method} hook')


def compile_rules(game, mods, dest, report, catalog):
    manifests = []
    for path in sorted(mods.namelist()):
        if re.fullmatch('Mods/[^/]+/lovely/[^/]+[.]toml', path):
            data = tomllib.loads(mods.read(path).decode())
            manifests.append((data['manifest']['priority'], path, data['patches']))
    files = {}
    modules = []
    for _, path, rules in sorted(manifests):
        folder = path.split('/lovely/')[0]
        if path.endswith('/lovely/loader.toml'):
            # Mobile repeats the metadata initialization in save_progress.
            for entry in rules:
                if '_save_d_u' in entry.get('pattern', {}).get('payload', ''):
                    entry['pattern']['times'] = 1
        for number, item in enumerate(rules, 1):
            kind, rule = next(iter(item.items()))
            # The probability rules already rewrote Lucky Card before perma_bonus runs.
            # Match that condition while retaining the upstream permanent Mult payload.
            if path.endswith('/lovely/perma_bonus.toml') and '-- TARGET: get_chip_mult' in rule['payload']:
                rule['pattern'] = rule['pattern'].replace(
                    "pseudorandom('lucky_mult') < G.GAME.probabilities.normal/5",
                    "SMODS.pseudorandom_probability(self, 'lucky_mult', 1, 5)")
            if rule.get('pattern', '').startswith('self.b_undiscovered = {'):
                rule['pattern'] = rule['pattern'].replace('= {', '= self.b_undiscovered or {', 1)
            count = 1
            if kind == 'module':
                target = folder + '/' + rule['source']
                mods.getinfo(target)
                modules.append((rule['name'], target, rule.get('load_now')))
            else:
                target = target_path(rule['target'])
                if target not in files:
                    data = mods.read(target) if target.startswith('Mods/') else game.read('assets/' + target)
                    files[target] = prepare(target, data.decode().replace('\r\n', '\n'))
                if kind == 'copy':
                    body = '\n'.join(mods.read(folder + '/' + src).decode() for src in rule['sources'])
                    parts = [files[target], body]
                    if rule['position'] == 'prepend':
                        parts.reverse()
                    files[target] = '\n'.join(parts)
                else:
                    rule['payload'] = rule['payload'].replace('{{lovely_hack:patch_dir}}', folder)
                    files[target], count = {'pattern': pattern, 'regex': regex}[kind](files[target], rule)
            report.writerow([path, number, kind, target, count, rule.get('times', '')])
    # Missing optional desktop rules are expected. Missing card dispatch silently
    # disables every modded Joker or consumable, so never ship such a plan.
    if catalog:
        validate_card_hooks(files['card.lua'])
    boot = Path(__file__).with_name('init.lua').read_text()
    for name, path, _ in modules:
        boot += f'package.preload["{name}"] = function(...) return assert(love.filesystem.load("{path}"))(...) end\n'
    for name, _, eager in modules:
        if eager:
            boot += f'require("{name}")\n'
    if not catalog:
        files['main.lua'] = boot + files['main.lua']
        write_assets(files, mods, dest, 'assets/')
        return

    def script(name):
        return Path(__file__).with_name(name + '.lua').read_text()

    profile = script('profile')
    # Only the offline sandbox build has the native reload handler.
    switch = script('switch') if 'Morphe: no offline warning' in files['game.lua'] else ''
    files['engine/load_manager.lua'] = game.read('assets/engine/load_manager.lua').decode()
    for name in ['engine/load_manager.lua', 'engine/save_manager.lua', 'main.lua']:
        anchor = 'require "engine/string_packer"'
        files[name] = files[name].replace(anchor, anchor + '\n' + profile, 1)
    for name in sorted(files):
        if name.endswith('.lua') and name != 'main.lua' and not name.startswith('Mods/'):
            if name.endswith('_manager.lua'):
                files['game.lua'] = files['game.lua'].replace("newThread('" + name, "newThread('morphe-poke/" + name)
            else:
                boot += f'package.preload["{name[:-4]}"] = assert(love.filesystem.load("morphe-poke/{name}"))\n'
    files['main.lua'] = boot + files['main.lua'] + '\n' + switch
    original = game.read('assets/main.lua').decode()
    dest.writestr('assets/main.lua', script('boot') + '\n' + original + '\n' + switch)
    write_assets(files, mods, dest, 'assets/morphe-poke/')
    # Preserve the clone manifest, native libraries and Morphe patches. Sign after alignment.
    for info in game.infolist():
        if info.filename == 'assets/main.lua' or info.filename.startswith('META-INF/'):
            continue
        dest.writestr(info, game.read(info))


def write_assets(files, mods, dest, game_prefix):
    for name in sorted(set(mods.namelist()) | files.keys()):
        raw = files[name].encode() if name in files else mods.read(name)
        data = android_asset('assets/' + name, raw)
        if data is not None:
            prefix = 'assets/' if name.startswith('Mods/') else game_prefix
            dest.writestr(prefix + name, data)


def android_asset(name, data):
    """Adapt desktop initialization, persistence and menu structure to AN1 1.9."""
    if name == 'assets/Mods/Steamodded/localization/en-us.lua':
        # SMODS.signed already supplies the sign for card_extra_mult.
        data = data.replace(b'"{C:mult}#1#{} extra Mult"', b'"{C:mult}#1#{} Mult"')
    if name == "assets/Mods/Steamodded/config.lua":
        data = data.replace(b"return {", b"return {\n    vanilla_run_select = true,", 1)
    if name == 'assets/Mods/Steamodded/src/ui.lua':
        data = data.replace(b'menu.nodes[1].nodes[1]', b'menu.nodes[1].nodes[2]')
        data = data.replace(b'button = "mods_button",', b'button = "morphe_open_mods",', 1)
        anchor = b'    gameMainMenuRef(self, change_context)'
        data = data.replace(anchor, anchor + b'\n    if not G.title_top then return end\n    love.filesystem.remove("morphe-pokermon.loading")')
    if name == 'assets/Mods/Steamodded/src/utils.lua':
        # Android save_progress updates G.FILES in place. Saving fresh prototypes before
        # reading their flags would erase discoveries on every mod injection.
        start = data.index(b'function SMODS.SAVE_UNLOCKS()')
        end = data.index(b'\nend\n', start)
        restore = data[start:end]
        save = b'    G:save_progress()'
        if restore.count(save) != 1:
            raise ValueError('Expected one save in SMODS.SAVE_UNLOCKS')
        restore = restore.replace(save + b'\n', b'')
        first = restore.index(b'    if not love.filesystem.getInfo(G.SETTINGS.profile')
        last = restore.index(b'    meta.unlocked', first)
        read = b"    local meta = G.FILES[G.SETTINGS.profile .. '/meta.jkr'] or {}\n"
        data = data[:start] + restore[:first] + read + restore[last:] + b'\n' + save + data[end:]
    if name == 'assets/Mods/Pokermon/manifest.json':
        # Thunderstore metadata. Steamodded reads Pokermon.json.
        return None
    if name == 'assets/engine/load_manager.lua':
        # The Android platform callbacks otherwise bypass the profile subdirectory.
        data = data.replace(b'love.platform.loadGameFile(request.file)',
                            b'load_callback(request.file, FOS.Success, nil, love.mod_filesystem.read(request.file))')
    if name == 'assets/engine/save_manager.lua':
        data = data.replace(b'love.platform.saveGameFile(_file, compress_table_to_string(_contents))',
                            b'assert(love.mod_filesystem.write(_file, compress_table_to_string(_contents)))\n'
                            b'    save_callback(_file, FOS.Success)')
    if name == 'assets/Mods/Pokermon/pokeui.lua':
        data = data.replace(b'card.poke_change_sprite = true',
                            b'card.poke_change_sprite = true\n          card.single_tap = G.FUNCS.pokemon_toggle_sprite')
        data = data.replace(b"localize('poke_settings_pokemon_sprites_right_click_to_change')",
                            b"'Tap to change'")
        # Leave Collection and Steamodded navigation intact outside the catalog.
        back = b'G.ACTIVE_MOD_UI and "openModUI_"..G.ACTIVE_MOD_UI.id or '
        route = b"G.OVERLAY_MENU and G.OVERLAY_MENU.morphe_poke and 'morphe_poke_back' or "
        data = data.replace(back + b"'your_collection'", route + back + b"'your_collection'")
        marker = b'G.FUNCS.pokermon_individual_sprites = function(e)'
        head, sep, tail = data.partition(marker)
        data = head + sep + tail.replace(back, route + back, 1)
    if name == 'assets/Mods/Pokermon/pokermon.lua':
        anchor = b'pokermon_config = SMODS.current_mod.config'
        data = data.replace(anchor, anchor + b"""
local choices = G.SETTINGS.morphe_mods and G.SETTINGS.morphe_mods.pokermon
-- Migrate the former catalog switches once. Pokermon owns the settings from now on.
if choices and (choices.pokemon_only ~= nil or choices.hazards_on ~= nil or choices.unlimited_energy ~= nil) then
    for _, key in ipairs{'pokemon_only', 'hazards_on', 'unlimited_energy'} do
        if choices[key] ~= nil then pokermon_config[key] = choices[key] end
    end
    if SMODS.save_mod_config(SMODS.current_mod) then
        choices.pokemon_only, choices.hazards_on, choices.unlimited_energy = nil, nil, nil
        G:save_settings()
    end
end
""", 1)
    if name == 'assets/functions/UI_definitions.lua':
        icon = b'{ n = G.UIT.O, config = { object = temp_blind, focus_with_object = true } }'
        if b'G.UIDEF.morphe_icon' in data:
            data = data.replace(icon, b'G.UIDEF.morphe_icon(' + icon + b", v, 'blinds')")
    if name == 'assets/globals.lua':
        data = data.replace(b'self.F_SOUND_THREAD = false', b'self.F_SOUND_THREAD = true')
    if name == 'assets/Mods/Steamodded/src/preflight/logging.lua':
        data = data.replace(b'\ninitializeSocketConnection()', b'').replace(
            b'sendDebugMessage("Steamodded Debug Socket started !", "DebugConsole")', b'')
    if name == 'assets/Mods/Steamodded/src/game_object.lua':
        lazy = Path(__file__).with_name('atlas.lua').read_bytes()
        anchor = b'local atlas_table_map = {'
        data = data.replace(anchor, lazy + b'\n    ' + anchor, 1)
        data = data.replace(b'local texture_scaling = G.SETTINGS.GRAPHICS.texture_scaling',
                            b'local texture_scaling = 1')
        anchor = b'local file_data = NFS.newFileData(self.full_path)'
        data = data.replace(anchor, b"""if self.full_path:find('Mods/Pokermon/assets/1x/', 1, true) then
                self.mobile = self.mobile or mobile_atlas(self)
                G[atlas_table_map[self.atlas_table]][self.key_noloc or self.key] = self.mobile
                return
            end
            """ + anchor, 1)
        # Recomputing dimensions during profile refresh would decode every sheet.
        data = data.replace(b'atlas.columns = atlas.image:getWidth() / atlas.px',
                            b'if not atlas.mobile then atlas.columns = atlas.image:getWidth() / atlas.px')
        data = data.replace(b'atlas.rows = atlas.image:getHeight() / atlas.py',
                            b'atlas.rows = atlas.image:getHeight() / atlas.py end')
        for axis in (b'x', b'y'):
            expr = b'c.' + axis + b' < 0 || c.' + axis + b' > 1'
            data = data.replace(expr, expr.replace(b'< 0', b'< 0.0') + b'.0')
    if name == 'assets/game.lua':
        data = data.replace(b'self.SETTINGS.GRAPHICS.texture_scaling = self.SETTINGS.GRAPHICS.texture_scaling or 2',
                            b'self.SETTINGS.GRAPHICS.texture_scaling = 1')
        data = data.replace(b"if G.SETTINGS.skip_splash == 'Yes' then", b'if true then -- Morphe: skip intro')
        # Mobile reuses tables on profile refresh. Build fresh vanilla pools before reinjection.
        for key in (b'SEALS', b'TAGS', b'STAKES', b'BLINDS', b'CARDS', b'CENTERS'):
            field = b'self.P_' + key
            data = data.replace(field + b' = ' + field + b' or {', field + b' = {')
        call = b'require "SMODS.preflight.loader".initSteamodded()'
        anchor = b'G.STAGE_OBJECT_INTERRUPT = false'
        data = data.replace(call, b'').replace(anchor, anchor + b'\n    ' + call, 1)
    return data


def stage(directory, target):
    with ZipFile(target, 'w') as bundle:
        for folder, filename, root in [
            ('Steamodded', 'smods-26.1223.0.zip', 'smods-26.1223.0/'),
            ('Pokermon', 'Pokermon-main.zip', 'Pokermon-main/'),
        ]:
            with ZipFile(directory / filename) as src:
                for name in src.namelist():
                    if name.endswith('/') or not name.startswith(root):
                        continue
                    relative = name[len(root):]
                    if any(part in ('', '.', '..') for part in relative.split('/')) or '\\' in relative:
                        raise ValueError(name)
                    bundle.writestr(f'Mods/{folder}/{relative}', src.read(name))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('apk', type=Path, help='AN1 1.9 APK')
    parser.add_argument('mods', type=Path, help='Directory containing the two mod ZIPs')
    parser.add_argument('output', type=Path, help='Unsigned catalog APK or standalone overlay ZIP')
    args = parser.parse_args()
    if args.output.with_suffix(".rules.csv").exists():
        parser.error("Choose an unused report path")
    if args.output.suffix not in ('.zip', '.apk') or args.output.exists():
        parser.error('Choose a new .apk or .zip file')
    with TemporaryDirectory(dir=args.output.parent) as temp:
        data = Path(temp) / 'data.zip'
        output = Path(temp) / 'overlay.zip'
        report = Path(temp) / 'rules.csv'
        stage(args.mods, data)
        with ZipFile(args.apk) as game, ZipFile(data) as mods, ZipFile(output, 'w', compression=8) as dest:
            if json.loads(mods.read('Mods/Pokermon/Pokermon.json'))['version'] != '3.9.2-1221a':
                raise ValueError('Expected Pokermon 3.9.2-1221a')
            with report.open('w', newline='') as stream:
                writer = csv.writer(stream)
                writer.writerow(['manifest', 'number', 'kind', 'target', 'matches', 'times'])
                catalog = args.output.suffix == '.apk'
                if catalog:
                    if 'assets/morphe-poke/main.lua' in game.namelist():
                        parser.error('Use the base Morphe build before Pokermon was added')
                    if b'morphe-pokermon.enabled' not in game.read('assets/main.lua'):
                        parser.error('Apply the updated In-game mods patch first')
                    if b'morphe_saves' not in game.read('assets/functions/UI_definitions.lua'):
                        parser.error('Apply Export and import saves for the Android reload bridge')
                compile_rules(game, mods, dest, writer, catalog)
        report.replace(args.output.with_suffix('.rules.csv'))
        output.replace(args.output)


if __name__ == '__main__':
    main()
