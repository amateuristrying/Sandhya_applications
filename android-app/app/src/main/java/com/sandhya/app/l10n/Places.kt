package com.sandhya.app.l10n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.sandhya.app.astro.Place

@Composable
@ReadOnlyComposable
fun placeName(p: Place): String = p.nameLoc.str()

@Composable
@ReadOnlyComposable
fun placeRegion(p: Place): String = p.regionLoc.str()
