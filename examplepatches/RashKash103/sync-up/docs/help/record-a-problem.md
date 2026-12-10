# Recording a problem

When something goes wrong in Sync, a recording of what the app was doing at the time is often the only way to find out why. Sync Up can record what Sync and these patches log, and the screen if you want, while you make the problem happen. You then choose what to do with it.

Open it from **Settings → Record a problem**, or from **Report a Sync problem → Record it happening…** in any menu.

## Making a recording

1. Choose what goes with it:
   - **Record the screen** adds a video. It stops at 10 MB, which is about a minute, so get the problem ready before you start.
   - **Include my settings** adds a copy of your settings, cleaned as described below.
2. Tap **Start recording**. If you asked for the screen, Android asks first. The whole screen is recorded, so close anything private before you start. While it records, Sync shows your account names as `[you]`, and your keys and servers hidden, wherever it draws them. What you type is shown as you type it, in the field and in your keyboard's suggestions, so avoid typing anything private.
3. Leave Settings and make the problem happen.
4. Stop the recording with the floating **Stop** button, which sits on every Sync screen while recording and can be dragged out of the way. The notification and **Stop recording** under **Record a problem** work too.

> [!TIP]
> If the problem has only just happened, tap **Save what just happened** instead. It saves what Sync logged over the last few minutes, without recording again.

A recording stops by itself after ten minutes. If Sync closes while recording, it offers the recording the next time it opens, including what made it close.

## Glitches too quick to see

Some problems last a fraction of a second, such as a flicker or something drawn in the wrong place for a moment. Slowing the animations down makes them visible, both on the screen and in a recording.

1. Tap **Slow down animations**. It opens Developer options.
2. Set **Animator duration scale** to **5x** or **10x**.
3. Turn on **Show taps** as well, so that a recording shows where you touched.
4. Record the problem.
5. Put **Animator duration scale** back to **1x** afterwards. **Record a problem** offers to take you there while animations are still slowed down.

If Developer options are off, Sync Up says how to turn them on: tap **Build number** seven times in **About phone**.

## What happens to the recording

When it stops, Sync offers:

- **Open a report with it** saves the files to **Downloads/Sync Up** and opens a GitHub issue with the last errors already filled in. Attach the files there.
- **Share the files** hands them to another app.
- **Save to Downloads** saves them without opening a report.
- **Look at the log first** shows exactly what would be sent.
- **Throw it away** deletes it.

Nothing leaves your phone until you choose one of these. The last recording stays available from **Record a problem** until you throw it away or make another.

## What is taken out

A recording is cleaned before you see it. These are taken out:

- Your account names, and the tokens Sync signs in with.
- The client ID, API keys, passwords, passphrases, and certificates you have set.
- The addresses of servers you run, such as your own Kittygram, Shitter, or Rimgo instance, which become `[your server]`.
- Anything shaped like a credential: authorisation headers, tokens in addresses, email addresses, and addresses on your own network.

In the settings copy, tags, paints, filters, friends, drafts, and the subreddits you have opened are counted rather than listed. File paths, folders, and your country only say whether they are set.

> [!IMPORTANT]
> The log does include the addresses of the posts, comments, and subreddits you opened while recording, because those are usually what the problem is about. Check it with **Look at the log first** if you are unsure.
