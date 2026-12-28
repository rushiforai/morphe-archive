# Menu/command motion rev3 (dev.15)
Scope: playback menu 17 rows, composer 2 controls, auxiliary save arrow. Existing click dispatch, labels, setSelected, action colors, layout, Glass backdrop/tone/blur/density, seekbar/player data and permissions unchanged. No network or account mutations in author fixtures.

|Source|Role|Adopted behavior / boundary|
|---|---:|---|
|Cache|1|cloud static, arrow down; check only true completion|
|Speed|2|original meter/ticks/pivot static, needle rotates; confirmed text update|
|Background|3|bounded headphone deformation; old actual target|
|Popup|4|original outer window fixed, inner moves/shrinks; actual popup return baseline1 reverses direction|
|Mylist|5|original folder fixed, plus expansion; only true result check|
|Watch later|6|original clock outline fixed, hands rotate; only true result check|
|Playlist|7|list row and plus motion; only true result check|
|Share|8|original connected nodes shift; no inferred external success|
|Copy|9|rectangles shift; check only confirmed actual clipboard write|
|External|10|launch box fixed, outward arrow; no inferred external success|
|Save|11|downward icon movement; only actual completed result|
|Send|12|plane diagonal; accepted submit before busy disable; check only accepted response|
|Auxiliary save arrow|14|existing chevron horizontal, separate auxiliary role|
|Quality|15|original outline deformation; actual label changes immediately. Numerical text crossfade **not implemented**: duplicating/interpolating real changing TextView state risks stale value/readability/layout; device refinement.|
|Cast|16|original screen fixed, both arcs staggered pulse; real selected state|
|Ambient|17|original radial center/rays motion; no persistent ON face; actual state/icon tint|
|Comment display|18|bounded speech-bubble elastic deformation; no persistent ON face|
|Loop|19|original paired route arrows move; no persistent ON face; real repeat state|
|Fullscreen|20|original four corners move in/out; native counterpart actual mode|
|Command|22|opening and closing actual dialog rotate original dropdown, no loop|
|Shared TAG|33|105 ms state interpolation; no success pulse, lead-owned draw|

Existing white/dark-neutral rounded pressure feedback and disabled/accessibility states stay. Three requested ON toggle backgrounds are transparent not just initially but on legacy menuGlass refresh. Other state and action accents remain. Original Glyph Smali packed-switch and path float arrays cross-checked; speed pivot explicitly restored. No Bitmap, snapshot, infinite repeat, per-frame settings/IPC; reusable Rect and weak owners, stop on detach, rebind, offscreen, and visibility. Rest glyph immutable; actual runtime rendering/physical FPS not claimed.

- Four exact TLS owners (change.py): PlayerPanel310 style/composer/bind, CenteredSend, PlayerPanel311 State refresh/click, CommandPanel311 actual show. Root/dispatch/actual action behavior unchanged.
- Actual dev.15 ABI/API28 ECJ pass; Google Smali3.0.10 isolated hook assembly pass; 22,352 B isolated DEX, Java 11 JVM classfiles 39,928 B including existing NeutralHighlight (not installed APK delta).
- tests/motion_menu.py <canonical compiled classes> <ecj.jar>: 692 actual production-class assertions, 31 roles and state reverse/clip/disabled/no-op/reduced/detach, bounds/level/tint/aux/callback, accepted send while busy, both theme repeated neutral styling, component Canvas path invocation, positive actual success ticket plus wrong role/video/host/epoch/reparent/detach/dispatch/duplicate rejection, command real open/close. Synthetic Android boundary, no device FPS.
- tests/menu_bindings.py <final TLS disassembly root>: 16 actual caller/route checks. Integration QA on actual MPP/APK separate.
- Actual cache/save/registration/copy/comment completion hooks belong motion_results lane. This lane provides strict ticket/renderer and never infers success from click/dialog dismissal or loading.
