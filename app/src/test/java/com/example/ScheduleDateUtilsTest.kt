package com.example

import com.example.data.RingtoneType
import com.example.data.ScheduleTask
import com.example.data.TaskType
import com.example.util.ScheduleDateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScheduleDateUtilsTest {

    private fun task(
        id: String,
        title: String,
        date: String,
        type: TaskType,
        start: String = "",
        end: String = "",
        doneDates: Set<String> = emptySet()
    ) = ScheduleTask(
        id = id,
        title = title,
        date = date,
        type = type,
        start = start,
        end = end,
        note = "",
        alarm = false,
        ringtone = RingtoneType.CLASSIC,
        audioPath = "",
        audioName = "",
        imagePath = "",
        doneDates = doneDates
    )

    @Test
    fun heroTask_emptyList_returnsNull() {
        assertNull(ScheduleDateUtils.getHeroTask(emptyList(), "2026-12-23", 600))
    }

    @Test
    fun heroTask_biasaOverridesPermanenRegardlessOfTime() {
        val perm = task("p1", "Rutinitas Pagi", "2026-12-20", TaskType.PERMANEN, "06:00", "23:00")
        val biasa = task("b1", "Rapat Mendesak", "2026-12-23", TaskType.BIASA, "20:00", "21:00")

        val hero = ScheduleDateUtils.getHeroTask(listOf(perm, biasa), "2026-12-23", 480)
        assertNotNull(hero)
        assertEquals("b1", hero?.task?.id)
        assertEquals("Agenda Aktif", hero?.status)
    }

    @Test
    fun heroTask_permanenSelectsCurrentNextAndFallback() {
        val morning = task("p1", "Pagi", "2026-12-01", TaskType.PERMANEN, "06:00", "08:00")
        val noon = task("p2", "Siang", "2026-12-01", TaskType.PERMANEN, "12:00", "13:00")
        val list = listOf(morning, noon)

        // 07:00 -> Berlangsung Pagi
        val active = ScheduleDateUtils.getHeroTask(list, "2026-12-23", 7 * 60)
        assertEquals("p1", active?.task?.id)
        assertEquals("Berlangsung", active?.status)

        // 10:00 -> Berikutnya Siang
        val next = ScheduleDateUtils.getHeroTask(list, "2026-12-23", 10 * 60)
        assertEquals("p2", next?.task?.id)
        assertEquals("Berikutnya", next?.status)

        // 18:00 -> Fallback ke tugas terakhir (Siang)
        val fallback = ScheduleDateUtils.getHeroTask(list, "2026-12-23", 18 * 60)
        assertEquals("p2", fallback?.task?.id)
    }

    @Test
    fun heroTask_permanenOvernightRangeWorks() {
        val night = task("n1", "Jaga Malam", "2026-12-01", TaskType.PERMANEN, "22:00", "05:00")

        assertEquals("Berlangsung", ScheduleDateUtils.getHeroTask(listOf(night), "2026-12-23", 23 * 60)?.status)
        assertEquals("Berlangsung", ScheduleDateUtils.getHeroTask(listOf(night), "2026-12-23", 2 * 60)?.status)
        assertEquals("Berikutnya", ScheduleDateUtils.getHeroTask(listOf(night), "2026-12-23", 12 * 60)?.status)
    }

    @Test
    fun getTasksForDate_permanenAppliesFromStartDateOnward() {
        val perm = task("p1", "Harian", "2026-12-10", TaskType.PERMANEN)
        assertTrue(ScheduleDateUtils.getTasksForDate(listOf(perm), "2026-12-09").isEmpty())
        assertEquals(1, ScheduleDateUtils.getTasksForDate(listOf(perm), "2026-12-10").size)
        assertEquals(1, ScheduleDateUtils.getTasksForDate(listOf(perm), "2026-12-23").size)
    }
}
