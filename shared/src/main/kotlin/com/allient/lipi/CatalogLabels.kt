package com.allient.lipi

import androidx.compose.runtime.Composable
import com.allient.lipi.shared.R
import androidx.annotation.StringRes
import androidx.compose.ui.res.stringResource

// Display names for the built-in template catalog and infinite paper. The IDs (and the English names kept next to
// them) are stored and compared; only these labels are translated. Unknown IDs fall back to the stored English name.

internal fun templateNameRes(id: String): Int? = when (id) {
    "blank" -> R.string.template_blank; "lined" -> R.string.template_lined; "wide-ruled" -> R.string.template_wide_ruled
    "margin-ruled" -> R.string.template_margin_ruled
    "grid" -> R.string.template_grid; "big-grid" -> R.string.template_big_grid; "dots" -> R.string.template_dots
    "graph" -> R.string.template_graph; "hex-grid" -> R.string.template_hex_grid; "todo" -> R.string.template_todo
    "todo-daily" -> R.string.template_todo_daily; "daily" -> R.string.template_daily; "time-block" -> R.string.template_time_block
    "weekly" -> R.string.template_weekly; "monthly" -> R.string.template_monthly; "habit" -> R.string.template_habit
    "priority" -> R.string.template_priority; "meeting" -> R.string.template_meeting; "project" -> R.string.template_project
    "kanban" -> R.string.template_kanban; "cornell" -> R.string.template_cornell; "lecture" -> R.string.template_lecture
    "reading" -> R.string.template_reading; "revision" -> R.string.template_revision; "vocabulary" -> R.string.template_vocabulary
    "lab" -> R.string.template_lab; "math-grid" -> R.string.template_math_grid; "english" -> R.string.template_english
    "isometric" -> R.string.template_isometric; "music" -> R.string.template_music; "storyboard" -> R.string.template_storyboard
    "comic" -> R.string.template_comic; "mind-map" -> R.string.template_mind_map; "sketch" -> R.string.template_sketch
    "custom-grid" -> R.string.template_custom_grid; "custom-ruled" -> R.string.template_custom_ruled; "custom-dots" -> R.string.template_custom_dots
    "cornell-square" -> R.string.template_cornell_square
    "reading-journal" -> R.string.template_reading_journal
    "error-book" -> R.string.template_error_book
    "class-schedule" -> R.string.template_class_schedule
    "yearly" -> R.string.template_yearly
    "task-planner" -> R.string.template_task_planner
    "time-matrix" -> R.string.template_time_matrix
    "legal-ruled" -> R.string.template_legal_ruled
    "essay" -> R.string.template_essay
    "field-grid" -> R.string.template_field_grid
    "four-line" -> R.string.template_four_line
    "meeting-minutes" -> R.string.template_meeting_minutes
    "swot" -> R.string.template_swot
    "guitar-tab" -> R.string.template_guitar_tab
    "court-football" -> R.string.template_court_football
    "court-basketball" -> R.string.template_court_basketball
    "court-tennis" -> R.string.template_court_tennis
    "ecg" -> R.string.template_ecg
    "soap" -> R.string.template_soap
    "history-physical" -> R.string.template_history_physical
    "drug-cards" -> R.string.template_drug_cards
    "differential" -> R.string.template_differential
    "anatomy-labels" -> R.string.template_anatomy_labels
    "lab-fishbones" -> R.string.template_lab_fishbones
    "rotation-log" -> R.string.template_rotation_log
    "wireframe-phone" -> R.string.template_wireframe_phone
    "wireframe-tablet" -> R.string.template_wireframe_tablet
    "wireframe-desktop" -> R.string.template_wireframe_desktop
    "wireframe-watch" -> R.string.template_wireframe_watch
    "crazy-8s" -> R.string.template_crazy_eights
    "journey-map" -> R.string.template_journey_map
    "persona" -> R.string.template_persona
    "user-flow" -> R.string.template_user_flow
    "usability-test" -> R.string.template_usability_test
    "design-critique" -> R.string.template_design_critique
    "system-design" -> R.string.template_system_design
    "database-tables" -> R.string.template_database_tables
    "api-sheet" -> R.string.template_api_sheet
    "bug-report" -> R.string.template_bug_report
    "standup" -> R.string.template_standup
    "retrospective" -> R.string.template_retrospective
    "perspective-one" -> R.string.template_perspective_one
    "perspective-two" -> R.string.template_perspective_two
    "scale-grid" -> R.string.template_scale_grid
    "title-block" -> R.string.template_title_block
    "elevation-sheet" -> R.string.template_elevation_sheet
    "site-analysis" -> R.string.template_site_analysis
    "lesson-plan" -> R.string.template_lesson_plan
    "seating-chart" -> R.string.template_seating_chart
    "grading-grid" -> R.string.template_grading_grid
    "engineering-paper" -> R.string.template_engineering_paper
    "log-graph" -> R.string.template_log_graph
    "polar-graph" -> R.string.template_polar_graph
    "coordinate-plane" -> R.string.template_coordinate_plane
    "chord-boxes" -> R.string.template_chord_boxes
    "drum-staff" -> R.string.template_drum_staff
    "case-notes" -> R.string.template_case_notes
    "client-intake" -> R.string.template_client_intake
    "action-items" -> R.string.template_action_items
    else -> null
}

