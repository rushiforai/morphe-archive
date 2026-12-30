---
patch: Translate posts and comments
capture:
  translate-comments:
    settings: {sync_up_translate_service: google, sync_up_translate_language: en}
    files: {sync_up_translate_keys: {sync_up_translate_google_key: sample-key}}
    open: https://www.reddit.com/r/SampleTrails/comments/smp023/_/
    # The Spanish reply's action bar is left open, so the button it was translated with shows.
    then: ["input swipe 624 1500 624 700 400", "tap: Die zweite", "tap: Translate this comment",
           "sleep 3", "tap: ¡Qué", "tap: Translate this comment", "sleep 3"]
    crop: [0, 0.41, 1, 0.71]
    wait: 4
pictures:
  - {shot: translate-comments.webp, caption: "Two comments translated through Google Cloud with the button under them, each naming the language it was in"}
settings:
  - screen: Translation
    where: Settings > Translation
notes:
  sync_up_translate_deepl_key: Kept out of Sync's own settings, so a backup never carries it.
  sync_up_translate_google_key: Kept out of Sync's own settings, so a backup never carries it.
  sync_up_translate_deepl_context: >-
    DeepL translates a comment against this without translating it, which helps a reply that is
    only a fragment. Nothing is sent with a post.
  sync_up_translate_deepl_instructions_on: >-
    Sent only for the languages DeepL accepts instructions for.
---

Translates a post or a comment where it stands, in place of the text rather than under it, on
the phone, through DeepL, or through Google Cloud. Nothing is translated until you ask.

## What it changes

### Where it is offered

- **Translate in the menus.** Sync's own translation was a paid feature waiting on a flag it is
  no longer given, so its *Translate* entries never appeared. They are back.
- **Any post with words in it**, from a feed or the comments screen, title as well as body.
  Sync offered this only for a post with a body, from the comments screen.
- **A button under each comment**, beside reply and the rest, themed as one of the app's own.
  The row is left as it was where translation is turned off.
- **A whole thread, or one conversation in it.** Sync's *Translate all* translates the same way,
  and a comment's menu offers the conversation under it. Comments that load afterwards are
  translated as they arrive.

### How it translates

- **On the phone by default.** ML Kit translates without sending the text anywhere. The first
  translation into a new language waits on a model of a few megabytes; the rest are quick.
- **DeepL and Google Cloud** with a key of your own. Every run of words in a post goes in one
  request, and DeepL's remaining allowance is shown against the key.
- **Markdown survives.** The text as written is translated a line at a time, with links,
  addresses, subreddit and user names, code, emotes, spoilers, and bold or italic marks held out
  and put back after.
- **Each comment's language is judged on its own.** One whose language cannot be told is left
  alone, and asking about it on its own offers to choose a language. Through DeepL or Google
  Cloud, the service works the language out where the phone cannot, which is every comment on a
  phone without Google Play services.

### What you see

- **The original is kept.** Asking again puts it back, and the entry says *Untranslate* while it
  would.
- **The line under the author** says which language it was translated from.
- **Translations are kept** for as long as the setting says, so reading a thread again does not
  pay for it twice.

<!-- settings -->

## Limits

- **The first translation on the phone needs a download** of the language model.
- **A line a service mangles is translated again in pieces**, which reads less well but cannot
  break a link.
