import unittest
from pathlib import Path
from hooks240 import *
HERE=Path(__file__).resolve().parent
J=(HERE/"Polish240.java").read_text()
class Policy(unittest.TestCase):
    def test_setting(self):
        self.assertIn('getBoolean("nicoid_seek_timestamp",true)',J)
        self.assertIn("setDefaultValue(Boolean.TRUE)",J)
        self.assertIn("new CheckBoxPreference(a)",J)
        self.assertIn('types.put("nicoid_seek_timestamp","boolean")',J)
        self.assertIn("nicoid_group_205_10",J)
    def test_guard(self):
        call="    invoke-static {p0}, "+OWNER+"->hideSeek239(Landroid/view/View;)V"
        raw="    .registers 10\n"+call+"\n    return-void\n"+call+"\n    return-void\n"
        self.assertEqual(seek_guard(raw).count("->seekEnabled240"),1)
        with self.assertRaises(ValueError):seek_guard(raw.replace("registers 10","registers 11"))
    def test_decoder(self):
        raw="    .registers 11\n    invoke-static {v1, v2, v3, v4}, Landroid/graphics/BitmapFactory;->decodeByteArray([BIILandroid/graphics/BitmapFactory$Options;)Landroid/graphics/Bitmap;\n\n    move-result-object v0\n"
        self.assertIn("->markNetwork240",network(raw))
        with self.assertRaises(ValueError):network(raw.replace("move-result-object v0","move-result-object v1"))
    def test_labels(self):
        a='    if-eqz v0, :new_branch\n    const-string v1, ":new_branch"\n    :new_branch\n    return-void\n'
        b='    if-eqz v0, :cond_0\n    const-string v1, ":new_branch"\n    :cond_0\n    return-void\n'
        self.assertEqual(normalized_labels(a),normalized_labels(b))
        self.assertNotEqual(normalized_labels(a),normalized_labels(b.replace("v0","v2")))
        self.assertIn('":new_branch"',normalized_labels(a))
    def test_debug_label_same_pc(self):
        a='    if-eqz v0, :original_category_240\n    return-object v0\n    :original_category_240\n\n    .line 173\n    invoke-virtual {p0}, Landroid/preference/Preference;->getKey()Ljava/lang/String;\n'
        b='    if-eqz v0, :cond_0\n    return-object v0\n    .line 173\n    :cond_0\n    invoke-virtual {p0}, Landroid/preference/Preference;->getKey()Ljava/lang/String;\n'
        canonical=lambda body:normalized_debug_positions(normalized_labels(body))
        self.assertEqual(canonical(a),canonical(b))
        self.assertNotEqual(canonical(a),canonical(b.replace(".line 173",".line 174")))
        self.assertNotEqual(canonical(a),canonical(b.replace("{p0}","{v1}")))
        self.assertNotEqual(canonical(a),canonical(b.replace("return-object v0\n    .line 173"," .line 173\n    return-object v0")))
    def test_debug_does_not_cross_other_directives(self):
        a='    :cond_0\n    .local v0, "x":I\n    .line 173\n    return-void\n'
        b='    .line 173\n    .local v0, "x":I\n    :cond_0\n    return-void\n'
        self.assertNotEqual(normalized_debug_positions(a),normalized_debug_positions(b))
    def test_multiple_debug_records(self):
        a='    .line 173\n    :cond_0\n    .line 174\n    :goto_0\n    return-void\n'
        b='    :cond_0\n    :goto_0\n    .line 173\n    .line 174\n    return-void\n'
        self.assertEqual(normalized_debug_positions(a),normalized_debug_positions(b))
        self.assertNotEqual(normalized_debug_positions(a),normalized_debug_positions(b.replace(".line 173\n    .line 174",".line 174\n    .line 173")))
    def test_callback(self):
        source=(HERE/"stock_callback.smali").read_text()
        self.assertEqual(source.count(".field public "),3)
        self.assertIn("Ljava/lang/String;->equals",source)
        self.assertIn("->stockImage240",source)
        self.assertIn("->stockPlaceholder240",source)
        self.assertIn("->setVisibility(I)V",source)
        self.assertIn("->setTag(Ljava/lang/Object;)V",source)
        self.assertIn("view.getId()==0x7f0801b2",J)
        self.assertIn("WeakHashMap<Bitmap,Boolean>",J)
if __name__=="__main__":unittest.main()
