/**
 *
 * Copyright 2018-2027 Bharath Vishal G.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 **/

package com.bharathvishal.textfilegeneratorbenchmark.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

//Used when dynamic color is unavailable (below Android 12)
internal val LightColors = lightColorScheme(
    primary = Color(0xFF196D24),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFA2F69C),
    onPrimaryContainer = Color(0xFF012104),
    secondary = Color(0xFF3C6A00),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFB9F475),
    onSecondaryContainer = Color(0xFF0E2000),
    tertiary = Color(0xFF266C2B),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFAAF5A4),
    onTertiaryContainer = Color(0xFF082009),
    error = Color(0xFFBA1B1B),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD4),
    onErrorContainer = Color(0xFF410001),
    background = Color(0xFFFCFDF6),
    onBackground = Color(0xFF1A1C19),
    surface = Color(0xFFFCFDF6),
    onSurface = Color(0xFF1A1C19),
    surfaceVariant = Color(0xFFDEE5D8),
    onSurfaceVariant = Color(0xFF424840),
    outline = Color(0xFF73796F),
    outlineVariant = Color(0xFFC2C8BD),
    inverseSurface = Color(0xFF2F312D),
    inverseOnSurface = Color(0xFFF0F1EB),
    inversePrimary = Color(0xFF86DA82),
    surfaceTint = Color(0xFF196D24),
    surfaceBright = Color(0xFFFCFDF6),
    surfaceDim = Color(0xFFDADBD3),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF4F5ED),
    surfaceContainer = Color(0xFFEEEFE7),
    surfaceContainerHigh = Color(0xFFE8E9E2),
    surfaceContainerHighest = Color(0xFFE2E3DD)
)

internal val DarkColors = darkColorScheme(
    primary = Color(0xFF86DA82),
    onPrimary = Color(0xFF003907),
    primaryContainer = Color(0xFF00530F),
    onPrimaryContainer = Color(0xFFA2F69C),
    secondary = Color(0xFF9ED75C),
    onSecondary = Color(0xFF1C3700),
    secondaryContainer = Color(0xFF2C5000),
    onSecondaryContainer = Color(0xFFB9F475),
    tertiary = Color(0xFF8FD88A),
    onTertiary = Color(0xFF003907),
    tertiaryContainer = Color(0xFF045315),
    onTertiaryContainer = Color(0xFFAAF5A4),
    error = Color(0xFFFFB4A9),
    onError = Color(0xFF680003),
    errorContainer = Color(0xFF930006),
    onErrorContainer = Color(0xFFFFDAD4),
    background = Color(0xFF1A1C19),
    onBackground = Color(0xFFE2E3DD),
    surface = Color(0xFF1A1C19),
    onSurface = Color(0xFFE2E3DD),
    surfaceVariant = Color(0xFF424840),
    onSurfaceVariant = Color(0xFFC2C8BD),
    outline = Color(0xFF8C9288),
    outlineVariant = Color(0xFF424840),
    inverseSurface = Color(0xFFE2E3DD),
    inverseOnSurface = Color(0xFF1A1C19),
    inversePrimary = Color(0xFF196D24),
    surfaceTint = Color(0xFF86DA82),
    surfaceBright = Color(0xFF40423E),
    surfaceDim = Color(0xFF1A1C19),
    surfaceContainerLowest = Color(0xFF0F110E),
    surfaceContainerLow = Color(0xFF20221F),
    surfaceContainer = Color(0xFF242623),
    surfaceContainerHigh = Color(0xFF2F312D),
    surfaceContainerHighest = Color(0xFF3A3C38)
)
