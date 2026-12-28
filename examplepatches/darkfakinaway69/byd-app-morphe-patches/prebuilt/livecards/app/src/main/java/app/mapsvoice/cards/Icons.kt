package app.mapsvoice.cards

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/** The few Material icons the cards use (Apache 2.0), as paths: the icon library would be far larger. */
internal object Icons {
    val Car = icon("M18.92,6.01C18.72,5.42 18.16,5 17.5,5h-11c-0.66,0 -1.21,0.42 -1.42,1.01L3,12v8c0,0.55 0.45,1 1,1h1c0.55,0 1,-0.45 1,-1v-1h12v1c0,0.55 0.45,1 1,1h1c0.55,0 1,-0.45 1,-1v-8l-2.08,-5.99zM6.5,16c-0.83,0 -1.5,-0.67 -1.5,-1.5S5.67,13 6.5,13s1.5,0.67 1.5,1.5S7.33,16 6.5,16zM17.5,16c-0.83,0 -1.5,-0.67 -1.5,-1.5s0.67,-1.5 1.5,-1.5 1.5,0.67 1.5,1.5 -0.67,1.5 -1.5,1.5zM5,11l1.5,-4.5h11L19,11L5,11z")
    val Bolt = icon("M11,21h-1l1,-7H7.5c-0.58,0 -0.57,-0.32 -0.38,-0.66 0.19,-0.34 0.05,-0.08 0.07,-0.12C8.48,10.94 10.42,7.54 13,3h1l-1,7h3.5c0.49,0 0.56,0.33 0.47,0.51l-0.07,0.15C12.96,17.55 11,21 11,21z")
    // A solid pump with a small window and its hose (owner, 2026-12-21: easier to notice at a glance than the outline).
    val Fuel = icon("M6,3h6a2,2 0 0 1 2,2v16H4V5a2,2 0 0 1 2,-2zM6.5,5.5v4h5v-4z", "M14,10h1.6a2,2 0 0 1 2,2v5a1,1 0 0 0 2,0V8.6L17.3,6.3 18.7,4.9 21,7.2c0.4,0.4 0.6,0.9 0.6,1.4V17a3,3 0 0 1 -6,0v-5H14z")
    /** A wheel with its tyre, from the side. */
    val Tyre = icon("M12,2a10,10 0 1 0 0,20a10,10 0 1 0 0,-20zM12,6a6,6 0 1 1 0,12a6,6 0 1 1 0,-12z", "M12,9.5a2.5,2.5 0 1 0 0,5a2.5,2.5 0 1 0 0,-5z")
    val Close = icon("M19,6.41L17.59,5 12,10.59 6.41,5 5,6.41 10.59,12 5,17.59 6.41,19 12,13.41 17.59,19 19,17.59 13.41,12z")
    val Open = icon("M19,19H5V5h7V3H5c-1.11,0 -2,0.9 -2,2v14c0,1.1 0.89,2 2,2h14c1.1,0 2,-0.9 2,-2v-7h-2v7zM14,3v2h3.59l-9.83,9.83 1.41,1.41L19,6.41V10h2V3h-7z")

    /** Two cards, one above the other: shows the other Live card too. */
    val Split = icon("M18,4v5H6V4H18 M18,2H6C4.9,2 4,2.9 4,4v5c0,1.1 0.9,2 2,2h12c1.1,0 2,-0.9 2,-2V4C20,2.9 19.1,2 18,2L18,2z M18,15v5H6v-5H18 M18,13H6c-1.1,0 -2,0.9 -2,2v5c0,1.1 0.9,2 2,2h12c1.1,0 2,-0.9 2,-2v-5C20,13.9 19.1,13 18,13L18,13z")

    val Check = icon("M9,16.17L4.83,12l-1.42,1.41L9,19 21,7l-1.41,-1.41z")
    val Back = icon("M20,11H7.83l5.59,-5.59L12,4l-8,8 8,8 1.41,-1.41L7.83,13H20v-2z")

    val Up = icon("M4,12l1.41,1.41L11,7.83V20h2V7.83l5.58,5.59L20,12l-8,-8 -8,8z")
    val Down = icon("M20,12l-1.41,-1.41L13,16.17V4h-2v12.17l-5.58,-5.59L4,12l8,8 8,-8z")

    private fun icon(path: String) = ImageVector.Builder(
        defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f,
    ).addPath(PathParser().parsePathString(path).toNodes(), fill = SolidColor(Color.Black)).build()

    /** An icon of a body with holes in it ([body], even-odd) and a second part ([part]). */
    private fun icon(body: String, part: String) = ImageVector.Builder(
        defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f,
    ).addPath(PathParser().parsePathString(body).toNodes(), fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd)
        .addPath(PathParser().parsePathString(part).toNodes(), fill = SolidColor(Color.Black)).build()
}
