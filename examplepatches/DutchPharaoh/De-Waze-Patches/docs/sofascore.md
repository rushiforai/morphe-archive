# Sofascore: how the patches work

Developer notes, back to [README](../README.md).

Since 26.11.23 the standings tab is drawn with Compose. Its table (`jmm.invoke` in 26.11.23) computes `showLogo = maxWidth >= 580.dp`; the patch changes that `580f` into `0f`, so the rows show the logo and the header keeps the 32dp for it. The method is found by the `580f` literal followed by the `Dp` compare and `if-ltz`.

Other screens still use the older view-based table. There the row binder (`ha9.F` in 26.11.23) loads the logo with a static `(ImageView, int)` call and then, in the full and form views, calls `logo.setVisibility(GONE)`. The patch sets the logo back to `VISIBLE` right after both of those calls. The header binder (`ha9.E`) makes the team-name column `logoSpace + 108` dp wide, where `logoSpace` is 32 only in the compact view; the patch replaces that sum with the constant 140, so the columns line up. Both methods are found by their shape (static, parameter types) and a string (`"OTL"` for the row, `"#"` for the header), and the patch fails if it does not find exactly two GONE calls and one `+108`.

For the goal difference, the patch removes the `column == SCORE_DIFF -> skip` branch in the method that builds the column lists (`nnm.invokeSuspend` in 26.11.23), found by its `Set.contains` / `if-eq` instruction pattern and the strings `" - "`, `"AFC East"` and `"NFC West"`.

On a very narrow screen with many columns, the logo takes 32dp from the team name; the team name keeps its minimum width of 108dp.

Column titles are kept on one line in the Compose table of the standings tab (`tmm.c` in 26.11.23) by setting `softWrap = false`, `maxLines = 1` and an auto-size of 6–12sp on the title `Text`.
