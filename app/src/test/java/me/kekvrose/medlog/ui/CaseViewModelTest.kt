package me.kekvrose.medlog.ui

import android.app.Application
import app.cash.turbine.test
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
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

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var repository: CaseRepository
    private lateinit var viewModel: CaseViewModel

    private fun makeCase(tags: List<String> = emptyList(), diagnosis: String = "Test") = Case(
        id = UUID.randomUUID(),
        date = LocalDate.now(),
        diagnosis = diagnosis,
        tags = tags,
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk()
        // defaults so the ViewModel can collect its flows during init
        every { repository.getAllCases() } returns flowOf(emptyList())
        every { repository.getTagCounts() } returns flowOf(emptyList())

        val app = mockk<Application>(relaxed = true)
        viewModel = CaseViewModel(application = app, repository = repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // ── filter switching ──────────────────────────────────────────────────────

    @Test
    fun `cases defaults to getAllCases when no filter set`() = runTest {
        val allCases = listOf(makeCase(diagnosis = "A"))
        every { repository.getAllCases() } returns flowOf(allCases)
        every { repository.getTagCounts() } returns flowOf(emptyList())
        val app = mockk<Application>(relaxed = true)
        val vm = CaseViewModel(application = app, repository = repository)

        vm.cases.test {
            advanceUntilIdle()
            assertEquals(allCases, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `setTagFilter switches to getCasesByTag flow`() = runTest {
        val spinalCase = makeCase(tags = listOf("spinal"))
        every { repository.getCasesByTag("spinal") } returns flowOf(listOf(spinalCase))

        viewModel.cases.test {
            awaitItem() // initial empty list from getAllCases default

            viewModel.setTagFilter("spinal")
            advanceUntilIdle()

            val filtered = awaitItem()
            assertEquals(1, filtered.size)
            assertEquals("spinal", filtered[0].tags[0])
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `setTagFilter(null) reverts to getAllCases`() = runTest {
        val allCases = listOf(makeCase())
        every { repository.getAllCases() } returns flowOf(allCases)
        every { repository.getCasesByTag("spinal") } returns flowOf(emptyList())

        viewModel.cases.test {
            awaitItem() // initial from getAllCases

            viewModel.setTagFilter("spinal")
            advanceUntilIdle()
            awaitItem() // empty filtered list

            viewModel.setTagFilter(null)
            advanceUntilIdle()

            val reverted = awaitItem()
            assertEquals(allCases, reverted)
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
        every { repository.getTagCounts() } returns flowOf(counts)
        every { repository.getAllCases() } returns flowOf(emptyList())
        val app = mockk<Application>(relaxed = true)
        val vm = CaseViewModel(application = app, repository = repository)

        vm.tagCounts.test {
            advanceUntilIdle()
            assertEquals(counts, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
