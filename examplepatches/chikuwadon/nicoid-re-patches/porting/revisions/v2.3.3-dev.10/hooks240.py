import re
OWNER="Le/e/a/FlatUi191;"
def one(raw,old,new):
    if raw.count(old)!=1:raise ValueError("Missing/ambiguous anchor: "+old)
    return raw.replace(old,new,1)
def before_return(body,call):
    return one(body,"    return-void\n",call+"\n\n    return-void\n")
def seek_guard(body):
    pat=re.compile(r"(?m)^    invoke-static(?:/range)? \{p0(?: \.\. p0)?\}, "+re.escape(OWNER+"->hideSeek239(Landroid/view/View;)V")+r"$")
    hits=list(pat.finditer(body))
    if len(hits)!=2 or ".registers 10\n" not in body:raise ValueError("Unexpected seek ABI")
    pos=hits[0].end()
    return body[:pos]+"\n\n    invoke-static/range {p0 .. p0}, "+OWNER+"->seekEnabled240(Landroid/view/View;)Z\n\n    move-result v0\n\n    if-nez v0, :seek_enabled_240\n\n    return-void\n\n    :seek_enabled_240"+body[pos:]
def category(body):
    return one(body,"    .registers 10\n","    .registers 10\n\n    invoke-static/range {p0 .. p0}, "+OWNER+"->seekCategory240(Landroid/preference/Preference;)[I\n\n    move-result-object v0\n\n    if-eqz v0, :original_category_240\n\n    return-object v0\n\n    :original_category_240\n")
def language(body):
    pat=re.compile(r"(?m)^    invoke-static(?:/range)? \{p0(?: \.\. p0)?\}, Le/e/a/PopupCorners221;->install\(Landroid/preference/PreferenceActivity;\)V$")
    hits=list(pat.finditer(body))
    if len(hits)!=1:raise ValueError("Unexpected language hook")
    pos=hits[0].end()
    return body[:pos]+"\n\n    invoke-static/range {p0 .. p0}, "+OWNER+"->seekSetting240(Landroid/preference/PreferenceActivity;)V"+body[pos:]
def network(body):
    pattern=re.compile(r"(?m)^    invoke-static(?:/range)? \{[^}]+\}, Landroid/graphics/BitmapFactory;->decodeByteArray\(\[BIILandroid/graphics/BitmapFactory\$Options;\)Landroid/graphics/Bitmap;\n\s*\n    move-result-object (v\d+)$")
    hits=list(pattern.finditer(body))
    if len(hits)!=1 or hits[0][1]!="v0" or ".registers 11\n" not in body:raise ValueError("Unexpected stock network decoder")
    pos=hits[0].end()
    return body[:pos]+"\n\n    invoke-static {v0}, "+OWNER+"->markNetwork240(Landroid/graphics/Bitmap;)V"+body[pos:]

def normalized_labels(body):
    # Rename declared labels only, in declaration order. Preserve every
    # instruction/operand, branch relationship, annotation, and literal.
    declared=re.findall(r"(?m)^[ \t]*(:[A-Za-z_][A-Za-z0-9_$]*)[ \t]*$",body)
    if len(set(declared))!=len(declared):raise ValueError("Duplicate label")
    mapping={name:":stable_label_"+str(i) for i,name in enumerate(declared)}
    if not mapping:return body
    token=re.compile(r'"(?:\\.|[^"\\])*"|#[^\n]*|(?<![\w$])(?::[A-Za-z_][A-Za-z0-9_$]*)')
    return token.sub(lambda m:mapping.get(m[0],m[0]),body)


def normalized_debug_positions(body):
    """Canonicalize only adjacent label/line directives at the same DEX PC.

    Neither directive emits an instruction. Preserve the order of line records
    relative to other line records, and labels relative to other labels.
    Never cross an instruction, catch, payload or other debug directive.
    """
    label=re.compile(r"^[ \t]*:[A-Za-z_][A-Za-z0-9_$]*[ \t]*$")
    line=re.compile(r"^[ \t]*\.line [0-9]+[ \t]*$")
    lines=body.splitlines()
    result=[]
    pending=[]
    def flush():
        if not pending:return
        labels=[x for x in pending if label.fullmatch(x)]
        records=[x for x in pending if line.fullmatch(x)]
        if labels and records:
            result.extend(labels)
            result.extend(records)
        else:
            result.extend(pending)
        pending.clear()
    for item in lines:
        if not item.strip():
            # Blank lines do not advance PC; the previous comparator already
            # ignores whitespace-only separators.
            continue
        if label.fullmatch(item) or line.fullmatch(item):
            pending.append(item)
        else:
            flush()
            result.append(item)
    flush()
    return "\n".join(result)+("\n" if body.endswith("\n") else "")
