package com.allient.lipi.home

import com.allient.lipi.FolioButtonGroup
import com.allient.lipi.FolioButtonGroupItem
import com.allient.lipi.FolioDialogSurface
import com.allient.lipi.FolioChip
import com.allient.lipi.FolioChipVariant
import com.allient.lipi.FolioFabMenu
import com.allient.lipi.FolioFabMenuItem
import com.allient.lipi.FolioHorizontalFloatingToolbar
import com.allient.lipi.FolioMediumTopAppBar
import com.allient.lipi.FolioSearchField
import com.allient.lipi.FolioSplitAction
import com.allient.lipi.FolioSplitButton
import com.allient.lipi.FolioToggleGroup

import com.allient.lipi.penPressureFilter

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.layout.ThreePaneScaffoldValue
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.allient.lipi.InfinitePaper
import com.allient.lipi.LucideGlyph
import androidx.compose.ui.graphics.vector.ImageVector
import com.composables.icons.lucide.*
import com.allient.lipi.NotebookTemplateCatalog
import com.allient.lipi.NewNoteMemory
import com.allient.lipi.NewNotePage
import com.allient.lipi.PagePaper
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.BorderStroke
import kotlin.math.abs
import kotlin.math.roundToInt
import com.allient.lipi.infinitePaperColorName
import com.allient.lipi.infinitePaperPatternName
import com.allient.lipi.templateCategoryName
import com.allient.lipi.templateHeading
import com.allient.lipi.templateName
import com.allient.lipi.shared.R
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.launch

private val Ink: Color get() = HomeInk
private val Muted: Color get() = HomeMuted
private val Line: Color get() = HomeLine
private enum class HomeView { Home, Recent, Favorites }
internal enum class Symbol(val icon: ImageVector) {
    Trash(Lucide.Trash2), Copy(Lucide.Copy), Rename(Lucide.PencilLine), Share(Lucide.Share2), Folder(Lucide.Folder),
    All(Lucide.LayoutGrid), Star(Lucide.Star), Clock(Lucide.Clock), Hub(Lucide.Presentation), Tag(Lucide.Tag),
    Search(Lucide.Search), Menu(Lucide.Menu), Back(Lucide.ArrowLeft), Plus(Lucide.Plus), Close(Lucide.X), More(Lucide.Menu),
    Download(Lucide.Download), Sidebar(Lucide.PanelLeft), ChevronDown(Lucide.ChevronDown), Smartphone(Lucide.Smartphone), ChevronRight(Lucide.ChevronRight),
    Check(Lucide.Check), Gear(Lucide.Settings), Info(Lucide.Info), Book(Lucide.BookOpen), Notes(Lucide.NotebookText),
    Dots(Lucide.EllipsisVertical), Moon(Lucide.Moon), Sun(Lucide.Sun), Select(Lucide.SquareCheck), Open(Lucide.ExternalLink),
    // Create menu: one distinct icon per action.
    NewNotebook(Lucide.NotebookPen), NewCanvas(Lucide.Infinity), NewFolder(Lucide.FolderPlus),
    ImportBook(Lucide.BookPlus), ImportAsNotebook(Lucide.FileInput), ImportBackup(Lucide.ArchiveRestore),
}
private val segments = listOf("all" to R.string.home_segment_all, "notes" to R.string.home_segment_notes, "canvas" to R.string.home_segment_canvas, "books" to R.string.home_segment_books)

private sealed interface Entry { val key: String }
private data class FolderEntry(val folder: NoteFolder?, val detail: String) : Entry { override val key get() = "folder:${folder?.id ?: "root"}" }
private data class NoteEntry(val note: HomeNotebook) : Entry { override val key get() = "note:${note.id}" }
private data class BookEntry(val book: HomeBook) : Entry { override val key get() = "book:${book.id}" }
private data class Section(val key: String, val title: String, val entries: List<Entry>)

