package io.github.wunderwungiel.patches.eduvulcan

import app.morphe.patcher.patch.rawResourcePatch

@Suppress("unused")
val pullToRefreshPatch = rawResourcePatch(
    name = "Add pull-to-refresh",
    description = "Pull down to refresh Messages, Attendance (week), school announcements, Grades, Homework, Exams, praises/remarks, Calendar and lesson plan.",
    default = true,
) {
    compatibleWith(EduVulcanBuild.compatibility)
    execute {
        EduVulcanBuild.validate(packageMetadata)
        EduVulcanBuild.patchNative(get(EduVulcanBuild.nativePath), RefreshEdits::apply)
    }
}
