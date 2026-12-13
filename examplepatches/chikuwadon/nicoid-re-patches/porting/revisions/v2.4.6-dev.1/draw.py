"""Keep render order and expiration boundaries while avoiding transient list views."""
from itertools import product


def once(text, old, new):
    if text.count(old) != 1:
        raise ValueError("Unexpected draw input: " + old)
    return text.replace(old, new)


def apply(root):
    pkg = root / 'helpers.mpe.src/e/e/a'
    live = pkg / 'NicoliveCommentsView.smali'
    video = pkg / 'ScrollingTimeline267.smali'
    text = live.read_text()
    start = text.index('.method protected onDraw(')
    end = text.index('.end method', start)
    original = text[start:end]
    # v19/20/21 are read index, survivor count and original list size.
    # p0 and p1 are still accessed only by range or /from16 operations.
    body = once(original, '.registers 21', '.registers 24')
    body = once(body, """    invoke-virtual {v8}, Ljava/util/ArrayList;->iterator()Ljava/util/Iterator;

    move-result-object v8

    :cond_35
    :goto_35
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    move-result v9

    if-nez v9, :cond_47""", """    invoke-virtual {v8}, Ljava/util/ArrayList;->size()I
    move-result v21
    const/16 v19, -0x1
    const/16 v20, 0x0

    :cond_35
    :goto_35
    add-int/lit8 v19, v19, 0x1
    move/from16 v9, v19
    move/from16 v10, v21
    if-lt v9, v10, :cond_47

    move/from16 v11, v20
    :trim
    if-le v10, v11, :trimmed
    add-int/lit8 v10, v10, -0x1
    invoke-virtual {v8, v10}, Ljava/util/ArrayList;->remove(I)Ljava/lang/Object;
    goto :trim
    :trimmed""")
    body = once(body, 'invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;',
                'invoke-virtual {v8, v9}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;')
    body = once(body, """    if-lez v12, :cond_59

    invoke-interface {v8}, Ljava/util/Iterator;->remove()V

    goto :goto_35

    :cond_59""", """    if-gtz v12, :goto_35
    move/from16 v12, v19
    move/from16 v13, v20
    if-eq v12, v13, :kept
    invoke-virtual {v8, v13, v9}, Ljava/util/ArrayList;->set(ILjava/lang/Object;)Ljava/lang/Object;
    :kept
    add-int/lit8 v20, v20, 0x1""")
    if 'Iterator;' in body or body[body.index('    cmp-long v12, v10, v3'):] != original[original.index('    cmp-long v12, v10, v3'):]:
        raise ValueError("Unexpected live drawing changes")
    # Video already compacts survivors. Keep bulk clear for batches.
    before = video.read_text()
    call = '    invoke-virtual {p2, p3, p1}, Ljava/util/ArrayList;->subList(II)Ljava/util/List;'
    after = once(before, call, """    add-int/lit8 v0, p1, -0x1
    if-ne v0, p3, :batch
    invoke-virtual {p2, p3}, Ljava/util/ArrayList;->remove(I)Ljava/lang/Object;
    goto :cond_49
    :batch
""" + call)
    test_expiration()
    live.write_text(text[:start] + body + text[end:])
    video.write_text(after)


def test_expiration():
    # Negative age is queued. Ages zero and duration are drawn inclusively.
    for n in range(7):
        for ages in product((-1, 0, 5, 6), repeat=n):
            items = list(enumerate(ages))
            original = items.copy()
            drawn = []
            kept = 0
            for read in range(n):
                item = items[read]
                if item[1] > 5:
                    continue
                if read != kept:
                    items[kept] = item
                kept += 1
                if item[1] >= 0:
                    drawn.append(item)
            for i in range(n - 1, kept - 1, -1):
                items.pop(i)
            if items != [x for x in original if x[1] <= 5] or drawn != [x for x in original if 0 <= x[1] <= 5]:
                raise AssertionError(ages)
            video = original.copy()
            if kept == n - 1:
                video.pop(kept)
            else:
                del video[kept:]
            if video != original[:kept]:
                raise AssertionError(ages)
