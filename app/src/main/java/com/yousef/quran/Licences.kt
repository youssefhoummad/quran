package com.yousef.quran

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The licence that travels with the mushaf faces, word for word.
 *
 * The 51 QCF4 Warsh fonts are published by King Fahd Glorious Quran Printing Complex and are
 * shipped here exactly as published: not subset, not converted, not renamed. Their copyright line
 * reads "King Fahad Complex, All rights reserved." The end-user agreement below is the Complex's
 * own text, kept verbatim in assets/kfgqpc-eula.txt so the grant stays visible next to the fonts
 * it covers.
 */
@Composable
fun LicencesScreen(context: Context, modifier: Modifier = Modifier) {
    val eula = remember {
        runCatching {
            context.assets.open("kfgqpc-eula.txt").bufferedReader().use { it.readText() }
        }.getOrDefault("")
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = "خطوط مصحف ورش - مجمع الملك فهد",
            fontSize = 20.sp,
            fontFamily = FontFamily.Default
        )
        Text(
            text = eula,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}