internal fun templateCategoryRes(category: String): Int? = when (category) {
    "All" -> R.string.template_category_all; "Recent" -> R.string.template_category_recent; "General" -> R.string.template_category_general
    "Planner" -> R.string.template_category_planner; "Work" -> R.string.template_category_work; "Learn" -> R.string.template_category_learn
    "Art" -> R.string.template_category_art; "Custom" -> R.string.template_category_custom; "Recommended" -> R.string.template_category_recommended
    "Write" -> R.string.template_category_write; "Medical" -> R.string.template_category_medical
    "Design" -> R.string.template_category_design; "Code" -> R.string.template_category_code; "Architecture" -> R.string.template_category_architecture
    "Teaching" -> R.string.template_category_teaching; "Science" -> R.string.template_category_science; "Music" -> R.string.template_category_music
    else -> null
}

/** The heading printed at the top of a template preview, or null for templates without one. */
internal fun templateHeadingRes(id: String): Int? = when (id) {
    "todo" -> R.string.template_heading_todo; "meeting" -> R.string.template_heading_meeting; "daily" -> R.string.template_heading_daily
    "weekly" -> R.string.template_heading_weekly; "project" -> R.string.template_heading_project; "cornell" -> R.string.template_heading_cornell
    "lecture" -> R.string.template_heading_lecture; "reading" -> R.string.template_heading_reading; "time-block" -> R.string.template_heading_time_block
    "monthly" -> R.string.template_heading_monthly; "habit" -> R.string.template_heading_habit; "priority" -> R.string.template_heading_priority
    "kanban" -> R.string.template_heading_kanban; "revision" -> R.string.template_heading_revision; "vocabulary" -> R.string.template_heading_vocabulary
    "lab" -> R.string.template_heading_lab; "comic" -> R.string.template_heading_comic; "mind-map" -> R.string.template_heading_mind_map
    "sketch" -> R.string.template_heading_sketch
    else -> null
}

internal fun infinitePaperPatternRes(id: String): Int? = when (id) {
    "blank" -> R.string.template_paper_blank; "graph" -> R.string.template_paper_graph; "grid" -> R.string.template_paper_grid
    "lines" -> R.string.template_paper_lines; "dots" -> R.string.template_paper_dots; "sheet" -> R.string.template_paper_sheet
    else -> null
}

internal fun infinitePaperColorRes(id: String): Int? = when (id) {
    "white" -> R.string.template_paper_white; "beige" -> R.string.template_paper_beige; "dark" -> R.string.template_paper_dark
    else -> null
}

@Composable
private fun label(@StringRes res: Int?, fallback: String) = res?.let { stringResource(it) } ?: fallback

/** Translated name of a built-in page template. */
@Composable
fun templateName(template: NotebookTemplate): String = label(templateNameRes(template.id), template.name)

/** Translated name of a template by ID, or [fallback] for an unknown ID. */
@Composable
fun templateName(id: String, fallback: String = id): String = label(templateNameRes(id), fallback)

/** Translated name of a [NotebookTemplateCatalog.categories] entry. */
@Composable
fun templateCategoryName(category: String): String = label(templateCategoryRes(category), category)

@Composable
fun templateHeading(id: String): String = templateHeadingRes(id)?.let { stringResource(it) }.orEmpty()

/** Translated name of an [InfinitePaper.patterns] ID. */
@Composable
fun infinitePaperPatternName(id: String): String = label(infinitePaperPatternRes(id), InfinitePaper.patterns.firstOrNull { it.first == id }?.second ?: id)

internal fun paperPresetRes(id: String): Int? = when (id.uppercase()) {
    "WHITE" -> R.string.template_paper_white; "BEIGE" -> R.string.template_paper_beige; "DARK" -> R.string.template_paper_dark
    "#ECECEC" -> R.string.paper_light_grey; "#FFF9D6" -> R.string.paper_cream; "#E4F2E4" -> R.string.paper_pale_green
    "#E3EEF8" -> R.string.paper_pale_blue; "#FBE6EA" -> R.string.paper_pale_pink; "#111111" -> R.string.paper_black
    else -> null
}

/** Name of a paper colour as stored or as a menu id: a preset's translated name, else the "#RRGGBB" itself. */
@Composable
fun paperColourName(id: String): String = label(paperPresetRes(id.ifEmpty { "white" }), id.uppercase())

/** Translated name of an [InfinitePaper.colors] ID. */
@Composable
fun infinitePaperColorName(id: String): String = label(infinitePaperColorRes(id), InfinitePaper.colors.firstOrNull { it.first == id }?.second ?: id)
