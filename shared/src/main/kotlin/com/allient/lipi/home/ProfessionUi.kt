package com.allient.lipi.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.allient.lipi.FolioDialogSurface
import com.allient.lipi.FolioShapes
import com.allient.lipi.Professions
import com.allient.lipi.shared.R
import androidx.compose.ui.res.stringResource

/** The name of a [Professions] id, or "Not chosen" for one not asked yet. */
@Composable
internal fun professionName(id: String): String = stringResource(when (id) {
    "student" -> R.string.profession_student
    "medical" -> R.string.profession_medical
    "design" -> R.string.profession_design
    "software" -> R.string.profession_software
    "architecture" -> R.string.profession_architecture
    "engineering" -> R.string.profession_engineering
    "science" -> R.string.profession_science
    "teaching" -> R.string.profession_teaching
    "business" -> R.string.profession_business
    "music" -> R.string.profession_music
    Professions.GENERAL -> R.string.profession_general
    else -> R.string.profession_not_set
})

/**
 * The one-time question, asked in a dialog the first time the library opens: what the person uses Folio for. It only puts
 * that field's templates, stamps and symbols first (nothing is hidden). A choice, Skip or closing the dialog is saved at once
 * (closing and Skip store "general"); Preferences > General > Your field changes it later.
 *
 * Each field is an illustrated mark: its first template drawn on a little page, cropped to the folded page corner, in a
 * grid of paper cards instead of a plain list of labels.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ProfessionDialog(onPick: (String) -> Unit) {
    val style = LocalHomeStyle.current
    Dialog(onDismissRequest = { onPick(Professions.GENERAL) }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        BoxWithConstraints(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
            FolioDialogSurface(Modifier.widthIn(max = 640.dp).fillMaxWidth().heightIn(max = maxHeight).testTag("profession-dialog")) {
                Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.profession_title), Modifier.weight(1f).semantics { heading() },
                            style = MaterialTheme.typography.headlineSmallEmphasized, color = HomeInk)
                        TextButton(onClick = { onPick(Professions.GENERAL) }, modifier = Modifier.heightIn(min = 48.dp).testTag("profession-skip")) {
                            Text(stringResource(R.string.profession_skip), color = style.accent)
                        }
                    }
                    Text(stringResource(R.string.profession_detail), Modifier.padding(top = 4.dp), style = MaterialTheme.typography.bodyMedium, color = HomeMuted)
                    FlowRow(Modifier.padding(top = 18.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        (Professions.all.map { it.id } + Professions.GENERAL).forEach { id ->
                            ProfessionCard(id, Modifier.width(100.dp)) { onPick(id) }
                        }
                    }
                }
            }
        }
    }
}

/** One field as an illustrated mark: its first template on a little page, cropped to the page corner, the name under it. */
@Composable
private fun ProfessionCard(id: String, modifier: Modifier, onClick: () -> Unit) {
    val name = professionName(id)
    val template = Professions.byId(id)?.templates?.firstOrNull() ?: "blank"
    Column(
        modifier.clip(FolioShapes.PageCorner).clickable(onClick = onClick).testTag("profession-$id")
            .semantics { contentDescription = name }.padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.fillMaxWidth().aspectRatio(.78f).clip(FolioShapes.PageCornerSmall)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, FolioShapes.PageCornerSmall)) {
            PaperPreview(template, Modifier.fillMaxSize())
        }
        Text(name, Modifier.padding(top = 6.dp), style = MaterialTheme.typography.labelMediumEmphasized,
            color = HomeInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
