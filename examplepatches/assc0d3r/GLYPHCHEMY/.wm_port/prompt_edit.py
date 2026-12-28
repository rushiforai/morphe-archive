import io, os, sys
root = r"C:/Users/80U2N3 53N7IN3L/.copilot/copilot-worktrees/118ae4d9276f2b816f097515b940c4ccc55aac9683c9d220/assc0d3r-refactored-journey"
full = os.path.join(root, "extension/extensions/extension/src/main/java/dev/arch/gboardairewrite/PromptConfigStore.java")
with io.open(full, "r", encoding="utf-8", newline="") as h:
    text = h.read()
nl = "\r\n" if "\r\n" in text else "\n"
old = nl.join([
"        List<PresetPrompt> list = new ArrayList<PresetPrompt>(6);"
])
new = nl.join([
"        List<PresetPrompt> list = new ArrayList<PresetPrompt>(7);"
])
if old not in text:
    print("missing capacity"); sys.exit(1)
text = text.replace(old, new, 1)
old2 = nl.join([
'        list.add(new PresetPrompt(',
'                "translate",',
'                "Translate (" + translateLang + ")",',
'                "Translate this naturally into " + translateLang + "."));'
])
new2 = nl.join([
'        list.add(new PresetPrompt(',
'                "emoji",',
'                "Emoji",',
'                "Rewrite the message as fitting emojis or add expressive emojis that keep the meaning clear."));',
'        list.add(new PresetPrompt(',
'                "translate",',
'                "Translate (" + translateLang + ")",',
'                "Translate this naturally into " + translateLang + "."));'
])
if old2 not in text:
    print("missing translate preset"); sys.exit(1)
text = text.replace(old2, new2, 1)
with io.open(full, "w", encoding="utf-8", newline="") as h:
    h.write(text)
print("patched PromptConfigStore")
