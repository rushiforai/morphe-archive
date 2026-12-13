"""Pin only the instructions crossing the DEX 16-bit string index limit."""
PROMOTIONS = {'e/e/a/CacheFolders$Picker.smali': ['    const-string p1, '
                                     '"\\u4fdd\\u5b58\\u5148\\u3092\\u4f7f\\u7528\\u3067\\u304d\\u307e\\u305b\\u3093\\u3002\\u5225\\u306e\\u30d5\\u30a9\\u30eb\\u30c0\\u30fc\\u3092\\u9078\\u629e\\u3057\\u3066\\u304f\\u3060\\u3055\\u3044"'],
 'e/e/a/CacheFolders.smali': ['    const-string v2, "\\u4fdd\\u5b58\\u5148: "'],
 'e/e/a/Dev116.smali': ['    const-string v7, "\\u4fdd\\u5b58\\u5148: "'],
 'e/e/a/DownloadJobs115.smali': ['    const-string v0, "\\u4fdd\\u5b58\\u4e2d"',
                                 '    const-string p2, '
                                 '"\\u4fdd\\u5b58\\u5148\\u3092\\u958b\\u3051\\u307e\\u305b\\u3093"',
                                 '    const-string p2, '
                                 '"\\u4fdd\\u5b58\\u5148\\u306b\\u30d5\\u30a1\\u30a4\\u30eb\\u3092\\u4f5c\\u6210\\u3067\\u304d\\u307e\\u305b\\u3093"'],
 'e/e/a/DownloadUi115$Manager.smali': ['    const-string p1, "\\u4fdd\\u5b58\\u5148\\u3092\\u8868\\u793a"',
                                       '    const-string v0, "\\u4fdd\\u5b58\\u5148"'],
 'e/e/a/DownloadUi115.smali': ['    const-string p1, '
                               '"\\u4fdd\\u5b58\\u5148\\u3092\\u9078\\u629e\\u3067\\u304d\\u307e\\u305b\\u3093\\u3067\\u3057\\u305f"'],
 'e/e/a/Mp3Save213.smali': ['    const-string v0, "\\u4fdd\\u5b58\\u4e2d"'],
 'e/e/a/Mp3Save214.smali': ['    const-string v0, "\\u4fdd\\u5b58\\u4e2d"'],
 'e/e/a/NgCommentSettings$ListDialog.smali': ['    const-string v4, "\\u4fdd\\u5b58\\u4e2d\\u2026"'],
 'e/e/a/UiStrings.smali': ['    const-string v12, '
                           '"\\u4fdd\\u5b58\\u5148\\u3092\\u4f7f\\u7528\\u3067\\u304d\\u307e\\u305b\\u3093\\u3002\\u5225\\u306e\\u30d5\\u30a9\\u30eb\\u30c0\\u30fc\\u3092\\u9078\\u629e\\u3057\\u3066\\u304f\\u3060\\u3055\\u3044"',
                           '    const-string v13, "\\u4fdd\\u5b58\\u5148: "']}


def apply(root):
    for name, instructions in PROMOTIONS.items():
        path = root / 'helpers.mpe.src' / name
        raw = path.read_text()
        for old in instructions:
            if old not in raw:
                raise ValueError(name)
            raw = raw.replace(old,old.replace('const-string ', 'const-string/jumbo ',1),1)
        path.write_text(raw)
