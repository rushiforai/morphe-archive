from pathlib import Path
import sys
r=Path(sys.argv[1]);p=r/'smali/bui.smali';s=p.read_text(encoding='utf-8')
needle='    invoke-virtual/range {v2 .. v9}, Lbui;->F1(ILjava/lang/String;Ljava/lang/String;ZLhd0;ZLuw3;)Ljava/lang/Object;'
assert s.count(needle)==1 and 'Lhaodh/ReaderPreview;' not in s
s=s.replace(needle,'    invoke-static {v2, v3, v7}, Lhaodh/ReaderPreview;->publish(Lbui;ILhd0;)V\n\n'+needle)
p.write_text(s,encoding='utf-8')
(r/'smali/haodh/ReaderPreview.smali').write_bytes((Path(__file__).parent/'ReaderPreview.smali').read_bytes())
