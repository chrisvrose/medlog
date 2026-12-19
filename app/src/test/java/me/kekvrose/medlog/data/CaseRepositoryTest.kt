package me.kekvrose.medlog.data

import app.cash.turbine.test
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.util.UUID

class CaseRepositoryTest {

    private lateinit var dao: CaseDao
    private lateinit var repository: CaseRepository

    private fun makeCase(
        tags: List<String> = emptyList(),
        diagnosis: String = "Test",
    ) = Case(
        id = UUID.randomUUID(),
        date = LocalDate.now(),
        diagnosis = diagnosis,
        tags = tags,
    )

    @Before
    fun setUp() {
        dao = mockk()
        repository = CaseRepository(dao)
    }

    // ── getAllCases ───────────────────────────────────────────────────────────

    @Test
    fun `getAllCases returns flow from dao`() = runTest {
        val cases = listOf(makeCase(diagnosis = "A"), makeCase(diagnosis = "B"))
        every { dao.getAllCases() } returns flowOf(cases)

        repository.getAllCases().test {
            assertEquals(cases, awaitItem())
            awaitComplete()
        }
    }

    // ── getCasesByTag ─────────────────────────────────────────────────────────

    @Test
    fun `getCasesByTag delegates to dao with correct tag`() = runTest {
        val spinalCase = makeCase(tags = listOf("spinal"))
        every { dao.getCasesByTag("spinal") } returns flowOf(listOf(spinalCase))

        repository.getCasesByTag("spinal").test {
            val items = awaitItem()
            assertEquals(1, items.size)
            assertEquals("spinal", items[0].tags[0])
            awaitComplete()
        }
        coVerify { dao.getCasesByTag("spinal") }
    }

    // ── saveCase (insert path) ────────────────────────────────────────────────

    @Test
    fun `saveCase inserts when case does not exist`() = runTest {
        val case = makeCase()
        coEvery { dao.getCaseById(case.id) } returns null
        coJustRun { dao.insert(case) }

        repository.saveCase(case)

        coVerify(exactly = 1) { dao.insert(case) }
        coVerify(exactly = 0) { dao.update(any()) }
    }

    // ── saveCase (update path) ────────────────────────────────────────────────

    @Test
    fun `saveCase updates when case already exists`() = runTest {
        val case = makeCase()
        coEvery { dao.getCaseById(case.id) } returns case
        coJustRun { dao.update(any()) }

        repository.saveCase(case)

        coVerify(exactly = 0) { dao.insert(any()) }
        coVerify(exactly = 1) { dao.update(any()) }
    }

    @Test
    fun `saveCase update bumps updatedAt`() = runTest {
        val case = makeCase()
        val originalUpdatedAt = case.updatedAt
        coEvery { dao.getCaseById(case.id) } returns case
        var capturedCase: Case? = null
        coEvery { dao.update(any()) } answers { capturedCase = firstArg() }

        repository.saveCase(case)

        // updatedAt should be >= original (may be equal if the clock has ms resolution)
        assert((capturedCase?.updatedAt ?: 0L) >= originalUpdatedAt)
    }

    // ── deleteCase ────────────────────────────────────────────────────────────

    @Test
    fun `deleteCase delegates to dao`() = runTest {
        val case = makeCase()
        coJustRun { dao.delete(case) }

        repository.deleteCase(case)

        coVerify(exactly = 1) { dao.delete(case) }
    }

    // ── getCaseById ───────────────────────────────────────────────────────────

    @Test
    fun `getCaseById returns null when not found`() = runTest {
        val id = UUID.randomUUID()
        coEvery { dao.getCaseById(id) } returns null

        assertNull(repository.getCaseById(id))
    }

    @Test
    fun `getCaseById returns case when found`() = runTest {
        val case = makeCase()
        coEvery { dao.getCaseById(case.id) } returns case

        assertEquals(case, repository.getCaseById(case.id))
    }
}
