# Pokyny pro agenty

## README
- README slouží k propagaci repa. Hlavní funkce (graf Hlídače shopů, ceníky benefitů, sdílení přes fxalza) mají vlastní sekce.
- Drobné úpravy (např. skrytí Alzee, rychlost animací, splash, okno s kódem AlzaPlus+) piš velmi stručně, jedním řádkem v sekci „Drobná vylepšení“. Nejsou důležité.
- Tabulku patchů mezi `PATCHES_START` a `PATCHES_END` generuje release, ručně ji neupravuj.

## Testování na telefonu
- Po `adb push` do `/sdcard/Download` soubor zaindexuj, jinak ho výběr souborů v Morphe neuvidí:
  `adb shell content call --uri content://media --method scan_file --arg /sdcard/Download/<soubor>`
- Nově přidaný lokální zdroj (`.mpp`) je v Morphe Manageru vypnutý. Před patchováním ho uživatel musí zapnout, jinak se jeho patche nenabídnou.
