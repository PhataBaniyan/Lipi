package com.allient.lipi

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

/**
 * The motion language of DESIGN.md ("ink draws, paper lands"), read from the theme's
 * [MotionScheme]: screens ask for a spec by intent instead of looking it up themselves.
 *
 * - [defaultSpatial] for moves and morphs (a panel entering, a selection changing shape),
 * - [fastEffects] for fades and tints (a colour or alpha settling),
 * - [slowSpatial] only for hero moments (the first-run writing gesture, the New-note preview).
 *
 * Reduced motion needs no branch here: Compose's frame clock applies the system animation
 * duration scale to every animation, so with animations turned off these specs collapse to a
 * snap without the app doing anything.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
object FolioMotion {
    @Composable
    fun <T> defaultSpatial(): FiniteAnimationSpec<T> = MaterialTheme.motionScheme.defaultSpatialSpec()

    @Composable
    fun <T> fastSpatial(): FiniteAnimationSpec<T> = MaterialTheme.motionScheme.fastSpatialSpec()

    @Composable
    fun <T> slowSpatial(): FiniteAnimationSpec<T> = MaterialTheme.motionScheme.slowSpatialSpec()

    @Composable
    fun <T> defaultEffects(): FiniteAnimationSpec<T> = MaterialTheme.motionScheme.defaultEffectsSpec()

    @Composable
    fun <T> fastEffects(): FiniteAnimationSpec<T> = MaterialTheme.motionScheme.fastEffectsSpec()

    @Composable
    fun <T> slowEffects(): FiniteAnimationSpec<T> = MaterialTheme.motionScheme.slowEffectsSpec()
}
