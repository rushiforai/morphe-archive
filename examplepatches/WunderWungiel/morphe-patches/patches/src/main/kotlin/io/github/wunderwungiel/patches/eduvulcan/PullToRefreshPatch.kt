package io.github.wunderwungiel.patches.eduvulcan

import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import io.github.wunderwungiel.patches.shared.native.NativeLibraries
import io.github.wunderwungiel.patches.shared.native.arm64Only

@Suppress("unused")
val pullToRefreshPatch = patch(
    name = "Add pull-to-refresh",
    description = "Adds pulling down to refresh Messages, Attendance (week), school announcements, Grades, Homework, Exams, praises/remarks, Calendar and lesson plan.",
    default = true,
) {
    compatibleWith(EduVulcanBuild.compatibility)
    availability(arm64Only)
    execute {
        EduVulcanBuild.validate(packageMetadata)
        EduVulcanBuild.patchNative(resourceFile(EduVulcanBuild.nativePath), RefreshEdits::apply)
        NativeLibraries.otherAbiDirectories(EduVulcanBuild.nativePath, listApkEntries("lib/"), resourceFile("lib")).forEach { deleteResource(it) }
    }
}
