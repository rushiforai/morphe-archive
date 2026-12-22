// What the decision model is asked about a finished reply, and what the writing model is told.

export const FOOTER_QUESTION = {
  instructions:
    'earlier_reply_endings are the last part of the previous replies of one roleplay story, oldest first. new_reply_ending is the last part of the reply the story just finished. Many stories end every reply with a footer: a recurring block in a fixed format, such as a status panel, a stats table, an info box, or a list of choices. Is the footer of new_reply cut off?',
  criteria: {
    true: 'The earlier replies end with a recurring footer in a fixed format, and new_reply_ending lacks that footer or stops partway through it, such as in the middle of a line, a field, or a closing fence.',
    false:
      'The earlier replies end with no recurring footer, or new_reply_ending ends with a complete footer in the same format as theirs.',
  },
};

export const WRITER_INSTRUCTION = `You complete a reply of a roleplay story whose ending was cut off by the length limit.

The earlier replies of the story end with a footer: a recurring block in a fixed format, such as a status panel. The new reply's footer is missing or stops partway.

Write only the text that comes right after the new reply's last character:
- If the new reply stops in the middle of a sentence before its footer, finish that sentence in a few words.
- Then write the rest of the footer, or the whole footer if none of it is there, in exactly the format of the earlier footers: the same labels, order, symbols, line breaks, and fences.
- Fill in its values from what happened in the new reply, carrying over from the latest earlier footer what the reply did not change.
- If the new reply stops partway through a line of the footer, continue that line from its last character without repeating it.

Answer with the continuation only, in the language of the story: no commentary, no quotes, no code fence around your answer. If the new reply already ends with a complete footer, answer with exactly NONE.`;
