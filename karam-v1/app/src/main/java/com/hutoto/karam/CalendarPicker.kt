package com.hutoto.karam

import android.icu.util.Calendar
import android.icu.util.ULocale
import android.icu.text.SimpleDateFormat
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.util.Date

internal fun calendarLocale(type: String) = ULocale(if (type == "PERSIAN") "fa_IR@calendar=persian" else "fa_IR@calendar=gregorian")
internal fun calendarLabel(time: Long, pattern: String, type: String) = SimpleDateFormat(pattern, calendarLocale(type)).format(Date(time))

@Composable
internal fun CalendarPicker(initial: Long, type: String, dismiss: () -> Unit, choose: (Long) -> Unit) {
    var month by remember { mutableLongStateOf(initial) }
    var selected by remember { mutableLongStateOf(initial) }
    val cal = Calendar.getInstance(calendarLocale(type)).apply { timeInMillis = month; set(Calendar.DAY_OF_MONTH, 1) }
    val offset = (cal.get(Calendar.DAY_OF_WEEK) - Calendar.SATURDAY + 7) % 7
    val count = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    fun shift(field: Int, amount: Int) { month = (cal.clone() as Calendar).apply { add(field, amount) }.timeInMillis }
    AlertDialog(onDismissRequest = dismiss, title = { Text("انتخاب تاریخ") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = { shift(Calendar.YEAR, -1) }) { Text("سال قبل") }
                TextButton(onClick = { shift(Calendar.YEAR, 1) }) { Text("سال بعد") }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = { shift(Calendar.MONTH, -1) }) { Text("‹") }
                Text(calendarLabel(month, "MMMM yyyy", type))
                TextButton(onClick = { shift(Calendar.MONTH, 1) }) { Text("›") }
            }
            Row { listOf("ش","ی","د","س","چ","پ","ج").forEach { Text(it, Modifier.weight(1f)) } }
            repeat((offset + count + 6) / 7) { row -> Row {
                repeat(7) { col ->
                    val d = row * 7 + col - offset + 1
                    if (d in 1..count) {
                        val time = (cal.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, d) }.timeInMillis
                        val active = calendarLabel(time,"yyyy/MM/dd",type) == calendarLabel(selected,"yyyy/MM/dd",type)
                        TextButton(onClick = { selected = time }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(0.dp), colors = ButtonDefaults.textButtonColors(containerColor = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)) { Text(calendarLabel(time,"d",type)) }
                    } else Spacer(Modifier.weight(1f))
                }
            } }
            Text(calendarLabel(selected,"EEEE d MMMM yyyy",type))
        }
    }, confirmButton = { Button(onClick = { choose(selected) }) { Text("تأیید") } }, dismissButton = { TextButton(onClick = dismiss) { Text("انصراف") } })
}

internal val KaramPalette = listOf(
    "#DCEBFA","#90BCE8","#4389C8","#22588D","#142D50",
    "#E0EFDF","#A9CFAD","#75A989","#477A69","#234D40",
    "#FBE2E2","#E9A0A0","#D86C6C","#B43D45","#73232E",
    "#FFF1BE","#F5D575","#E9AC49","#C97B32","#96501E",
    "#EEE4F8","#D1B7EA","#A489CF","#7656A5","#49336F",
    "#FBE5ED","#F0B6CD","#D987AA","#AF547D","#79334F",
    "#F4EADD","#D9C2A6","#B29575","#876749","#523B2A",
    "#FFFFFF","#F5F6F8","#D1D5DB","#9CA3AF","#6B7280",
    "#4B5563","#374151","#232830","#15181D","#000000")
