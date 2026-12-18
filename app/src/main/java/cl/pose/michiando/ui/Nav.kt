package cl.pose.michiando.ui

import androidx.compose.runtime.mutableStateListOf

sealed interface Screen {
    data class Garden(val highlight: String? = null) : Screen
    data object Album : Screen
    data object Map : Screen
    data class Camera(val targetCatId: String? = null) : Screen
    data object Catch : Screen
    data class CatProfile(val id: String) : Screen
    data class Photos(val catId: String, val index: Int) : Screen
    /** Optional extra shots of one cat for the future 3d model. [toGarden]: finish in the garden (fresh catch). */
    data class Scan(val catId: String, val toGarden: Boolean = false) : Screen

    val isTab: Boolean get() = this is Garden || this == Album || this == Map
}

/** Tiny back stack. Tabs are roots; everything else stacks on top. */
class Nav {
    val stack = mutableStateListOf<Screen>(Screen.Garden())
    val current: Screen get() = stack.last()

    fun push(s: Screen) {
        stack.add(s)
    }

    fun pop(): Boolean {
        if (stack.size > 1) {
            stack.removeAt(stack.lastIndex)
            return true
        }
        if (stack.last() !is Screen.Garden) {
            stack[0] = Screen.Garden()
            return true
        }
        return false
    }

    fun tab(s: Screen) {
        stack.clear()
        stack.add(s)
    }

    /** Replace the top screen (e.g. camera -> catch result). */
    fun replace(s: Screen) {
        stack[stack.lastIndex] = s
    }

    /** Drop screens above (and including) the first camera/catch screen, then push [s]. */
    fun finishCatch(s: Screen) {
        val i = stack.indexOfFirst { it is Screen.Camera || it == Screen.Catch }
        if (i >= 0) while (stack.size > i) stack.removeAt(stack.lastIndex)
        if (s.isTab) tab(s) else if (stack.lastOrNull() != s) push(s)
    }
}
