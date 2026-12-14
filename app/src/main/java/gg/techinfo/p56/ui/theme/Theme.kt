/*
 * Copyright (C) 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package gg.techinfo.p56.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val SchemeClair = lightColorScheme(
    primary = RougeVelours,
    onPrimary = Color.White,
    primaryContainer = RougePale,
    onPrimaryContainer = Color(0xFF410008),
    secondary = Or,
    onSecondary = Color.White,
    secondaryContainer = OrPale,
    onSecondaryContainer = Color(0xFF261A00),
    tertiary = BleuNuit,
    background = CremeClair,
    surface = CremeClair,
    surfaceVariant = CremeVariante,
)

private val SchemeSombre = darkColorScheme(
    primary = RougeVelourClair,
    onPrimary = Color(0xFF680016),
    primaryContainer = RougeVelours,
    onPrimaryContainer = RougePale,
    secondary = OrClair,
    onSecondary = Color(0xFF402D00),
    secondaryContainer = Or,
    onSecondaryContainer = OrPale,
    tertiary = BleuNuitClair,
    background = NoirCinema,
    surface = NoirCinema,
    surfaceVariant = NoirCinemaVariante,
)

private val Formes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(24.dp),
)

@Composable
fun ProjetFinalTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) SchemeSombre else SchemeClair,
        typography = Typographie,
        shapes = Formes,
        content = content,
    )
}