package com.example.util

import com.example.data.HeroTaskResult
import com.example.data.ScheduleTask
import com.example.data.TaskType
import java.util.Calendar
import java.util.Locale

/**
 * Utilitas tanggal, waktu, dan logika penentuan tugas utama (hero card)
 * yang mempertahankan perilaku persis dari aplikasi JadwalKu HTML.
 */
object ScheduleDateUtils {

    val MONTH_NAMES_ID = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    val DAY_SHORT_HEADERS_ID = listOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab")

    private val MONTH_SHORT_ID = listOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    )

    fun getTodayIso(): String {
        val cal = Calendar.getInstance()
        return formatIso(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun formatIso(year: Int, monthZeroBased: Int, day: Int): String =
        String.format(Locale.US, "%04d-%02d-%02d", year, monthZeroBased + 1, day)

    fun parseIso(iso: String): Triple<Int, Int, Int>? {
        val parts = iso.split("-")
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = (parts[1].toIntOrNull() ?: return null) - 1
        val d = parts[2].toIntOrNull() ?: return null
        return Triple(y, m, d)
    }

    fun formatHeaderDate(iso: String): String {
        val (y, m, d) = parseIso(iso) ?: return iso
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, y)
            set(Calendar.MONTH, m)
            set(Calendar.DAY_OF_MONTH, d)
        }
        val dayName = DAY_SHORT_HEADERS_ID.getOrElse(cal.get(Calendar.DAY_OF_WEEK) - 1) { "" }
        val monthName = MONTH_SHORT_ID.getOrElse(m) { "" }
        return "$dayName, $d $monthName"
    }

    fun getDaysInMonth(year: Int, monthZeroBased: Int): Int {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    /** Mengembalikan 0 untuk Minggu sampai 6 untuk Sabtu. */
    fun getFirstDayOffset(year: Int, monthZeroBased: Int): Int {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return cal.get(Calendar.DAY_OF_WEEK) - 1
    }

    fun toMinutes(hhmm: String): Int? {
        if (hhmm.isBlank()) return null
        val parts = hhmm.split(":")
        if (parts.size != 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        return h * 60 + m
    }

    fun getCurrentMinutes(): Int {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    }

    fun formatTimeRange(task: ScheduleTask): String {
        if (task.start.isBlank()) return "Tanpa jam"
        if (task.end.isNotBlank()) return "${task.start} - ${task.end}"
        return task.start
    }

    fun getTasksForDate(tasks: List<ScheduleTask>, dateIso: String): List<ScheduleTask> {
        return tasks.filter { t ->
            if (t.type == TaskType.PERMANEN) dateIso >= t.date
            else t.date == dateIso
        }
    }

    fun isTaskPastTime(task: ScheduleTask, dateIso: String, nowMinutes: Int = getCurrentMinutes()): Boolean {
        if (dateIso != getTodayIso()) return false
        val startM = toMinutes(task.start) ?: return false
        val endM = toMinutes(task.end)
        if (endM != null) {
            if (endM < startM) return false // lintas tengah malam
            return nowMinutes > endM
        }
        return nowMinutes > startM + 59
    }

    fun isTaskDoneOnDate(task: ScheduleTask, dateIso: String, nowMinutes: Int = getCurrentMinutes()): Boolean {
        if (task.doneDates.contains(dateIso)) return true
        return isTaskPastTime(task, dateIso, nowMinutes)
    }

    fun getHeroTask(
        tasks: List<ScheduleTask>,
        dateIso: String,
        nowMinutes: Int = getCurrentMinutes()
    ): HeroTaskResult? {
        val list = getTasksForDate(tasks, dateIso)
        if (list.isEmpty()) return null

        // Kegiatan biasa menutupi kartu utama berapapun jamnya jika belum selesai
        val biasa = list.firstOrNull { it.type == TaskType.BIASA && !it.doneDates.contains(dateIso) }
        if (biasa != null) return HeroTaskResult(biasa, "Agenda Aktif")

        data class Eval(
            val task: ScheduleTask,
            val startM: Int,
            val active: Boolean,
            val upcoming: Boolean
        )

        val permanen = list.filter { it.type == TaskType.PERMANEN }.map { t ->
            val startM = toMinutes(t.start)
            val endM = toMinutes(t.end)
            var active = false
            var upcoming = false
            if (startM != null) {
                if (endM != null) {
                    if (endM >= startM) {
                        active = nowMinutes in startM..endM
                        upcoming = nowMinutes < startM
                    } else {
                        active = nowMinutes >= startM || nowMinutes <= endM
                        upcoming = nowMinutes in (endM + 1) until startM
                    }
                } else {
                    active = nowMinutes in startM..(startM + 59)
                    upcoming = nowMinutes < startM
                }
            }
            Eval(t, startM ?: 9999, active, upcoming)
        }

        val current = permanen.firstOrNull { it.active }
        if (current != null) return HeroTaskResult(current.task, "Berlangsung")

        val next = permanen.filter { it.upcoming }.minByOrNull { it.startM }
        if (next != null) return HeroTaskResult(next.task, "Berikutnya")

        val fallback = permanen.sortedBy { it.startM }.lastOrNull()
        if (fallback != null) {
            val status = if (isTaskPastTime(fallback.task, dateIso, nowMinutes)) "Selesai" else "Agenda Aktif"
            return HeroTaskResult(fallback.task, status)
        }

        return null
    }
}
