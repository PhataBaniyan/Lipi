package com.allient.lipi.home

import com.allient.lipi.InfinitePaper
import com.allient.lipi.shared.R
import com.allient.lipi.NotebookTemplateCatalog
import com.allient.lipi.infinitePaperColorRes
import com.allient.lipi.infinitePaperPatternRes
import com.allient.lipi.templateCategoryRes
import com.allient.lipi.templateNameRes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/** Stored IDs stay English; every ID the UI shows has a translatable label. */
class HomeLabelsTest {
    @Test fun everyTemplateAndCategoryHasALabel() {
        NotebookTemplateCatalog.all.forEach { assertNotNull(templateNameRes(it.id), it.id) }
        NotebookTemplateCatalog.categories.forEach { assertNotNull(templateCategoryRes(it), it) }
        assertNull(templateNameRes("not-a-template"))
    }

    @Test fun theRuledPageWithAMarginIsAGeneralTemplate() {
        assertNotNull(NotebookTemplateCatalog.inCategory("General").firstOrNull { it.id == "margin-ruled" })
        assertNotNull(templateNameRes("margin-ruled"))
    }

    @Test fun everyInfinitePaperOptionHasALabel() {
        InfinitePaper.patterns.forEach { (id, _) -> assertNotNull(infinitePaperPatternRes(id), id) }
        InfinitePaper.colors.forEach { (id, _) -> assertNotNull(infinitePaperColorRes(id), id) }
    }

    @Test fun everyPreferenceChoiceHasALabel() {
        AccentPresets.forEach { assertNotNull(accentNameRes(it.id), it.id) }
        CornerStyles.forEach { (id, _) -> assertNotNull(cornerStyleRes(id), id) }
        HomeSort.all.forEach { (id, _) -> assertNotNull(sortLabelRes(id), id) }
        FolderStyleIds.forEach { assertNotNull(folderStyleRes(it), it) }
        FolderColorIds.forEach { assertNotNull(folderColorRes(it), it) }
    }

    @Test fun libraryCountsUseThePluralOfTheActiveTab() {
        assertEquals(R.plurals.home_count_notebooks, libraryCountPlural("notes"))
        assertEquals(R.plurals.home_count_canvases, libraryCountPlural("canvas"))
        assertEquals(R.plurals.home_count_books, libraryCountPlural("books"))
        assertEquals(R.plurals.home_count_items, libraryCountPlural("all"))
    }
}
