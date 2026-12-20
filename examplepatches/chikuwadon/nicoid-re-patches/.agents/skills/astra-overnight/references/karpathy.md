# Source and Karpathy's words

Adapted from Andrej Karpathy's [autoresearch](https://github.com/karpathy/autoresearch) `program.md` (MIT, per its README). His version tunes a model's training script. This one works for any project where one command prints one number.

Karpathy: "a user might leave you running while they sleep. If each experiment takes you ~5 minutes then you can run approx 12/hour, for a total of about 100 over the duration of the average human sleep."

## The loop

4. Run the metric command with all output going to `run.log`. Karpathy: "do NOT use tee or let output flood your context".

- **Simpler wins.** Karpathy: "A small improvement that adds ugly complexity is not worth it. Conversely, removing something and getting equal or better results is a great outcome". An equal number with less code: keep.

## Don't stop to ask

Karpathy: "do NOT pause to ask the human if you should continue." and "The human might be asleep". Out of ideas? Re-read the files in scope, combine two near misses, try a bolder change.
