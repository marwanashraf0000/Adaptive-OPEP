package com.example.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.Cad3DVisualizer
import com.example.ui.localization.AppLanguage

@Composable
fun CadViewerScreen(
    lang: AppLanguage
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(scrollState)
            .testTag("cad_viewer_screen")
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Cad3DVisualizer(lang = lang)
        Spacer(modifier = Modifier.height(24.dp))
    }
}
