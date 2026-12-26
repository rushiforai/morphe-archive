package io.github.wunderwungiel.patches.eduvulcan

import app.morphe.patcher.patch.rawResourcePatch
import io.github.wunderwungiel.patches.shared.native.NativeLibraries
import io.github.wunderwungiel.patches.shared.native.arm64Only

@Suppress("unused")
val pullToRefreshPatch = rawResourcePatch(
    name = "Add pull-to-refresh",
    description = "Pull down to refresh Messages, Attendance (week), school announcements, Grades, Homework, Exams, praises/remarks, Calendar and lesson plan.",
    default = true,
) {
    compatibleWith(EduVulcanBuild.compatibility)
    availability(arm64Only)
    execute {
        EduVulcanBuild.validate(packageMetadata)
        EduVulcanBuild.patchNative(get(EduVulcanBuild.nativePath), RefreshEdits::apply)
        NativeLibraries.otherAbiDirectories(EduVulcanBuild.nativePath, listApkEntries("lib/"), get("lib")).forEach { delete(it) }
    }
}
