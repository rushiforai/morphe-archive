"""Keep remote refresh offset in the same coordinate system as setSelectionFromTop."""
import re

def patch_start(body):
    if ".registers 11\n" not in body or body.count("->top:I")!=2 or body.count("->getTop()I")!=1:
        raise ValueError("Unexpected remote refresh capture ABI")
    # Only the nonempty-list branch has a child coordinate. The zero-child
    # and explicit SearchSwipe top branches must continue to store zero.
    pattern=r"(?m)^    invoke-virtual \{v2\}, Landroid/view/View;->getTop\(\)I\n\n    move-result v2\n\n(?=    goto)"
    matches=list(re.finditer(pattern,body))
    if len(matches)!=1:
        raise ValueError("Unexpected remote refresh top anchor")
    m=matches[0]
    insert=("    iget-object v3, v0, Le/e/a/Refresh192$Session;->list:Landroid/widget/ListView;\n\n"
            "    invoke-virtual {v3}, Landroid/widget/ListView;->getListPaddingTop()I\n\n"
            "    move-result v3\n\n"
            "    sub-int/2addr v2, v3\n\n")
    if "getListPaddingTop()I" in body:
        raise ValueError("Remote refresh already migrated")
    return body[:m.end()]+insert+body[m.end():]

def test():
    fixture=(".method public static start(Ljava/lang/Object;Ljava/lang/Object;)V\n"
             "    .registers 11\n\n"
             "    invoke-virtual {v2}, Landroid/view/View;->getTop()I\n\n"
             "    move-result v2\n\n"
             "    goto :goto_0\n\n"
             "    :cond_2\n    const/4 v2, 0x0\n\n"
             "    :goto_0\n    iput v2, v0, Le/e/a/Refresh192$Session;->top:I\n\n"
             "    iput v1, v0, Le/e/a/Refresh192$Session;->top:I\n"
             "    return-void\n.end method")
    after=patch_start(fixture)
    assert after.count("->getListPaddingTop()I")==1
    assert "sub-int/2addr v2, v3\n\n    goto :goto_0" in after
    assert ":cond_2\n    const/4 v2, 0x0" in after
    for bad in (after,fixture.replace(".registers 11",".registers 12"),fixture.replace("move-result v2","move-result v4")):
        try:patch_start(bad)
        except ValueError:pass
        else:raise AssertionError("Unexpected capture accepted")
    print("PASS remote refresh top-offset hook and negative controls")
if __name__=="__main__":test()
