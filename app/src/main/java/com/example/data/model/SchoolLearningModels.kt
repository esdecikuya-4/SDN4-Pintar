package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class AnnouncementCategory(val label: String, val colorHex: Long, val bgHex: Long) {
    PENTING("Penting", 0xFFE11D48, 0xFFFFE4E6),
    UJIAN("Ujian / Evaluasi", 0xFFD97706, 0xFFFEF3C7),
    KEGIATAN("Kegiatan Sekolah", 0xFF059669, 0xFFD1FAE5),
    UMUM("Informasi Umum", 0xFF0B63CE, 0xFFE0F2FE)
}

@Entity(tableName = "school_announcements")
data class SchoolAnnouncementEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val content: String,
    val category: String = AnnouncementCategory.UMUM.name,
    val targetGrade: String = "Semua Kelas",
    val authorName: String = "Teten Kurniawan",
    val authorRole: String = "Guru",
    val isPinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

enum class SchoolSubject(val title: String, val colorHex: Long, val bgHex: Long) {
    MATEMATIKA("Matematika", 0xFF0B63CE, 0xFFE0EEFF),
    BAHASA_INDONESIA("B. Indonesia", 0xFFE11D48, 0xFFFFE4E6),
    IPAS("IPAS", 0xFF059669, 0xFFD1FAE5),
    BAHASA_SUNDA("B. Sunda", 0xFFD97706, 0xFFFEF3C7),
    PAI("PAI & Budi Pekerti", 0xFF0D9488, 0xFFCCFBF1),
    PPKN("Pend. Pancasila", 0xFF7C3AED, 0xFFEDE9FE),
    PJOK("PJOK", 0xFFEA580C, 0xFFFFEDD5),
    SENI_BUDAYA("Seni Budaya", 0xFFDB2777, 0xFFFCE7F3)
}

@Entity(tableName = "learning_materials")
data class LearningMaterialEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val subject: String = SchoolSubject.IPAS.title,
    val gradeLevel: String = "Kelas 4",
    val summary: String,
    val contentBody: String,
    val keyPoints: String = "",
    val mediaUrl: String = "",
    val teacherName: String = "Teten Kurniawan",
    val estimatedMinutes: Int = 10,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_habits")
data class DailyHabitEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val studentId: Long,
    val studentName: String,
    val gradeLevel: String = "Kelas 4",
    val date: String, // yyyy-MM-dd
    val readBook15Min: Boolean = false,
    val prayersOrWorship: Boolean = false,
    val homeworkDone: Boolean = false,
    val helpedParents: Boolean = false,
    val parentOrTeacherNote: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

data class SchoolScheduleItem(
    val dayName: String,
    val timeSlot: String,
    val subject: String,
    val roomOrNote: String,
    val colorHex: Long
)

data class AchievementBadge(
    val id: String,
    val title: String,
    val description: String,
    val isUnlocked: Boolean,
    val accentColorHex: Long
)

object SchoolTimetableProvider {
    fun getScheduleForDay(dayOfWeekName: String, gradeLevel: String): List<SchoolScheduleItem> {
        return when (dayOfWeekName.lowercase()) {
            "senin" -> listOf(
                SchoolScheduleItem("Senin", "07:00 - 07:45", "Upacara Bendera", "Lapangan SDN 4 Putrajawa", 0xFFE11D48),
                SchoolScheduleItem("Senin", "07:45 - 09:15", "Pendidikan Pancasila", "Materi $gradeLevel", 0xFF7C3AED),
                SchoolScheduleItem("Senin", "09:30 - 11:00", "Bahasa Indonesia", "Membaca & Menulis", 0xFFE11D48),
                SchoolScheduleItem("Senin", "11:00 - 12:00", "Matematika", "Latihan Berhitung", 0xFF0B63CE)
            )
            "selasa" -> listOf(
                SchoolScheduleItem("Selasa", "07:15 - 08:45", "Matematika", "Materi $gradeLevel", 0xFF0B63CE),
                SchoolScheduleItem("Selasa", "09:00 - 10:30", "IPAS", "Sains & Lingkungan", 0xFF059669),
                SchoolScheduleItem("Selasa", "10:30 - 12:00", "Bahasa Sunda", "Aksara & Carita Sunda", 0xFFD97706)
            )
            "rabu" -> listOf(
                SchoolScheduleItem("Rabu", "07:15 - 08:45", "PAI & Budi Pekerti", "Akhlak & Hafalan", 0xFF0D9488),
                SchoolScheduleItem("Rabu", "09:00 - 10:30", "Bahasa Indonesia", "Literasi Cerita", 0xFFE11D48),
                SchoolScheduleItem("Rabu", "10:30 - 12:00", "Seni Budaya", "Gambar & Musik", 0xFFDB2777)
            )
            "kamis" -> listOf(
                SchoolScheduleItem("Kamis", "07:15 - 08:45", "PJOK", "Olahraga Lapangan", 0xFFEA580C),
                SchoolScheduleItem("Kamis", "09:00 - 10:30", "Matematika", "Pemecahan Masalah", 0xFF0B63CE),
                SchoolScheduleItem("Kamis", "10:30 - 12:00", "IPAS", "Praktikum Kelas", 0xFF059669)
            )
            "jumat" -> listOf(
                SchoolScheduleItem("Jumat", "07:00 - 07:45", "Jumat Bersih & Yasinan", "Halaman Sekolah", 0xFF0D9488),
                SchoolScheduleItem("Jumat", "07:45 - 09:30", "Bahasa Sunda", "Ngamumule Basa Sunda", 0xFFD97706),
                SchoolScheduleItem("Jumat", "09:45 - 11:00", "P5 / Proyek Karakter", "Profil Pelajar Pancasila", 0xFF7C3AED)
            )
            else -> listOf(
                SchoolScheduleItem("Sabtu", "07:30 - 09:00", "Senam Pagi & Ekstrakurikuler", "Lapangan SDN 4 Putrajawa", 0xFFEA580C),
                SchoolScheduleItem("Sabtu", "09:15 - 11:00", "Pramuka Siaga & Penggalang", "Halaman Sekolah", 0xFF059669)
            )
        }
    }
}
