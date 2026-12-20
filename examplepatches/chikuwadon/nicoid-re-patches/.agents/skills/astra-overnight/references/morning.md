# In the morning

Report:
- The baseline and the best number, with the commit of the best.
- How many tries were kept, discarded and crashed.
- The changes that helped most, each with its number.
- `git diff --stat` from the start commit to the branch.

Then run the full test suite on the best commit, because the loop checked only one number. The user reviews and merges.