private fun <T> List<T>.sortedFor(sort: String, recent: Boolean, name: (T) -> String, edited: (T) -> Long, created: (T) -> Long, type: (T) -> String, opened: (T) -> Long): List<T> = when {
    recent -> sortedByDescending(opened)
    sort == HomeSort.Name -> sortedBy { name(it).lowercase() }
    sort == HomeSort.Created -> sortedByDescending(created)
    sort == HomeSort.Type -> sortedWith(compareBy(type).thenBy { name(it).lowercase() })
    else -> sortedByDescending(edited)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun NotebookHome(
    notebooks: List<HomeNotebook>, settings: LibrarySettings, isSaving: Boolean,
    onSettingsChange: (LibrarySettings) -> Unit, onImport: () -> Unit,
    /** False while another first-run prompt (the usage-statistics choice) is on screen, so the two dialogs never stack. */
    professionPromptReady: Boolean = true,
    onOpen: (String) -> Unit,
    /** Name, template (an infinite paper for canvases), folder, infinite, then for pages the paper colour ("" white) and page shape (0 = portrait), and a callback the host calls with true once the note exists (the sheet closes) or false after showing an error (the sheet stays, draft kept). */
    onCreate: (String, String, String?, Boolean, String, Float, (Boolean) -> Unit) -> Unit,
    /** Moves items of one kind ("note", "book" or "folder") to Trash. */
    onTrash: (String, Set<String>) -> Unit, onFavorite: (String) -> Unit, onMove: (String, String?) -> Unit,
    thumbnail: @Composable (String, Modifier) -> Unit,
    onBackAction: ((() -> Unit)?) -> Unit = {},
    onRename: (String, String) -> Unit,
    onCopy: (String) -> Unit,
    onExport: (String, String) -> Unit,
    onOpenSettings: () -> Unit = {},
    /** Opens the host's pen pressure settings; the Preferences screen hides the row when null. */
    onOpenPenSettings: (() -> Unit)? = null,
    onExportLibraryBackup: () -> Unit = {},
    templatePreview: (@Composable (String, Modifier) -> Unit)? = null,
    /** Draws a template on a page of the chosen colour and shape; the New note sheet falls back to [templatePreview]. */
    pagePreview: PagePreview? = null,
    /** The user's own page templates (Custom tab of the New note sheet); the tab is hidden when null. */
    ownTemplates: OwnTemplates? = null,
    /** What the New note sheet starts with (the last colour, size and orientation, recent custom colours) and where changes are kept; [colourPicker] opens the host's picker for "Custom…". */
    newNoteMemory: NewNoteMemory = NewNoteMemory(), onNewNoteMemory: ((NewNoteMemory) -> NewNoteMemory) -> Unit = {}, colourPicker: ColourPicker? = null,
    books: List<HomeBook> = emptyList(),
    bookCover: @Composable (String, Modifier) -> Unit = { _, _ -> },
    onOpenBook: (String) -> Unit = {}, onImportBook: (String?) -> Unit = {}, onImportPdfNotebook: (String?) -> Unit = {},
    /** Live boards (the Live tab). The tab is hidden when [onOpenBoard] is null. */
    boards: List<HomeBoard> = emptyList(),
    boardPreview: @Composable (String, Modifier) -> Unit = { _, _ -> },
    onOpenBoard: ((String) -> Unit)? = null,
    onNewBoard: (String) -> Unit = {},
    onRenameBoard: (String, String) -> Unit = { _, _ -> },
    onDeleteBoard: (String) -> Unit = {},
    /** The zoom every infinite canvas opens at (1 = 100 %), chosen on the new-canvas screen; hidden when the setter is null. */
    canvasOpeningZoom: Float = 1f, onCanvasOpeningZoom: ((Float) -> Unit)? = null,
    onMoveBook: (String, String?) -> Unit = { _, _ -> }, onFavoriteBook: (String, Boolean) -> Unit = { _, _ -> },
    onRestore: (String, String) -> Unit = { _, _ -> }, onDeleteForever: (String, Set<String>) -> Unit = { _, _ -> }, onEmptyTrash: () -> Unit = {},
    preferences: HomePreferences = HomePreferences(), onPreferencesChange: (HomePreferences) -> Unit = {},
    now: () -> Long = { 0L }, formatDate: (Long) -> String = { "" }, appVersion: String = "",
) {
    var screen by rememberSaveable { mutableStateOf("home") }
    val view = when (screen) {
        "recent" -> HomeView.Recent
        "favorites" -> HomeView.Favorites
        else -> HomeView.Home
    }
    var segment by rememberSaveable { mutableStateOf("all") }
    var folderId by rememberSaveable { mutableStateOf<String?>(null) }
    var search by rememberSaveable { mutableStateOf("") }
    var searchMode by rememberSaveable { mutableStateOf("") }
    var tag by rememberSaveable { mutableStateOf<String?>(null) }
    var menu by remember { mutableStateOf(false) }
    var sortMenu by remember { mutableStateOf(false) }
    var fabMenu by remember { mutableStateOf(false) }
    var newBoard by remember { mutableStateOf(false) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val drawerScope = rememberCoroutineScope()
    var selecting by rememberSaveable { mutableStateOf(false) }
    var selected by rememberSaveable(saver = listSaver<MutableState<Set<String>>, String>({ it.value.toList() }, { mutableStateOf(it.toSet()) })) { mutableStateOf(setOf()) }
    var folds by remember { mutableStateOf(mapOf<String, Boolean>()) }
    var bulkMove by rememberSaveable { mutableStateOf(false) }
    var bulkDelete by rememberSaveable { mutableStateOf(false) }
    var folderDialog by rememberSaveable { mutableStateOf(false) }
    // Saved by id so the folder editor survives rotation; the folder itself is looked up from settings.
    var editedFolderId by rememberSaveable { mutableStateOf<String?>(null) }
    val editedFolder = editedFolderId?.let { id -> settings.folders.firstOrNull { it.id == id } }
    var deleteId by rememberSaveable { mutableStateOf<String?>(null) }
    var detailsNoteId by rememberSaveable { mutableStateOf<String?>(null) }
    var detailsFolderId by rememberSaveable { mutableStateOf<String?>(null) }
    var detailsBookId by rememberSaveable { mutableStateOf<String?>(null) }
    var exportId by rememberSaveable { mutableStateOf<String?>(null) }
    var renameId by rememberSaveable { mutableStateOf<String?>(null) }
    var renameTitle by rememberSaveable { mutableStateOf("") }
    var dragArmedId by rememberSaveable { mutableStateOf<String?>(null) }
    var deleteFolderId by rememberSaveable { mutableStateOf<String?>(null) }
    var deleteBookId by rememberSaveable { mutableStateOf<String?>(null) }
    var moveId by rememberSaveable { mutableStateOf<String?>(null) }
    var moveFolderId by rememberSaveable { mutableStateOf<String?>(null) }
    var moveBookId by rememberSaveable { mutableStateOf<String?>(null) }
    var selection by rememberSaveable { mutableStateOf("blank") }
    var draftName by rememberSaveable { mutableStateOf("") }
    var infiniteCanvas by rememberSaveable { mutableStateOf(false) }
    var infinitePattern by rememberSaveable { mutableStateOf(InfinitePaper().template) }
    var paperColor by rememberSaveable { mutableStateOf("white") }
    var pageSize by rememberSaveable { mutableStateOf(NewNotePage.DEFAULT_SIZE) }
    var landscape by rememberSaveable { mutableStateOf(false) }
    var sheetTab by rememberSaveable { mutableStateOf("General") }
    // One tap on Create makes one note, however fast the second comes.
    var creating by remember { mutableStateOf(false) }
    // Resolved when shown, so the message is in the current app language.
    var notice by remember { mutableStateOf<(@Composable () -> String)?>(null) }
    val exitSelection = { selecting = false; selected = emptySet() }
    DisposableEffect(screen, folderId, searchMode, tag, drawerState.currentValue, selecting, dragArmedId) {
        onBackAction(when {
            drawerState.currentValue != DrawerValue.Closed -> ({ drawerScope.launch { drawerState.close() }; Unit })
            screen == "hub-create" -> ({ screen = "create" })
            screen == "create" || screen == "hub" -> ({ screen = "home" })
            screen == "trash" || screen == "preferences" || screen == "about" -> ({ screen = "settings"; notice = null })
            selecting -> exitSelection
            dragArmedId != null -> ({ dragArmedId = null; notice = null })
            searchMode.isNotEmpty() || tag != null -> ({ searchMode = ""; search = ""; tag = null })
            folderId != null -> ({ folderId = null; dragArmedId = null })
            screen != "home" -> ({ screen = "home" })
            else -> null
        })
        onDispose { onBackAction(null) }
    }
    val style = homeStyle(preferences, com.allient.lipi.FolioColors.dark)
    val liveNotes = notebooks.filter { it.deletedAt == 0L }
    val liveBooks = books.filter { it.deletedAt == 0L }
    val folders = settings.activeFolders
    val folderIds = folders.map { it.id }.toSet()
    fun placed(id: String?) = id?.takeIf { it in folderIds }
    val currentFolder = folders.firstOrNull { it.id == folderId }
    // Inside a subfolder, Back and "move out" go to the folder above, not straight to the library.
    val parentFolderId = currentFolder?.let { folders.parentOf(it) }
    val upName = folders.firstOrNull { it.id == parentFolderId }?.name ?: stringResource(R.string.home_all_folders)
    LaunchedEffect(folderId, currentFolder) { if (folderId != null && currentFolder == null) folderId = null }
    val nextNotebookName = stringResource(R.string.home_default_notebook_name, liveNotes.size + 1)
    val nextCanvasName = stringResource(R.string.home_default_canvas_name, liveNotes.size + 1)
    val newNote = { infinite: Boolean ->
        draftName = if (infinite) nextCanvasName else nextNotebookName; selection = "blank"; infiniteCanvas = infinite; infinitePattern = InfinitePaper().template
        // In the dark theme a first-time notebook starts on Folio's ink-green paper (#1E2B28, a custom colour, so no format change); any colour picked before is kept.
        paperColor = if (com.allient.lipi.FolioColors.dark && newNoteMemory.colour == "white") "#1E2B28" else newNoteMemory.colour; pageSize = newNoteMemory.sizeId; landscape = newNoteMemory.landscape; sheetTab = "General"; screen = "create"
    }
    val bounds = remember { mutableStateMapOf<String, Rect>() }
    var dragId by remember { mutableStateOf<String?>(null) }
    var dragPoint by remember { mutableStateOf(Offset.Zero) }
    var rootOrigin by remember { mutableStateOf(Offset.Zero) }
    val allTags = liveNotes.flatMap { it.tags }.distinct().sorted()
    val changeScreen: (String) -> Unit = { screen = it; notice = null }
    val query = if (searchMode == "text") search.trim() else ""
    val global = query.isNotEmpty() || tag != null
    val recent = view == HomeView.Recent && !global
    val noteMatches = liveNotes.filter { n ->
        val inView = when {
            global -> true
            view == HomeView.Recent -> n.openedAt > 0
            view == HomeView.Favorites -> n.favorite
            else -> placed(n.folderId) == folderId
        }
        inView && (tag == null || n.tags.any { it.equals(tag, true) }) &&
            (query.isEmpty() || n.title.contains(query, true) || n.tags.any { it.contains(query, true) } || n.searchableText.contains(query, true))
    }.sortedFor(preferences.sort, recent, { it.title }, { it.updatedAt }, { it.createdAt }, { if (it.infinite) "canvas" else "notes" }, { it.openedAt })
    val bookMatches = (if (tag != null) emptyList() else liveBooks.filter { b ->
        val inView = when {
            global -> true
            view == HomeView.Recent -> b.openedAt > 0
            view == HomeView.Favorites -> b.favorite
            else -> placed(b.folderId) == folderId
        }
        inView && (query.isEmpty() || b.title.contains(query, true) || b.author.contains(query, true))
    }).sortedFor(preferences.sort, recent, { it.title }, { maxOf(it.openedAt, it.createdAt) }, { it.createdAt }, { it.format }, { it.openedAt })
    val showNotes = segment == "all" || segment == "notes"
    val showCanvas = segment == "all" || segment == "canvas"
    val showBooks = segment == "all" || segment == "books"
    val folderPreviews = remember(liveNotes, liveBooks, segment) { folderMosaicItems(liveNotes, liveBooks, segment) }
    val itemPreview: @Composable (FolderMosaicItem, Modifier) -> Unit = { item, modifier ->
        if (item.isBook) bookCover(item.id, modifier) else thumbnail(item.id, modifier)
    }
    @Composable fun folderCount(id: String) = liveNotes.count { placed(it.folderId) == id && ((it.infinite && showCanvas) || (!it.infinite && showNotes)) } + (if (showBooks) liveBooks.count { placed(it.folderId) == id } else 0)
    @Composable fun countLabel(count: Int) = pluralStringResource(libraryCountPlural(segment), count, count)
    fun latest(id: String) = maxOf(liveNotes.filter { placed(it.folderId) == id }.maxOfOrNull { it.updatedAt } ?: 0L, liveBooks.filter { placed(it.folderId) == id }.maxOfOrNull { it.openedAt } ?: 0L)
    @Composable fun folderDetail(id: String): String {
        val subfolders = folders.count { folders.parentOf(it) == id }
        val items = countLabel(folderCount(id))
        return if (subfolders == 0) items else pluralStringResource(R.plurals.home_folder_detail, subfolders, subfolders, items)
    }
    val folderMatches = (when {
        view != HomeView.Home || tag != null -> emptyList()
        query.isNotEmpty() -> folders.filter { it.name.contains(query, true) }
        else -> folders.filter { folders.parentOf(it) == folderId }
    }).let { list ->
        when (preferences.sort) { HomeSort.Name, HomeSort.Type -> list.sortedBy { it.name.lowercase() }; HomeSort.Edited -> list.sortedByDescending { latest(it.id) }; else -> list }
    }
    val sections = buildList {
        if (folderId != null && dragArmedId != null) add(Section("parent", stringResource(R.string.home_section_move_out), listOf(FolderEntry(null, stringResource(R.string.home_drop_to_move_out)))))
        if (folderMatches.isNotEmpty()) add(Section("folders", stringResource(R.string.home_section_folders), folderMatches.map { FolderEntry(it, folderDetail(it.id)) }))
        noteMatches.filter { !it.infinite }.takeIf { showNotes && it.isNotEmpty() }?.let { add(Section("notes", stringResource(R.string.home_segment_notes), it.map(::NoteEntry))) }
        noteMatches.filter { it.infinite }.takeIf { showCanvas && it.isNotEmpty() }?.let { add(Section("canvas", stringResource(R.string.home_segment_canvas), it.map(::NoteEntry))) }
        bookMatches.takeIf { showBooks && it.isNotEmpty() }?.let { add(Section("books", stringResource(R.string.home_segment_books), it.map(::BookEntry))) }
    }
    val selectableKeys = sections.filter { it.key != "parent" }.flatMap { section -> section.entries.map { it.key } }
    val trashItems = buildList {
        settings.folders.filter { it.deletedAt > 0 }.forEach { add(TrashItem("folder", it.id, it.name, stringResource(R.string.home_type_folder), it.deletedAt)) }
        notebooks.filter { it.deletedAt > 0 }.forEach { add(TrashItem("note", it.id, it.title, if (it.infinite) stringResource(R.string.home_type_canvas) else pluralStringResource(R.plurals.home_type_notebook_pages, it.pageCount, it.pageCount), it.deletedAt)) }
        books.filter { it.deletedAt > 0 }.forEach { add(TrashItem("book", it.id, it.title, stringResource(R.string.home_type_book, it.format.uppercase()), it.deletedAt)) }
    }.sortedByDescending { it.deletedAt }
    fun ids(prefix: String) = selected.filter { it.startsWith("$prefix:") }.map { it.removePrefix("$prefix:") }.toSet()
    fun toggle(key: String) { selected = if (key in selected) selected - key else selected + key }

    CompositionLocalProvider(LocalHomeStyle provides style) {
    BoxWithConstraints(Modifier.fillMaxSize().background(HomeBackground).onGloballyPositioned { rootOrigin = it.boundsInRoot().topLeft }) {
        val compactBar = maxWidth < 560.dp
        // From 840 dp the folder tree is a pane beside the library (ListDetailPaneScaffold) instead of a drawer.
        val wide = maxWidth >= 840.dp
        val topLevel = screen in setOf("home", "recent", "favorites", "settings")
        val selectDestination: (String) -> Unit = { destination ->
            drawerScope.launch { drawerState.close() }
            exitSelection(); searchMode = ""; search = ""; tag = null; dragArmedId = null; notice = null; folderId = null
            screen = destination
        }
        val selectFolder: (String?) -> Unit = { id ->
            drawerScope.launch { drawerState.close() }
            exitSelection(); searchMode = ""; search = ""; tag = null; dragArmedId = null; notice = null
            screen = "home"; folderId = id
        }
        val createFolder: () -> Unit = { drawerScope.launch { drawerState.close() }; editedFolderId = null; folderDialog = true }
        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = screen == "home" && !wide,
            drawerContent = {
                ModalDrawerSheet(Modifier.widthIn(max = 300.dp), drawerContainerColor = HomeSidebarBackground) {
                    FolderDrawer(folders, folderId, Modifier.fillMaxSize(), onSelectFolder = selectFolder, onCreateFolder = createFolder)
                }
            },
        ) {
            val body: @Composable () -> Unit = {
                when (screen) {
                    "hub", "hub-create" -> TemplateHub(settings, onSettingsChange, templatePreview, onBack = { changeScreen(if (screen == "hub-create") "create" else "home") }, onUse = { id ->
                        selection = id; infiniteCanvas = false
                        if (draftName.isBlank()) draftName = nextNotebookName
                        changeScreen("create")
                    })
                    "create" -> if (infiniteCanvas) NewCanvasSheet(draftName, { draftName = it }, infinitePattern, { infinitePattern = it }, canvasOpeningZoom, onCanvasOpeningZoom,
                        colourBook = PaperColourBook(newNoteMemory, onNewNoteMemory), colourPicker = colourPicker,
                        onClose = { changeScreen("home") },
                        onCreate = { if (draftName.isNotBlank() && !creating) { creating = true; onCreate(draftName.trim(), infinitePattern, currentFolder?.id, true, "", 0f) { ok ->
                            creating = false
                            // A custom colour is kept as a recent only once the canvas exists.
                            if (ok) { screen = "home"; onNewNoteMemory { it.withRecent(InfinitePaper.parse(infinitePattern)?.color.orEmpty()) } } } } })
                    else NewNoteSheet(draftName, { draftName = it }, selection, { selection = it }, paperColor, { paperColor = it }, pageSize, { pageSize = it }, landscape, { landscape = it }, sheetTab, { sheetTab = it },
                        pagePreview ?: templatePreview?.let { draw -> { id, _, _, modifier -> draw(id, modifier) } }, ownTemplates,
                        onClose = { changeScreen("home") },
                        onCreate = { if (draftName.isNotBlank() && !creating) { creating = true; onCreate(draftName.trim(), selection, currentFolder?.id, false, PagePaper.stored(paperColor), NewNotePage.pageAspect(pageSize, landscape)) { ok ->
                            creating = false
                            // The choices are kept once the note exists, with a custom colour among the recent ones.
                            if (ok) { screen = "home"; onNewNoteMemory { it.copy(colour = paperMenuId(paperColor), sizeId = pageSize, landscape = landscape).withRecent(PagePaper.stored(paperColor)) } } } } },
                        colourBook = PaperColourBook(newNoteMemory, onNewNoteMemory), colourPicker = colourPicker, profession = preferences.profession)
                    "trash" -> TrashScreen(trashItems, preferences.trashRetentionDays, now(), formatDate, preview = { item, modifier ->
                        when (item.kind) {
                            "note" -> thumbnail(item.id, modifier.padding(3.dp))
                            "book" -> bookCover(item.id, modifier)
                            else -> settings.folders.firstOrNull { it.id == item.id }?.let { FolderArtwork(it.color, it.style, Modifier.fillMaxWidth(.85f).aspectRatio(1.35f)) }
                        }
                    }, onBack = { changeScreen("settings") }, onRestore = { onRestore(it.kind, it.id) }, onDelete = { onDeleteForever(it.kind, setOf(it.id)) }, onEmpty = onEmptyTrash)
                    "preferences" -> PreferencesScreen(preferences, onPreferencesChange, onBack = { changeScreen("settings") }, onOpenBackup = onOpenSettings, onOpenPen = onOpenPenSettings)
                    "about" -> AboutScreen(appVersion, onBack = { changeScreen("settings") })
                    "settings" -> SettingsHub(preferences.trashRetentionDays, appVersion,
                        onOpenPreferences = { changeScreen("preferences") }, onOpenBackup = onOpenSettings,
                        onOpenTrash = { changeScreen("trash") }, onOpenAbout = { changeScreen("about") })
                    else -> {
                        val library: @Composable () -> Unit = {
                            Column(Modifier.fillMaxSize()) {
                                // The library's medium bar collapses into its one-row state as the grid scrolls.
                                val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
                                if (selecting) {
                                    val all = selectableKeys.isNotEmpty() && selected.containsAll(selectableKeys)
                                    val toggleAll = { selected = if (all) emptySet() else selectableKeys.toSet() }
                                    val cancelSelectionLabel = stringResource(R.string.home_cancel_selection)
                                    val selectAllLabel = stringResource(if (all) R.string.home_clear_selection else R.string.home_select_all)
                                    // Selection is a floating toolbar: the count, the two common actions in a connected
                                    // group, and Delete as a split button whose menu holds select all.
                                    FolioHorizontalFloatingToolbar(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp).testTag("selection-bar")) {
                                        Box(Modifier.testTag("selection-cancel")) {
                                            IconButton(onClick = exitSelection, modifier = Modifier.testTag("home-selection-cancel").semantics { contentDescription = cancelSelectionLabel }) {
                                                HomeSymbol(Symbol.Close, Modifier.size(20.dp))
                                            }
                                        }
                                        Text(pluralStringResource(R.plurals.home_selected_count, selected.size, selected.size),
                                            Modifier.padding(horizontal = 4.dp), style = MaterialTheme.typography.labelLargeEmphasized, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        IconButton(onClick = toggleAll, modifier = Modifier.testTag(if (all) "home-clear-selection" else "home-select-all").semantics {
                                            contentDescription = selectAllLabel
                                        }) {
                                            HomeSymbol(if (all) Symbol.Check else Symbol.Select, Modifier.size(20.dp), tint = if (all) style.accent else Ink)
                                        }
                                        FolioButtonGroup(listOf(
                                            FolioButtonGroupItem(stringResource(R.string.home_move), {
                                                if (selected.isNotEmpty()) bulkMove = true else notice = { stringResource(R.string.home_notice_select_to_move) }
                                            }, Symbol.Folder.icon, tag = "home-move-selected"),
                                            FolioButtonGroupItem(stringResource(R.string.home_favorites_action), {
                                                val notes = ids("note"); val picked = ids("book")
                                                if (notes.isNotEmpty() || picked.isNotEmpty()) {
                                                    val target = !(liveNotes.filter { it.id in notes }.all { it.favorite } && liveBooks.filter { it.id in picked }.all { it.favorite })
                                                    liveNotes.filter { it.id in notes && it.favorite != target }.forEach { onFavorite(it.id) }
                                                    picked.forEach { onFavoriteBook(it, target) }
                                                    notice = { stringResource(if (target) R.string.home_notice_added_favorites else R.string.home_notice_removed_favorites) }; exitSelection()
                                                } else notice = { stringResource(R.string.home_notice_folders_no_favorites) }
                                            }, Symbol.Star.icon, tag = "home-favorite-selected"),
                                        ), Modifier.weight(1f).padding(horizontal = 8.dp))
                                        FolioSplitButton(
                                            text = if (compactBar) "" else stringResource(R.string.home_delete),
                                            onClick = { if (selected.isNotEmpty()) bulkDelete = true },
                                            actions = listOf(FolioSplitAction(stringResource(if (all) R.string.home_clear_selection else R.string.home_select_all), toggleAll, Symbol.Select.icon,
                                                tag = if (all) "clear-selection" else "select-all")),
                                            leadingIcon = Symbol.Trash.icon,
                                            leadingModifier = Modifier.testTag("home-delete-selected"),
                                        )
                                    }
                                } else {
                                    FolioMediumTopAppBar(
                                        title = when (screen) {
                                            "recent" -> stringResource(R.string.sidebar_recent)
                                            "favorites" -> stringResource(R.string.sidebar_favorites)
                                            else -> "Lipi"
                                        },
                                        scrollBehavior = scrollBehavior,
                                        navigationIcon = {
                                            if (screen == "home" && !wide) {
                                                HomeIconButton(Symbol.Menu, stringResource(R.string.home_toggle_sidebar), drawerState.isOpen, { drawerScope.launch { drawerState.open() } }, tag = "toggle-sidebar")
                                            }
                                        },
                                        actions = {
                                            HomeIconButton(Symbol.Search, stringResource(R.string.home_search_notebooks), searchMode == "text", {
                                                searchMode = if (searchMode == "text") "" else "text"; search = ""; tag = null
                                            }, tag = "search-notebooks")
                                            Box {
                                                HomeIconButton(Symbol.Dots, stringResource(R.string.home_library_menu), menu || sortMenu, { menu = !menu }, tag = "library-menu")
                                                val check: @Composable (Boolean) -> Unit = { on -> if (on) HomeSymbol(Symbol.Check, Modifier.size(18.dp), tint = style.accent) }
                                                DropdownMenu(menu, { menu = false }, modifier = Modifier.penPressureFilter()) {
                                                    DropdownMenuItem(text = { Text(stringResource(R.string.home_select)) }, modifier = Modifier.testTag("home-select"), onClick = { menu = false; selecting = true; selected = emptySet() })
                                                    DropdownMenuItem(text = { Text(stringResource(R.string.home_sort_by_current, sortName(preferences.sort))) }, modifier = Modifier.testTag("home-sort"),
                                                        trailingIcon = { HomeSymbol(Symbol.ChevronRight, Modifier.size(14.dp)) }, onClick = { menu = false; sortMenu = true })
                                                    HorizontalDivider(color = HomeHairline)
                                                    DropdownMenuItem(text = { Text(stringResource(R.string.home_view_grid)) }, modifier = Modifier.testTag("home-view-grid"), trailingIcon = { check(preferences.viewMode != "list") }, onClick = { menu = false; onPreferencesChange(preferences.copy(viewMode = "grid")) })
                                                    DropdownMenuItem(text = { Text(stringResource(R.string.home_view_list)) }, modifier = Modifier.testTag("home-view-list"), trailingIcon = { check(preferences.viewMode == "list") }, onClick = { menu = false; onPreferencesChange(preferences.copy(viewMode = "list")) })
                                                    HorizontalDivider(color = HomeHairline)
                                                    DropdownMenuItem(text = { Text(stringResource(R.string.home_search_tags)) }, modifier = Modifier.testTag("home-search-tags"), onClick = { menu = false; screen = "home"; folderId = null; searchMode = if (searchMode == "tags") "" else "tags" })
                                                    DropdownMenuItem(text = { Text(stringResource(R.string.template_hub_title)) }, modifier = Modifier.testTag("home-template-hub"), onClick = { menu = false; changeScreen("hub") })
                                                    DropdownMenuItem(text = { Text(stringResource(R.string.home_import_document)) }, onClick = { menu = false; onImport() })
                                                    DropdownMenuItem(text = { Text(stringResource(R.string.home_export_library)) }, modifier = Modifier.testTag("home-export-library-backup"), onClick = { menu = false; onExportLibraryBackup() })
                                                }
                                                DropdownMenu(sortMenu, { sortMenu = false }, modifier = Modifier.penPressureFilter()) {
                                                    Text(stringResource(R.string.home_sort_by), Modifier.padding(horizontal = 16.dp, vertical = 8.dp), fontSize = 12.sp, color = Muted)
                                                    HomeSort.all.forEach { (id, _) ->
                                                        DropdownMenuItem(text = { Text(sortName(id)) }, modifier = Modifier.testTag("home-sort-$id"), trailingIcon = { check(preferences.sort == id) },
                                                            onClick = { sortMenu = false; onPreferencesChange(preferences.copy(sort = id)) })
                                                    }
                                                }
                                            }
                                        },
                                    )
                                    val tabs = (if (onOpenBoard != null) segments + ("boards" to R.string.home_segment_live) else segments).map { (id, label) -> id to stringResource(label) }
                                    FolioToggleGroup(
                                        options = tabs.map { it.first },
                                        selected = segment,
                                        onSelected = { segment = it; notice = null },
                                        label = { id -> tabs.first { it.first == id }.second },
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).testTag("segment-group"),
                                        tag = { "segment-$it" },
                                    )
                                }
                                if (searchMode == "text") FolioSearchField(search, { search = it }, Modifier.padding(horizontal = 20.dp, vertical = 4.dp).testTag("library-search"),
                                    placeholder = stringResource(R.string.home_search_label))
                                if (searchMode == "tags") Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FolioChip(stringResource(R.string.home_all_tags), { tag = null }, variant = FolioChipVariant.Filter, selected = tag == null)
                                    allTags.forEach { value -> FolioChip(value, { tag = if (tag == value) null else value }, variant = FolioChipVariant.Filter, selected = tag == value) }
                                    if (allTags.isEmpty()) Text(stringResource(R.string.home_tags_hint), Modifier.padding(12.dp), fontSize = 12.sp, lineHeight = 16.sp, color = Muted)
                                    HomeIconButton(Symbol.Close, stringResource(R.string.home_close_tag_search), false, { searchMode = ""; tag = null }, tag = "close-tag-search")
                                }
                                // Asked once, the first time the library opens, until a field is picked or skipped.
                                if (professionPromptReady && preferences.profession == com.allient.lipi.Professions.UNSET) ProfessionDialog { onPreferencesChange(preferences.copy(profession = it)) }
                                val heading = when { currentFolder != null -> currentFolder.name; tag != null -> "#$tag"; else -> null }
                                if (heading != null || notice != null) Row(Modifier.fillMaxWidth().padding(start = 12.dp, end = 16.dp, bottom = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (currentFolder != null) HomeIconButton(Symbol.Back, stringResource(R.string.home_back_to_library), false, { folderId = parentFolderId; dragArmedId = null; notice = null }, tag = "back-to-library")
                                    Column(Modifier.weight(1f).padding(start = 6.dp)) {
                                        if (heading != null) Text(heading, fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        notice?.let { Text(it(), fontSize = 12.sp, lineHeight = 16.sp, color = Muted) }
                                    }
                                    if (currentFolder != null && !selecting) MenuCaret(stringResource(R.string.home_folder_options), { detailsFolderId = currentFolder.id })
                                    if (dragArmedId != null) HomeIconButton(Symbol.Close, stringResource(R.string.home_cancel_move), false, { dragArmedId = null; notice = null }, tag = "cancel-move")
                                    if (tag != null) HomeIconButton(Symbol.Close, stringResource(R.string.home_clear_tag_filter), false, { tag = null }, tag = "clear-tag-filter")
                                    if (notice != null && dragArmedId == null) HomeIconButton(Symbol.Close, stringResource(R.string.home_dismiss_message), false, { notice = null }, tag = "dismiss-message")
                                }
                                BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().nestedScroll(scrollBehavior.nestedScrollConnection)) {
                                    val grid = preferences.viewMode != "list"
                                    val compact = maxWidth < 480.dp
                                    val pad = if (compact) 16.dp else 28.dp
                                    val gap = if (!grid) 12.dp else if (compact) 14.dp else 22.dp
                                    val cell = if (compact) 100.dp else 112.dp
                                    val columns = if (grid) ((maxWidth - pad * 2 + gap) / (cell + gap)).toInt().coerceAtLeast(2) else if (maxWidth >= 720.dp) 2 else 1
                                    val itemSections = sections.count { it.key != "folders" && it.key != "parent" }
                                    if (segment == "boards" && onOpenBoard != null) BoardsGrid(boards.filter { query.isEmpty() || it.title.contains(query, true) },
                                        grid, columns, pad, gap, boardPreview, formatDate, onOpenBoard, onRenameBoard, onDeleteBoard)
                                    else LazyVerticalGrid(columns = GridCells.Fixed(columns), modifier = Modifier.fillMaxSize().testTag("notebook-grid"), contentPadding = PaddingValues(start = pad, end = pad, top = 4.dp, bottom = 112.dp),
                                        horizontalArrangement = Arrangement.spacedBy(gap), verticalArrangement = Arrangement.spacedBy(if (grid) 16.dp else 8.dp)) {
                                        sections.forEach { section ->
                                            val limit = if (grid) columns else columns * 4
                                            val foldKey = "$segment:${section.key}"
                                            val defaultOpen = when (section.key) { "parent" -> true; "folders" -> itemSections == 0; else -> segment != "all" || itemSections <= 1 || global }
                                            val foldable = section.key != "parent" && section.entries.size > limit
                                            val open = !foldable || (section.key == "folders" && dragArmedId != null) || (folds[foldKey] ?: defaultOpen)
                                            item(key = "header-${section.key}", span = { GridItemSpan(maxLineSpan) }) {
                                                SectionHeader(section.key, section.title, section.entries.size, foldable, open) { folds = folds + (foldKey to !open) }
                                            }
                                            val entryTile: @Composable (Entry) -> Unit = { entry ->
                                                val mark = if (selecting && entry.key != "folder:root") entry.key in selected else null
                                                when (entry) {
                                                    is FolderEntry -> {
                                                        val folder = entry.folder
                                                        val target = folder?.id ?: "root"
                                                        DisposableEffect(target) { onDispose { bounds.remove(target) } }
                                                        val openFolderLabel = stringResource(R.string.home_open_folder, folder?.name ?: upName)
                                                        LibraryTile(grid, folder?.name ?: upName, entry.detail, stringResource(R.string.home_options_for, folder?.name ?: upName), { if (folder != null) detailsFolderId = folder.id },
                                                            Modifier.onGloballyPositioned { bounds[target] = it.boundsInRoot() }
                                                                .combinedClickable(onClick = { if (selecting && folder != null) toggle(entry.key) else folderId = folder?.id ?: parentFolderId }, onLongClickLabel = stringResource(R.string.home_folder_options),
                                                                    onLongClick = { if (folder != null) detailsFolderId = folder.id })
                                                                .testTag("folder-$target").semantics { contentDescription = openFolderLabel },
                                                            mark, highlighted = dragId != null && bounds[target]?.contains(dragPoint) == true, previewBackground = com.allient.lipi.FolioColors.Tile) {
                                                            val covers = if (folder?.style == "mosaic") folderPreviews[folder.id].orEmpty() else emptyList()
                                                            if (covers.isNotEmpty()) FolderMosaic(covers, itemPreview, Modifier.fillMaxSize().testTag("folder-cover-preview-$target"))
                                                            else FolderArtwork(folder?.color ?: "sage", folder?.style ?: "classic", if (grid) Modifier.fillMaxWidth(.85f).aspectRatio(1.35f) else Modifier.fillMaxWidth(.9f).aspectRatio(1.35f))
                                                        }
                                                    }
                                                    is NoteEntry -> {
                                                        val note = entry.note
                                                        var cardBounds by remember { mutableStateOf(Rect.Zero) }
                                                        val openLabel = stringResource(R.string.home_open_item, note.title)
                                                        val pages = if (note.infinite) stringResource(R.string.home_infinite_badge) else "${note.currentPage.coerceIn(1, note.pageCount.coerceAtLeast(1))}/${note.pageCount}"
                                                        LibraryTile(grid, note.title, if (grid) note.dateLabel else "${if (note.favorite) "★ " else ""}${note.dateLabel} · $pages", stringResource(R.string.home_options_for, note.title), { detailsNoteId = note.id },
                                                            Modifier.onGloballyPositioned { cardBounds = it.boundsInRoot() }
                                                                .then(if (dragArmedId == note.id) Modifier.pointerInput(note.id, folderId, folders) {
                                                                    detectDragGestures(
                                                                        onDragStart = { local -> dragId = note.id; dragPoint = cardBounds.topLeft + local },
                                                                        onDragEnd = {
                                                                            val targets = folderMatches.map { it.id } + listOfNotNull("root".takeIf { folderId != null })
                                                                            val target = targets.firstOrNull { bounds[it]?.contains(dragPoint) == true }
                                                                            if (target != null) { onMove(note.id, if (target == "root") parentFolderId else target); notice = { stringResource(R.string.home_notice_notebook_moved) } } else notice = { stringResource(R.string.home_notice_no_folder) }
                                                                            dragId = null; dragArmedId = null
                                                                        }, onDragCancel = { dragId = null; dragArmedId = null; notice = null },
                                                                        onDrag = { change, amount -> change.consume(); dragPoint += amount },
                                                                    )
                                                                } else Modifier.combinedClickable(onClick = { if (selecting) toggle(entry.key) else onOpen(note.id) }, onLongClickLabel = stringResource(R.string.home_notebook_options),
                                                                    onLongClick = { if (selecting) toggle(entry.key) else detailsNoteId = note.id }))
                                                                .testTag("notebook-${note.id}").semantics { contentDescription = openLabel },
                                                            mark, highlighted = dragArmedId == note.id, silhouette = if (note.infinite) TileSilhouette.Canvas else TileSilhouette.Notebook) {
                                                            // A canvas keeps a frame of its dot-grid paper around the drawing.
                                                            thumbnail(note.id, Modifier.fillMaxSize().padding(if (grid) 8.dp else 3.dp).then(if (grid && note.infinite) Modifier.padding(6.dp) else Modifier))
                                                            if (grid) {
                                                                TileBadge(pages, Modifier.align(Alignment.BottomStart))
                                                                TileBadge(if (note.infinite) "∞" else stringResource(R.string.home_badge_note), Modifier.align(Alignment.TopStart), filled = note.infinite,
                                                                    tag = "notebook-kind-${note.id}", pill = note.infinite,
                                                                    description = if (note.infinite) stringResource(R.string.home_badge_canvas) else null)
                                                                if (note.favorite && mark == null) HomeSymbol(Symbol.Star, Modifier.align(Alignment.TopEnd).padding(8.dp).size(18.dp), folderFill = true)
                                                            }
                                                        }
                                                    }
                                                    is BookEntry -> {
                                                        val book = entry.book
                                                        val progress = "${(book.progress * 100).roundToInt()}%"
                                                        val openLabel = stringResource(R.string.home_open_item, book.title)
                                                        LibraryTile(grid, book.title, if (book.missing) stringResource(R.string.home_book_missing) else if (grid) book.dateLabel else (if (book.favorite) "★ " else "") + stringResource(R.string.home_book_list_detail, book.format.uppercase(), progress, book.dateLabel),
                                                            stringResource(R.string.home_options_for, book.title), { detailsBookId = book.id },
                                                            Modifier.combinedClickable(onClick = { if (selecting) toggle(entry.key) else onOpenBook(book.id) }, onLongClickLabel = stringResource(R.string.home_book_options),
                                                                onLongClick = { if (selecting) toggle(entry.key) else detailsBookId = book.id })
                                                                .testTag("book-${book.id}").semantics { contentDescription = openLabel },
                                                            mark, subtitleColor = if (book.missing) HomeDanger else Muted, previewBackground = com.allient.lipi.FolioColors.Tile, silhouette = TileSilhouette.Book) {
                                                            bookCover(book.id, Modifier.fillMaxSize())
                                                            if (grid) {
                                                                TileBadge(book.format.uppercase(), Modifier.align(Alignment.BottomStart).padding(bottom = 4.dp))
                                                                if (mark == null) TileBadge(progress, Modifier.align(Alignment.TopEnd))
                                                                if (book.favorite && mark == null) HomeSymbol(Symbol.Star, Modifier.align(Alignment.TopStart).padding(8.dp).size(18.dp), folderFill = true)
                                                                Box(Modifier.align(Alignment.BottomStart).fillMaxWidth(book.progress.coerceIn(0f, 1f)).height(4.dp).background(style.accent))
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            // Folded in grid view, a section is one row that scrolls sideways through all its items, so
                                            // nothing needs Unfold to be reached; Unfold still shows the whole section as a grid.
                                            if (grid && !open) item(key = "row-${section.key}", span = { GridItemSpan(maxLineSpan) }) {
                                                val tileWidth = (maxWidth - pad * 2 - gap * (columns - 1)) / columns
                                                LazyRow(Modifier.requiredWidth(maxWidth).testTag("section-row-${section.key}"), contentPadding = PaddingValues(horizontal = pad),
                                                    horizontalArrangement = Arrangement.spacedBy(gap)) {
                                                    items(section.entries, key = { it.key }) { entry -> Box(Modifier.width(tileWidth)) { entryTile(entry) } }
                                                }
                                            }
                                            else items(if (open) section.entries else section.entries.take(limit), key = { it.key }) { entry -> entryTile(entry) }
                                            item(key = "gap-${section.key}", span = { GridItemSpan(maxLineSpan) }) { Spacer(Modifier.height(4.dp)) }
                                        }
                                        if (sections.isEmpty()) item(key = "empty", span = { GridItemSpan(maxLineSpan) }) {
                                            PaperHeroEmpty(
                                                title = stringResource(when {
                                                    global -> R.string.home_empty_search
                                                    view == HomeView.Favorites -> R.string.home_empty_favorites
                                                    view == HomeView.Recent -> R.string.home_empty_recent
                                                    currentFolder != null -> R.string.home_empty_folder
                                                    segment == "books" -> R.string.home_empty_books
                                                    else -> R.string.home_empty
                                                }),
                                                hint = stringResource(if (segment == "books") R.string.home_empty_books_hint else R.string.home_empty_hint),
                                                actions = if (global) emptyList() else listOf(
                                                    FolioButtonGroupItem(stringResource(R.string.home_new_notebook), { newNote(false) }, Symbol.NewNotebook.icon),
                                                    FolioButtonGroupItem(stringResource(R.string.home_new_canvas), { newNote(true) }, Symbol.NewCanvas.icon),
                                                ),
                                            )
                                        }
                                    }
                                    if (!selecting) Box(Modifier.align(Alignment.BottomEnd).padding(end = 24.dp, bottom = 24.dp)) {
                                        val createLabel = stringResource(R.string.home_create)
                                        val fabItems = buildList {
                                            if (segment == "boards" && onOpenBoard != null) add(FolioFabMenuItem(stringResource(R.string.boards_new_title), Symbol.Hub.icon, { newBoard = true }, tag = "home-new-board"))
                                            else {
                                                add(FolioFabMenuItem(stringResource(R.string.home_new_notebook), Symbol.NewNotebook.icon, { newNote(false) }, tag = "home-new-notebook"))
                                                add(FolioFabMenuItem(stringResource(R.string.home_new_canvas), Symbol.NewCanvas.icon, { newNote(true) }, tag = "home-new-canvas"))
                                                add(FolioFabMenuItem(stringResource(R.string.home_new_folder), Symbol.NewFolder.icon, { editedFolderId = null; folderDialog = true }, tag = "home-new-folder"))
                                                add(FolioFabMenuItem(stringResource(R.string.home_import_pdf_notebook), Symbol.ImportAsNotebook.icon, { onImportPdfNotebook(currentFolder?.id) }, tag = "home-import-pdf-notebook"))
                                                add(FolioFabMenuItem(stringResource(R.string.home_import_book), Symbol.ImportBook.icon, { onImportBook(currentFolder?.id) }, tag = "home-import-book"))
                                                add(FolioFabMenuItem(stringResource(R.string.home_import_backup), Symbol.ImportBackup.icon, { onImport() }, tag = "home-import"))
                                            }
                                        }
                                        FolioFabMenu(expanded = fabMenu, onExpandedChange = { fabMenu = it }, items = fabItems,
                                            icon = Symbol.Plus.icon, contentDescription = createLabel, modifier = Modifier.testTag("create-notebook"))
                                    }
                                    if (newBoard) BoardNameDialog(stringResource(R.string.boards_new_title), "", stringResource(R.string.home_create), onDismiss = { newBoard = false }) { newBoard = false; onNewBoard(it) }
                                }
                                if (isSaving) Row(Modifier.padding(horizontal = 24.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                    com.allient.lipi.FolioLoading(Modifier.size(14.dp), color = style.accent)
                                    Text(stringResource(R.string.home_saving), Modifier.padding(start = 8.dp), fontSize = 10.sp, lineHeight = 14.sp, color = Muted)
                                }
                            }
                        }
                        if (wide) {
                            // From 840 dp the folder tree is a supporting pane beside the library, not a drawer.
                            val directive = calculatePaneScaffoldDirective(currentWindowAdaptiveInfo())
                            ListDetailPaneScaffold(
                                directive = directive,
                                value = ThreePaneScaffoldValue(PaneAdaptedValue.Expanded, PaneAdaptedValue.Expanded, PaneAdaptedValue.Hidden),
                                listPane = { AnimatedPane(Modifier.fillMaxSize()) { FolderDrawer(folders, folderId, Modifier.fillMaxSize(), onSelectFolder = selectFolder, onCreateFolder = createFolder) } },
                                detailPane = { AnimatedPane(Modifier.fillMaxSize()) { library() } },
                            )
                        } else library()
                    }
                }
            }
            if (topLevel) {
                NavigationSuiteScaffold(
                    navigationSuiteItems = {
                        item(selected = screen == "home", onClick = { selectDestination("home") }, icon = { HomeSymbol(Symbol.Notes, Modifier.size(22.dp)) },
                            label = { Text(stringResource(R.string.nav_library)) }, modifier = Modifier.testTag("nav-library"))
                        item(selected = screen == "recent", onClick = { selectDestination("recent") }, icon = { HomeSymbol(Symbol.Clock, Modifier.size(22.dp)) },
                            label = { Text(stringResource(R.string.sidebar_recent)) }, modifier = Modifier.testTag("sidebar-recent"))
                        item(selected = screen == "favorites", onClick = { selectDestination("favorites") }, icon = { HomeSymbol(Symbol.Star, Modifier.size(22.dp)) },
                            label = { Text(stringResource(R.string.sidebar_favorites)) }, modifier = Modifier.testTag("sidebar-favorites"))
                        item(selected = screen == "settings", onClick = { selectDestination("settings") }, icon = { HomeSymbol(Symbol.Gear, Modifier.size(22.dp)) },
                            label = { Text(stringResource(R.string.nav_settings)) }, modifier = Modifier.testTag("nav-settings"))
                    },
                    layoutType = when {
                        maxWidth < 600.dp -> NavigationSuiteType.NavigationBar
                        !wide -> NavigationSuiteType.NavigationRail
                        else -> NavigationSuiteType.WideNavigationRailExpanded
                    },
                ) { body() }
            } else body()
        }
        if (dragId != null) Surface(Modifier.offset { IntOffset((dragPoint.x - rootOrigin.x).roundToInt(), (dragPoint.y - rootOrigin.y).roundToInt()) }.widthIn(max = 180.dp), shadowElevation = 6.dp, color = style.soft, shape = RoundedCornerShape(style.card)) {
            Text(notebooks.firstOrNull { it.id == dragId }?.title.orEmpty(), Modifier.padding(12.dp), fontSize = 12.sp, lineHeight = 16.sp)
        }
    }
    val trashNote = if (preferences.trashRetentionDays > 0) pluralStringResource(R.plurals.home_restore_for_days, preferences.trashRetentionDays, preferences.trashRetentionDays) else stringResource(R.string.home_restore_until_empty)
    detailsNoteId?.let { id -> liveNotes.firstOrNull { it.id == id }?.let { note ->
        LibraryDetailsDialog(note.title, if (note.infinite) stringResource(R.string.home_details_infinite) else pluralStringResource(R.plurals.home_details_pages, note.pageCount, note.pageCount, note.currentPage),
            stringResource(if (note.infinite) R.string.home_type_infinite_notebook else R.string.home_type_notebook), note.dateLabel,
            preview = { modifier -> thumbnail(note.id, modifier) }, onDismiss = { detailsNoteId = null },
            actions = listOf(
                DetailAction(Symbol.Open, stringResource(R.string.home_open), "open") { detailsNoteId = null; onOpen(id) },
                DetailAction(Symbol.Trash, stringResource(R.string.home_delete), "delete") { detailsNoteId = null; deleteId = id },
                DetailAction(Symbol.Folder, stringResource(R.string.home_move), "move") { detailsNoteId = null; moveId = id },
                DetailAction(Symbol.Copy, stringResource(R.string.home_copy), "copy") { detailsNoteId = null; onCopy(id) },
                DetailAction(Symbol.Rename, stringResource(R.string.home_rename), "rename") { detailsNoteId = null; renameTitle = note.title; renameId = id },
                DetailAction(Symbol.Share, stringResource(R.string.home_share_export), "share-and-export") { detailsNoteId = null; exportId = id },
                DetailAction(Symbol.Star, stringResource(if (note.favorite) R.string.home_unfavorite else R.string.home_favorites_action), if (note.favorite) "unfavorite" else "favorites", active = note.favorite) { onFavorite(id) },
            ))
    } }
    detailsBookId?.let { id -> liveBooks.firstOrNull { it.id == id }?.let { book ->
        LibraryDetailsDialog(book.title, listOfNotNull(book.author.takeIf { it.isNotBlank() }, if (book.format == "pdf") pluralStringResource(R.plurals.home_page_count, book.pageCount, book.pageCount) else null,
                stringResource(R.string.home_percent_read, "${(book.progress * 100).roundToInt()}%")).joinToString(" · "),
            stringResource(R.string.home_type_book, book.format.uppercase()), if (book.missing) stringResource(R.string.home_book_missing) else book.dateLabel,
            preview = { modifier -> bookCover(book.id, modifier) }, onDismiss = { detailsBookId = null },
            actions = listOf(
                DetailAction(Symbol.Open, stringResource(R.string.home_open), "open") { detailsBookId = null; onOpenBook(id) },
                DetailAction(Symbol.Trash, stringResource(R.string.home_delete), "delete") { detailsBookId = null; deleteBookId = id },
                DetailAction(Symbol.Folder, stringResource(R.string.home_move), "move") { detailsBookId = null; moveBookId = id },
                DetailAction(Symbol.Star, stringResource(if (book.favorite) R.string.home_unfavorite else R.string.home_favorites_action), if (book.favorite) "unfavorite" else "favorites", active = book.favorite) { onFavoriteBook(id, !book.favorite) },
            ))
    } }
    detailsFolderId?.let { id -> folders.firstOrNull { it.id == id }?.let { folder ->
        val contents = liveNotes.filter { placed(it.folderId) == id }
        val bookCount = liveBooks.count { placed(it.folderId) == id }
        LibraryDetailsDialog(folder.name, stringResource(R.string.home_folder_contents, pluralStringResource(R.plurals.home_count_notebooks, contents.size, contents.size), pluralStringResource(R.plurals.home_count_books, bookCount, bookCount)),
            stringResource(R.string.home_type_folder), contents.maxByOrNull { it.updatedAt }?.dateLabel ?: stringResource(R.string.home_no_notebooks_yet), isFolder = true,
            preview = { modifier ->
                val previews = folderPreviews[id].orEmpty()
                if (folder.style == "mosaic" && previews.isNotEmpty()) FolderMosaic(previews, itemPreview, modifier)
                else Box(modifier, contentAlignment = Alignment.Center) { FolderArtwork(folder.color, folder.style, Modifier.size(100.dp, 76.dp)) }
            },
            onDismiss = { detailsFolderId = null }, actions = listOf(
                DetailAction(Symbol.Open, stringResource(R.string.home_open), "open") { detailsFolderId = null; screen = "home"; folderId = id },
                DetailAction(Symbol.Folder, stringResource(R.string.home_move), "move") { detailsFolderId = null; moveFolderId = id },
                DetailAction(Symbol.Rename, stringResource(R.string.home_edit_folder), "edit-folder") { detailsFolderId = null; editedFolderId = folder.id; folderDialog = true },
                DetailAction(Symbol.Trash, stringResource(R.string.home_delete), "delete") { detailsFolderId = null; deleteFolderId = id },
            ))
    } }
    exportId?.let { id -> AlertDialog(onDismissRequest = { exportId = null }, title = { Text(stringResource(R.string.home_share_export)) }, text = {
        Column { listOf("pdf" to R.string.home_export_pdf, "png" to R.string.home_export_png, "folio" to R.string.home_export_folio).forEach { (format, label) ->
            TextButton(onClick = { exportId = null; onExport(id, format) }) { Text(stringResource(label)) }
        } }
    }, confirmButton = { TextButton(onClick = { exportId = null }) { Text(stringResource(R.string.home_cancel)) } }) }
    renameId?.let { id -> AlertDialog(onDismissRequest = { renameId = null }, title = { Text(stringResource(R.string.home_rename_notebook)) }, text = {
        OutlinedTextField(renameTitle, { renameTitle = it }, label = { Text(stringResource(R.string.home_notebook_name)) }, singleLine = true, shape = RoundedCornerShape(16.dp))
    }, confirmButton = { TextButton(enabled = renameTitle.isNotBlank(), onClick = { onRename(id, renameTitle.trim()); renameId = null }) { Text(stringResource(R.string.home_save)) } }, dismissButton = { TextButton(onClick = { renameId = null }) { Text(stringResource(R.string.home_cancel)) } }) }
    deleteFolderId?.let { id -> AlertDialog(onDismissRequest = { deleteFolderId = null }, title = { Text(stringResource(R.string.home_trash_folder_title)) },
        text = { Text(stringResource(R.string.home_trash_folder_text)) },
        confirmButton = { TextButton(modifier = Modifier.testTag("confirm-delete-folder"), onClick = {
            onTrash("folder", setOf(id)); if (folderId == id) folderId = null; deleteFolderId = null
        }) { Text(stringResource(R.string.home_move_to_trash)) } }, dismissButton = { TextButton(onClick = { deleteFolderId = null }) { Text(stringResource(R.string.home_cancel)) } }) }
    if (folderDialog) FolderEditorDialog(existing = editedFolder, folders = folders, onDismiss = { folderDialog = false }, onSave = { name, color, style ->
            val edit = editedFolder
            val updated = if (edit != null) settings.folders.map { if (it.id == edit.id) it.copy(name = name, color = color, style = style) else it } else {
                val id = generateSequence(1) { it + 1 }.map { "folder-$it" }.first { id -> settings.folders.none { it.id == id } }
                settings.folders + NoteFolder(id, name, color, style, parentId = currentFolder?.id?.takeIf { screen == "home" })
            }
            onSettingsChange(settings.copy(folders = updated)); folderDialog = false
    }, contentPreview = { modifier ->
        val covers = editedFolder?.let { folderPreviews[it.id] }.orEmpty()
        if (covers.isNotEmpty()) FolderMosaic(covers, itemPreview, modifier)
        else FolderMosaic(listOf(stringResource(R.string.home_badge_note), "PDF", stringResource(R.string.home_badge_canvas), "EPUB"), { format, cell ->
            Box(cell.background(style.soft).padding(4.dp), contentAlignment = Alignment.Center) {
                HomeSymbol(Symbol.Book, Modifier.size(20.dp), tint = style.accent)
                Text(format, Modifier.align(Alignment.BottomCenter), fontSize = 7.sp, color = style.accent)
            }
        }, modifier)
    })
    deleteId?.let { id -> AlertDialog(onDismissRequest = { deleteId = null }, title = { Text(stringResource(R.string.home_trash_notebook_title)) }, text = { Text(trashNote) },
        confirmButton = { TextButton(modifier = Modifier.testTag("confirm-delete-notebook"), onClick = { onTrash("note", setOf(id)); deleteId = null }) { Text(stringResource(R.string.home_move_to_trash)) } },
        dismissButton = { TextButton(onClick = { deleteId = null }) { Text(stringResource(R.string.home_cancel)) } }) }
    deleteBookId?.let { id -> AlertDialog(onDismissRequest = { deleteBookId = null }, title = { Text(stringResource(R.string.home_trash_book_title)) }, text = { Text(stringResource(R.string.home_trash_book_text, trashNote)) },
        confirmButton = { TextButton(modifier = Modifier.testTag("confirm-delete-book"), onClick = { onTrash("book", setOf(id)); deleteBookId = null }) { Text(stringResource(R.string.home_move_to_trash)) } },
        dismissButton = { TextButton(onClick = { deleteBookId = null }) { Text(stringResource(R.string.home_cancel)) } }) }
    if (bulkDelete) AlertDialog(onDismissRequest = { bulkDelete = false }, title = { Text(pluralStringResource(R.plurals.home_bulk_trash_title, selected.size, selected.size)) },
        text = {
            val restore = if (preferences.trashRetentionDays > 0) pluralStringResource(R.plurals.home_restore_them_for_days, preferences.trashRetentionDays, preferences.trashRetentionDays) else stringResource(R.string.home_restore_them_until_empty)
            Text(listOfNotNull(stringResource(R.string.home_bulk_trash_folders_note).takeIf { ids("folder").isNotEmpty() }, restore).joinToString(" "))
        },
        confirmButton = { TextButton(modifier = Modifier.testTag("confirm-bulk-delete"), onClick = {
            listOf("note", "book", "folder").forEach { kind -> ids(kind).takeIf { it.isNotEmpty() }?.let { onTrash(kind, it) } }
            val count = selected.size
            notice = { pluralStringResource(R.plurals.home_notice_moved_to_trash, count, count) }; bulkDelete = false; exitSelection()
        }) { Text(stringResource(R.string.home_move_to_trash)) } }, dismissButton = { TextButton(onClick = { bulkDelete = false }) { Text(stringResource(R.string.home_cancel)) } })
    // [exclude]: folders being moved and their subfolders, which can't be their own destination.
    val moveTargets: @Composable (Set<String>, (String?) -> Unit) -> Unit = { exclude, pick ->
        Column(Modifier.heightIn(max = 400.dp).verticalScroll(rememberScrollState())) {
            TextButton(onClick = { pick(null) }) { Text(stringResource(R.string.home_main_library)) }
            folders.folderTree().filter { (folder, _) -> folder.id !in exclude }.forEach { (folder, depth) -> TextButton(onClick = { pick(folder.id) }, Modifier.padding(start = (depth * 16).dp)) { Text(folder.name, maxLines = 1, overflow = TextOverflow.Ellipsis) } }
        }
    }
    if (bulkMove) AlertDialog(onDismissRequest = { bulkMove = false }, title = { Text(stringResource(R.string.home_move_to_folder)) }, text = {
        moveTargets(folders.withSubfolders(ids("folder"))) { target ->
            ids("note").forEach { onMove(it, target) }; ids("book").forEach { onMoveBook(it, target) }
            if (ids("folder").isNotEmpty()) onSettingsChange(settings.copy(folders = settings.folders.moveFolders(ids("folder"), target)))
            val name = folders.firstOrNull { it.id == target }?.name
            notice = { if (name != null) stringResource(R.string.home_notice_moved_to, name) else stringResource(R.string.home_notice_moved_to_main) }
            bulkMove = false; exitSelection()
        }
    }, confirmButton = { TextButton(onClick = { bulkMove = false }) { Text(stringResource(R.string.home_cancel)) } })
    moveId?.let { id -> AlertDialog(onDismissRequest = { moveId = null }, title = { Text(stringResource(R.string.home_move_to_folder)) }, text = {
        Column {
            TextButton(onClick = {
                screen = "home"; folderId = liveNotes.firstOrNull { it.id == id }?.folderId?.let(::placed)
                dragArmedId = id; moveId = null; notice = { stringResource(R.string.home_notice_drag_hint) }
            }) { Text(stringResource(R.string.home_drag_on_home)) }
            moveTargets(emptySet()) { target -> onMove(id, target); moveId = null }
        }
    }, confirmButton = { TextButton(onClick = { moveId = null }) { Text(stringResource(R.string.home_cancel)) } }) }
    moveBookId?.let { id -> AlertDialog(onDismissRequest = { moveBookId = null }, title = { Text(stringResource(R.string.home_move_book_title)) }, text = {
        moveTargets(emptySet()) { target -> onMoveBook(id, target); moveBookId = null }
    }, confirmButton = { TextButton(onClick = { moveBookId = null }) { Text(stringResource(R.string.home_cancel)) } }) }
    moveFolderId?.let { id -> AlertDialog(onDismissRequest = { moveFolderId = null }, title = { Text(stringResource(R.string.home_move_folder_title)) }, text = {
        moveTargets(folders.withSubfolders(setOf(id))) { target ->
            onSettingsChange(settings.copy(folders = settings.folders.moveFolders(setOf(id), target)))
            val name = folders.firstOrNull { it.id == target }?.name
            notice = { if (name != null) stringResource(R.string.home_notice_moved_to, name) else stringResource(R.string.home_notice_moved_to_main) }
            moveFolderId = null
        }
    }, confirmButton = { TextButton(onClick = { moveFolderId = null }) { Text(stringResource(R.string.home_cancel)) } }) }
    }
}

internal fun DrawScope.drawInfinitePaper(paper: InfinitePaper, gapScale: Float = 1f) {
    drawRect(Color(paper.background))
    if (paper.pattern == "blank") return
    val gap = size.width * paper.gapFraction * gapScale
    val marks = PagePaper.canvasMarks(paper.color, preview = true)
    val dot = Color(marks.dot); val rule = Color(marks.rule); val major = Color(marks.major)
    val dpx = 1f
    when (paper.pattern) {
        "dots" -> { var y = gap / 2; while (y < size.height) { var x = gap / 2; while (x < size.width) { drawCircle(dot, 1.4f, Offset(x, y)); x += gap }; y += gap } }
        "lines" -> { var y = gap; while (y < size.height) { drawLine(rule, Offset(0f, y), Offset(size.width, y), dpx); y += gap } }
        else -> {
            var i = 0; var y = 0f
            while (y < size.height) { drawLine(if (paper.pattern == "sheet" && i % 5 == 0) major else rule, Offset(0f, y), Offset(size.width, y), dpx); y += gap; i++ }
            i = 0; var x = 0f
            while (x < size.width) { drawLine(if (paper.pattern == "sheet" && i % 5 == 0) major else rule, Offset(x, 0f), Offset(x, size.height), dpx); x += gap; i++ }
        }
    }
}

@Composable
private fun TemplateHub(settings: LibrarySettings, onSettingsChange: (LibrarySettings) -> Unit, templatePreview: (@Composable (String, Modifier) -> Unit)?, onBack: () -> Unit, onUse: (String) -> Unit) {
    var category by rememberSaveable { mutableStateOf("General") }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().height(76.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            HomeIconButton(Symbol.Back, stringResource(R.string.template_back_from_hub), false, onBack, tag = "back-from-template-hub")
            Text(stringResource(R.string.template_hub_title), Modifier.weight(1f), fontSize = 17.sp, lineHeight = 21.sp, fontWeight = FontWeight.Medium, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            HomeIconButton(Symbol.Download, stringResource(R.string.template_recent), category == "Recent", { category = "Recent" }, tag = "recent-templates")
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            NotebookTemplateCatalog.categories.forEach { value -> TextButton(onClick = { category = value }, colors = ButtonDefaults.textButtonColors(contentColor = Ink)) {
                Text(templateCategoryName(value), fontSize = 12.sp, lineHeight = 16.sp, fontWeight = if (category == value) FontWeight.Bold else FontWeight.Normal, modifier = Modifier.then(if (category == value) Modifier.border(1.dp, Line, RoundedCornerShape(12.dp)).padding(6.dp) else Modifier.padding(6.dp)))
            } }
        }
        HorizontalDivider(color = Line)
        val shown = if (category == "Recent") NotebookTemplateCatalog.inCategory("Recent", settings.downloaded.toList()) else NotebookTemplateCatalog.inCategory(category).filter { it.id != "blank" }
        LazyVerticalGrid(GridCells.Adaptive(166.dp), contentPadding = PaddingValues(20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(shown, key = { it.id }) { paper -> Column(Modifier.border(1.dp, Ink, RoundedCornerShape(20.dp)).padding(10.dp)) {
                TemplatePreview(paper.id, templatePreview, Modifier.fillMaxWidth().aspectRatio(.75f).background(com.allient.lipi.FolioColors.Tile).padding(8.dp))
                Text(templateName(paper), Modifier.padding(top = 10.dp), fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.Medium)
                Text(stringResource(R.string.template_ready), Modifier.padding(top = 8.dp).border(1.dp, Line, RoundedCornerShape(8.dp)).padding(horizontal = 6.dp, vertical = 2.dp), fontSize = 9.sp, lineHeight = 13.sp, color = Muted)
                Spacer(Modifier.height(38.dp))
                val downloaded = paper.id in settings.downloaded
                OutlinedButton(onClick = { if (downloaded) onUse(paper.id) else onSettingsChange(settings.copy(downloaded = settings.downloaded + paper.id)) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("download-template-${paper.id}"), shape = RoundedCornerShape(16.dp), contentPadding = PaddingValues(4.dp)) { Text(stringResource(if (downloaded) R.string.template_use else R.string.template_add), fontSize = 12.sp, lineHeight = 16.sp) }
            } }
            if (shown.isEmpty()) item(span = { GridItemSpan(maxLineSpan) }) { Text(stringResource(R.string.template_no_recent_hub), Modifier.padding(16.dp), fontSize = 13.sp, lineHeight = 17.sp, color = Muted) }
        }
    }
}

@Composable
private fun TemplatePreview(template: String, override: (@Composable (String, Modifier) -> Unit)?, modifier: Modifier = Modifier) {
    if (override != null) { override(template, modifier); return }
    if (template in setOf("daily", "time-block", "weekly", "monthly", "habit", "priority", "kanban", "revision", "vocabulary", "lab", "graph", "hex-grid", "sketch", "mind-map", "comic")) {
        PaperTemplatePreview(template, modifier)
    } else PaperPreview(template, modifier)
}

@Composable
fun PaperPreview(template: String, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    val headingText = templateHeading(template)
    Canvas(modifier.background(Color.White)) { // a page: stays white in every theme
        val ink = Color(0xFFB6BDBA)
        val spacing = size.width / when (template) { "wide-ruled", "english", "custom-ruled" -> 15f; else -> 24f }
        val left = size.width * .07f; val right = size.width * .93f
        fun heading(text: String) { drawText(measurer, text, topLeft = Offset(left, size.height * .035f), style = TextStyle(color = Ink, fontSize = (size.width * .065f).toSp(), fontWeight = FontWeight.Medium)) }
        fun ruled(top: Float = size.height * .08f, bottom: Float = size.height * .94f, gap: Float = spacing) {
            var y = top
            while (y < bottom) { drawLine(ink, Offset(left, y), Offset(right, y), 1f); y += gap }
            if (template == "english") { var y2 = top + gap * .5f; while (y2 < bottom) { drawLine(Color(0xFFE3B6B6), Offset(left, y2), Offset(right, y2), 1f); y2 += gap } }
        }
        when (template) {
            "blank" -> Unit
            "margin-ruled" -> {
                var y = size.height * .09f
                while (y < size.height * .95f) { drawLine(ink, Offset(0f, y), Offset(size.width, y), 1f); y += spacing }
                drawLine(Color(0xFFDC8C8C), Offset(size.width * .14f, 0f), Offset(size.width * .14f, size.height), 1f)
            }
            "todo" -> { heading(headingText); for (i in 0..12) { val y = size.height * .16f + i * size.height * .058f; drawRect(ink, Offset(left, y), androidx.compose.ui.geometry.Size(size.width * .025f, size.width * .025f), style = Stroke(1f)); drawLine(ink, Offset(left + size.width * .08f, y + size.width * .025f), Offset(right, y + size.width * .025f), 1f) } }
            "meeting" -> { heading(headingText); drawLine(ink, Offset(left, size.height * .14f), Offset(right, size.height * .14f), 1f); drawLine(ink, Offset(left, size.height * .18f), Offset(right, size.height * .18f), 1f); ruled(size.height * .25f); drawLine(ink, Offset(size.width * .72f, size.height * .25f), Offset(size.width * .72f, size.height * .94f), 1f) }
            "daily", "weekly", "project" -> {
                heading(headingText)
                val top = size.height * .14f; val bottom = size.height * .92f
                val columns = if (template == "weekly") 5 else 2
                for (i in 0..columns) { val x = left + (right - left) * i / columns; drawLine(ink, Offset(x, top), Offset(x, bottom), 1f) }
                for (i in 0..5) { val y = top + (bottom - top) * i / 5; drawLine(ink, Offset(left, y), Offset(right, y), 1f) }
            }
            "cornell" -> { heading(headingText); ruled(size.height * .12f, size.height * .92f); drawLine(ink, Offset(size.width * .3f, size.height * .12f), Offset(size.width * .3f, size.height * .78f), 1.2f); drawLine(ink, Offset(left, size.height * .78f), Offset(right, size.height * .78f), 1.2f) }
            "lecture", "reading" -> { heading(headingText); drawLine(ink, Offset(left, size.height * .12f), Offset(right, size.height * .12f), 1f); ruled(size.height * .18f); if (template == "reading") drawLine(ink, Offset(size.width * .68f, size.height * .18f), Offset(size.width * .68f, size.height * .92f), 1f) }
            "isometric" -> { val step = size.width / 12f; var y = -size.height; while (y < size.height * 2) { drawLine(ink, Offset(0f, y), Offset(size.width, y + size.width), 1f); drawLine(ink, Offset(0f, y), Offset(size.width, y - size.width), 1f); y += step } }
            "music" -> { val staffGap = size.height / 12f; for (staff in 0..2) for (line in 0..4) { val y = size.height * .12f + staff * staffGap * 3f + line * staffGap * .35f; drawLine(ink, Offset(left, y), Offset(right, y), 1f) } }
            "storyboard" -> { for (row in 0..2) for (col in 0..1) { val x = left + col * size.width * .44f; val y = size.height * .08f + row * size.height * .29f; drawRoundRect(ink, topLeft = Offset(x, y), size = androidx.compose.ui.geometry.Size(size.width * .4f, size.height * .22f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f), style = Stroke(1f)) } }
            "grid", "big-grid", "math-grid", "custom-grid" -> {
                val step = size.width / if (template == "big-grid") 12f else 24f
                var y = step; while (y < size.height) { drawLine(ink, Offset(0f, y), Offset(size.width, y), 1f); y += step }
                var x = step; while (x < size.width) { drawLine(ink, Offset(x, 0f), Offset(x, size.height), 1f); x += step }
            }
            "dots", "custom-dots" -> { var y = spacing; while (y < size.height) { var x = spacing; while (x < size.width) { drawCircle(ink, radius = 1f, center = Offset(x, y)); x += spacing }; y += spacing } }
            else -> ruled(gap = spacing)
        }
    }
}

/** [tag] gives the test tag `home-<tag>`, which stays English whatever the app language. */
@Composable
internal fun HomeIconButton(symbol: Symbol, label: String, selected: Boolean, onClick: () -> Unit, tag: String) {
    val style = LocalHomeStyle.current
    IconButton(onClick = onClick, modifier = Modifier.size(48.dp).testTag("home-$tag").semantics { contentDescription = label }) {
        Box(Modifier.size(36.dp).background(if (selected) style.soft else Color.Transparent, RoundedCornerShape(style.item)), contentAlignment = Alignment.Center) {
            HomeSymbol(symbol, Modifier.size(22.dp), tint = if (selected) style.accent else Ink)
        }
    }
}

/** Folio's library icons: Lucide line icons. [folderFill] paints the shape yellow (favourite star). */
@Composable
internal fun HomeSymbol(symbol: Symbol, modifier: Modifier, folderFill: Boolean = false, tint: Color = Ink) =
    LucideGlyph(symbol.icon, modifier, tint, fill = if (folderFill) Color(0xFFF2C94C) else null)

/** [tag] gives the test tag `details-<tag>`. */
private data class DetailAction(val icon: Symbol, val label: String, val tag: String, val active: Boolean = false, val run: () -> Unit)

@Composable
private fun LibraryDetailsDialog(
    title: String, information: String, type: String, updated: String,
    preview: @Composable (Modifier) -> Unit, onDismiss: () -> Unit, actions: List<DetailAction>, isFolder: Boolean = false,
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        FolioDialogSurface(Modifier.fillMaxWidth(.94f).widthIn(max = 760.dp).heightIn(max = 740.dp)) {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Box(Modifier.fillMaxWidth().height(64.dp), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.home_details_title), fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                    Box(Modifier.align(Alignment.CenterEnd).padding(end = 12.dp)) { HomeIconButton(Symbol.Close, stringResource(R.string.home_close_details), false, onDismiss, tag = "close-details") }
                }
                HorizontalDivider(color = Line.copy(alpha = .5f))
                Text(title, Modifier.padding(horizontal = 24.dp, vertical = 18.dp), fontSize = 20.sp, fontWeight = FontWeight.Medium)
                Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.width(100.dp).aspectRatio(.72f).border(1.dp, Line, RoundedCornerShape(16.dp)).padding(8.dp)) { preview(Modifier.fillMaxSize()) }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(stringResource(R.string.home_details_information, information), fontSize = 13.sp)
                        Text(stringResource(R.string.home_details_type, type), fontSize = 13.sp)
                        Text(stringResource(if (isFolder) R.string.home_details_folder_updated else R.string.home_details_updated, updated), fontSize = 12.sp, color = Muted)
                    }
                }
                HorizontalDivider(Modifier.padding(top = 20.dp), color = Line.copy(alpha = .5f))
                BoxWithConstraints(Modifier.fillMaxWidth().padding(16.dp)) {
                    val columns = minOf(actions.size.coerceAtLeast(1), if (maxWidth < 380.dp) 3 else 4)
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        actions.chunked(columns).forEach { row ->
                            Row(Modifier.fillMaxWidth()) {
                                row.forEach { action ->
                                    Column(Modifier.weight(1f).testTag("details-${action.tag}").clickable(onClick = action.run).padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(
                                            Modifier.size(58.dp).background(if (action.active) Color(0xFFFFF3CC) else Color.Transparent, androidx.compose.foundation.shape.CircleShape)
                                                .border(if (action.active) 2.dp else 1.dp, if (action.active) Color(0xFFF2C94C) else Line, androidx.compose.foundation.shape.CircleShape),
                                            contentAlignment = Alignment.Center,
                                        ) { HomeSymbol(action.icon, Modifier.size(26.dp), folderFill = action.active) }
                                        Text(action.label, Modifier.padding(top = 10.dp), fontSize = 12.sp, fontWeight = if (action.active) FontWeight.SemiBold else null, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                                    }
                                }
                                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                }
            }
        }
    }
}
