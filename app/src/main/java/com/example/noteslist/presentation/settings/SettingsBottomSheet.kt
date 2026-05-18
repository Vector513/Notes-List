package com.example.noteslist.presentation.settings

import android.content.res.Configuration
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.noteslist.R
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.viewModels
import com.example.noteslist.NotesApp
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlin.math.roundToInt

class SettingsBottomSheet : BottomSheetDialogFragment() {

    private val viewModel: SettingsViewModel by viewModels {
        NotesApp.appComponent.viewModelFactory()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            val colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
            MaterialTheme(colorScheme = colorScheme) {
                SettingsScreen(viewModel)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        if (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            (dialog as? BottomSheetDialog)?.behavior?.apply {
                state = BottomSheetBehavior.STATE_EXPANDED
                skipCollapsed = true
            }
        }
    }

    companion object {
        const val TAG = "SettingsBottomSheet"

        val PaddingHorizontal = 24.dp
        val PaddingVertical = 16.dp
        val TitleBottomPadding = 24.dp
        val SpacerHeight = 16.dp
        val BottomSpacerHeight = 24.dp
        val TitleFontSize = 20.sp
        val LabelFontSize = 14.sp
        const val SPACING_MIN = 4f
        const val SPACING_MAX = 40f
        const val MAX_VISIBLE_MIN = 1f
        const val MAX_VISIBLE_MAX = 7f
        const val MAX_VISIBLE_STEPS = 5
    }
}

@Composable
private fun SettingsScreen(viewModel: SettingsViewModel) {
    val spacing by viewModel.stackSpacing.collectAsState()
    val maxVisible by viewModel.stackMaxVisible.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = SettingsBottomSheet.PaddingHorizontal, vertical = SettingsBottomSheet.PaddingVertical)
    ) {
        Text(
            text = stringResource(R.string.settings_title),
            fontSize = SettingsBottomSheet.TitleFontSize,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = SettingsBottomSheet.TitleBottomPadding)
        )

        Text(
            text = stringResource(R.string.settings_stack_spacing, spacing.roundToInt()),
            fontSize = SettingsBottomSheet.LabelFontSize,
            color = MaterialTheme.colorScheme.onSurface
        )
        Slider(
            value = spacing,
            onValueChange = { viewModel.setStackSpacing(it) },
            valueRange = SettingsBottomSheet.SPACING_MIN..SettingsBottomSheet.SPACING_MAX,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(SettingsBottomSheet.SpacerHeight))

        Text(
            text = stringResource(R.string.settings_stack_max_visible, maxVisible),
            fontSize = SettingsBottomSheet.LabelFontSize,
            color = MaterialTheme.colorScheme.onSurface
        )
        Slider(
            value = maxVisible.toFloat(),
            onValueChange = { viewModel.setStackMaxVisible(it.roundToInt()) },
            valueRange = SettingsBottomSheet.MAX_VISIBLE_MIN..SettingsBottomSheet.MAX_VISIBLE_MAX,
            steps = SettingsBottomSheet.MAX_VISIBLE_STEPS,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(SettingsBottomSheet.BottomSpacerHeight))
    }
}
