# Netflix side-by-side clone startup crash (9.96.1, 74920)

Reproduced with the clone patch alone, so no other Netflix patch is involved.

1. `ClassNotFoundException: Invalid name: .lang.Threadjava` in `o.hxG.onCreate`. The app decodes strings
   with offsets taken from `getPackageName().length() - 18` and `codePointAt(16)`. The default clone name
   `com.netflix.mediaclient.x0r` is 27 characters, stock is 23. A 23-character name with `a` at index 16
   (tested: `com.netflix.mediaclienx`) removes this crash.
2. With that name it then fails in `o.ejF.d` (`o.ejH$a` is null) from `onActivityCreated`, so application
   startup skipped part of its setup. Cause not found. Candidates: the early return behind `o.ecC.b()`,
   or an integrity check reacting to the new signature or name.

The default name is unchanged because the clone still does not start.
Non-clone Netflix was not checked: the test phone holds a Play Store install that cannot be replaced
without erasing its data.
