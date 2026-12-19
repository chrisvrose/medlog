package me.kekvrose.medlog.ui

import android.app.Application
import app.cash.turbine.test
import io.mockk.coJustRun
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import me.kekvrose.medlog.data.Case
import me.kekvrose.medlog.data.CaseRepository
import me.kekvrose.medlog.data.TagCount
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class CaseViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var repository: CaseRepository
    private lateinit var viewModel: CaseViewModel

    private fun makeCase(tags: List<String> = emptyList(), diagnosis: String = "Test") = Case(
        id = UUID.randomUUID(),
        date = LocalDate.now(),
        diagnosis = diagnosis,
        tags = tags,
    )

    private fun buildViewModel(
        casesFlow: MutableStateFlow<List<Case>> = MutableStateFlow(emptyList()),
        tagCountsFlow: MutableStateFlow<List<TagCount>> = MutableStateFlow(emptyList()),
    ): CaseViewModel {
        every { repository.getAllCases() } returns casesFlow
        every { repository.getTagCounts() } returns tagCountsFlow
        every { repository.getCasesByTag(any()) } returns MutableStateFlow(emptyList())
        return CaseViewModel(application = mockk(relaxed = true), repository = repository)
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk()
        viewModel = buildViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // ── filter switching ──────────────────────────────────────────────────────

    @Test
    fun `cases defaults to getAllCases when no filter set`() = runTest {
        val allCases = listOf(makeCase(diagnosis = "A"))
        val vm = buildViewModel(casesFlow = MutableStateFlow(allCases))

        vm.cases.test {
            assertEquals(allCases, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `setTagFilter switches to getCasesByTag flow`() = runTest {
        val spinalCase = makeCase(tags = listOf("spinal"))
        every { repository.getCasesByTag("spinal") } returns MutableStateFlow(listOf(spinalCase))

        viewModel.cases.test {
            awaitItem() // initial empty list

            viewModel.setTagFilter("spinal")

            val filtered = awaitItem()
            assertEquals(1, filtered.size)
            assertEquals("spinal", filtered[0].tags[0])
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `setTagFilter(null) reverts to getAllCases`() = runTest {
        val allCases = listOf(makeCase())
        every { repository.getCasesByTag("spinal") } returns MutableStateFlow(emptyList())
        val vm = buildViewModel(casesFlow = MutableStateFlow(allCases))

        vm.cases.test {
            awaitItem() // initial allCases

            vm.setTagFilter("spinal")
            awaitItem() // empty filtered list

            vm.setTagFilter(null)
            assertEquals(allCases, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ── saveCase delegation ───────────────────────────────────────────────────

    @Test
    fun `saveCase delegates to repository`() = runTest {
        val case = makeCase()
        coJustRun { repository.saveCase(case) }

        viewModel.saveCase(case)
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.saveCase(case) }
    }

    // ── deleteCase delegation ─────────────────────────────────────────────────

    @Test
    fun `deleteCase delegates to repository`() = runTest {
        val case = makeCase()
        coJustRun { repository.deleteCase(case) }

        viewModel.deleteCase(case)
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.deleteCase(case) }
    }

    // ── tagCounts ─────────────────────────────────────────────────────────────

    @Test
    fun `tagCounts emits from repository`() = runTest {
        val counts = listOf(TagCount("spinal", 5), TagCount("paeds", 2))
        val vm = buildViewModel(tagCountsFlow = MutableStateFlow(counts))

        vm.tagCounts.test {
            assertEquals(counts, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
