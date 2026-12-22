package com.planificateur.app.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import java.time.LocalDate

enum class Status(val label: String) {
    TODO("À faire"), IN_PROGRESS("En cours"), DONE("Terminée")
}

enum class Priority(val label: String) {
    LOW("Basse"), MEDIUM("Moyenne"), HIGH("Haute")
}

@Entity(tableName = "subjects")
data class Subject(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)

// Relation 1-N : une matière possède plusieurs tâches (suppression en cascade).
@Entity(
    tableName = "tasks",
    foreignKeys = [ForeignKey(
        entity = Subject::class,
        parentColumns = ["id"],
        childColumns = ["subjectId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("subjectId")]
)
data class StudyTask(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: Long,
    val title: String,
    val description: String = "",
    val dueDate: LocalDate,
    val priority: Priority = Priority.MEDIUM,
    val estimatedMinutes: Int = 60,
    val status: Status = Status.TODO,
    val plannedDate: LocalDate? = null
)

data class TaskWithSubject(
    @Embedded val task: StudyTask,
    @Relation(parentColumn = "subjectId", entityColumn = "id") val subject: Subject
)

data class SubjectProgress(val id: Long, val name: String, val total: Int, val done: Int) {
    val progress: Float get() = if (total == 0) 0f else done / total.toFloat()
}
