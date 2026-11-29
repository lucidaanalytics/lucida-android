package com.lucida.compose

import androidx.compose.ui.Modifier
import com.lucida.core.AutocaptureTag
import com.lucida.core.AutocaptureTags
import com.lucida.core.MaskRect

/**
 * Names this composable in `$autocapture` (and `$rageclick`) taps. [props] leave the device only for keys in
 * `AutocaptureConfig.propsAllowList`. Taps are read by the lucida-android window adapter, so nothing is consumed here.
 */
fun Modifier.lucidaAutocapture(name: String, props: Map<String, String> = emptyMap()): Modifier = tag { AutocaptureTag(it, name, props) }

/** Same as [lucidaAutocapture] with no extra props. */
fun Modifier.lucidaLabel(name: String): Modifier = lucidaAutocapture(name)

/** Taps on this composable (and anything inside it) are never autocaptured. */
fun Modifier.lucidaNoCapture(): Modifier = tag { AutocaptureTag(it, noCapture = true) }

/** Taps here still send `$autocapture` but never count toward `$rageclick` (steppers, counters, games). */
fun Modifier.lucidaNoRageTap(): Modifier = tag { AutocaptureTag(it, noRageTap = true) }

private fun Modifier.tag(make: (MaskRect) -> AutocaptureTag): Modifier =
    screenRegion(AutocaptureTags::remove) { owner, r -> AutocaptureTags.set(owner, make(r)) }
