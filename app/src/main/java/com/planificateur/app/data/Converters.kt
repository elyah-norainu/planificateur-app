package com.planificateur.app.data

import androidx.room.TypeConverter
import java.time.LocalDate

class Converters {
    @TypeConverter fun fromDate(d: LocalDate?): Long? = d?.toEpochDay()
    @TypeConverter fun toDate(v: Long?): LocalDate? = v?.let { LocalDate.ofEpochDay(it) }
    @TypeConverter fun fromStatus(s: Status): String = s.name
    @TypeConverter fun toStatus(s: String): Status = Status.valueOf(s)
    @TypeConverter fun fromPriority(p: Priority): String = p.name
    @TypeConverter fun toPriority(p: String): Priority = Priority.valueOf(p)
}
