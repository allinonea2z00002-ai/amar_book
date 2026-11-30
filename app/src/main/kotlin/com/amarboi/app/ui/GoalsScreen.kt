package com.amarboi.app.ui

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val WEEKDAYS = listOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র", "শনি")

@Composable
fun GoalsScreen(vm: AmarBoiViewModel) {
    val books by vm.books.collectAsStateWithLifecycle()
    val stats by vm.dailyStats.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val todayMin = vm.todayMinutes()
    val goal = vm.goalMinutes
    val byDay = remember(stats) { stats.associateBy { it.day } }

    // গত ৭ দিন
    val last7 = remember(stats) {
        val cal = Calendar.getInstance()
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        (6 downTo 0).map { back ->
            val c = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -back) }
            val key = fmt.format(c.time)
            Triple(key, WEEKDAYS[c.get(Calendar.DAY_OF_WEEK) - 1], byDay[key]?.minutes ?: 0)
        }
    }
    val weekTotal = last7.sumOf { it.third }
    val weekBest = last7.maxByOrNull { it.third }
    val maxDay = (last7.maxOfOrNull { it.third } ?: 0).coerceAtLeast(1)

    // স্ট্রিক: আজ/গতকাল থেকে পেছনে টানা পড়ার দিন
    val streak = remember(stats) {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        var n = 0
        var c = Calendar.getInstance()
        if ((byDay[fmt.format(c.time)]?.minutes ?: 0) <= 0) c.add(Calendar.DAY_OF_YEAR, -1)
        while ((byDay[fmt.format(c.time)]?.minutes ?: 0) > 0) {
            n++
            c.add(Calendar.DAY_OF_YEAR, -1)
            if (n > 365) break
        }
        n
    }

    // এই মাসের চ্যালেঞ্জ: ৫টি বই শেষ করা
    val monthKey = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())
    val finishedThisMonth = remember(books) {
        books.count { b ->
            b.totalPages > 0 && b.currentPage >= b.totalPages - 1 &&
                SimpleDateFormat("yyyy-MM", Locale.US).format(Date(b.lastReadAt)) == monthKey
        }
    }
    val challengeTarget = 5
    val totalPagesRead = stats.sumOf { it.pagesRead }
    val totalMinutes = stats.sumOf { it.minutes }
    val totalDays = stats.count { it.minutes > 0 }

    val badges = listOf(
        Badge("প্রথম বই", "১টি বই শেষ করুন", finishedThisMonth + books.count { it.totalPages > 0 && it.currentPage >= it.totalPages - 1 } > 0),
        Badge("৭ দিনের স্ট্রিক", "টানা ৭ দিন পড়ুন", streak >= 7),
        Badge("মাসের চ্যাম্পিয়ন", "এই মাসে ৫টি বই শেষ করুন", finishedThisMonth >= challengeTarget),
        Badge("১০০০ পৃষ্ঠা", "মোট ১০০০ পৃষ্ঠা পড়ুন", totalPagesRead >= 1000),
        Badge("নিয়মিত পাঠক", "৩০ দিন পড়ুন", totalDays >= 30),
        Badge("৫০০ মিনিট", "মোট ৫০০ মিনিট পড়ুন", totalMinutes >= 500)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Text("লক্ষ্য", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(12.dp))

        // আজকের লক্ষ্য — রিং
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(110.dp)) {
                    val frac = if (goal > 0) (todayMin.toFloat() / goal).coerceIn(0f, 1f) else 0f
                    Canvas(modifier = Modifier.size(110.dp)) {
                        drawArc(
                            color = Color(0xFFE5DCC9),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = 22f, cap = StrokeCap.Round),
                            size = Size(size.width - 22f, size.height - 22f),
                            topLeft = androidx.compose.ui.geometry.Offset(11f, 11f)
                        )
                        drawArc(
                            color = Color(0xFF177A5B),
                            startAngle = -90f,
                            sweepAngle = 360f * frac,
                            useCenter = false,
                            style = Stroke(width = 22f, cap = StrokeCap.Round),
                            size = Size(size.width - 22f, size.height - 22f),
                            topLeft = androidx.compose.ui.geometry.Offset(11f, 11f)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(bn(todayMin), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("মিনিট", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("আজকের লক্ষ্য", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "লক্ষ্য " + bn(goal) + " মিনিট · " +
                            if (todayMin >= goal) "আজকের লক্ষ্য পূরণ হয়েছে! দারুণ!"
                            else "আর " + bn(goal - todayMin) + " মিনিট বাকি",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(10, 20, 30, 45, 60).forEach { m ->
                            GoalChip(m, goal == m) { vm.setGoal(m) }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        // সাপ্তাহিক রিপোর্ট
        SectionTitle("সাপ্তাহিক রিপোর্ট")
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("মোট " + bn(weekTotal) + " মিনিট", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "সবচেয়ে বেশি: " + (weekBest?.second ?: "—") + " (" + bn(weekBest?.third ?: 0) + " মিনিট)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    last7.forEach { (_, wd, min) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .width(26.dp)
                                    .height((14 + 86 * min / maxDay).dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (min > 0) Green else MaterialTheme.colorScheme.surfaceVariant)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(wd, style = MaterialTheme.typography.bodySmall)
                            Text(bn(min), style = MaterialTheme.typography.bodySmall, color = GreenDeep)
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        // স্ট্রিক + হিটম্যাপ
        SectionTitle("পড়ার স্ট্রিক ও হিটম্যাপ")
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("টানা " + bn(streak) + " দিন পড়ছেন", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(10.dp))
                Heatmap(byDay = byDay)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "গাঢ় সবুজ = বেশি পড়া · গত ৫২ সপ্তাহ",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        // চ্যালেঞ্জ ও ব্যাজ
        SectionTitle("চ্যালেঞ্জ ও ব্যাজ")
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("এই মাসের চ্যালেঞ্জ · " + bn(challengeTarget) + "টি বই শেষ করুন", style = MaterialTheme.typography.titleSmall)
                    Text(
                        bn(finishedThisMonth) + "/" + bn(challengeTarget),
                        color = GreenDeep,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { finishedThisMonth.toFloat() / challengeTarget },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = Green,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    if (finishedThisMonth >= challengeTarget) "চ্যালেঞ্জ সম্পূর্ণ! “মাসের চ্যাম্পিয়ন” ব্যাজটি এখন আপনার।"
                    else "আর " + bn(challengeTarget - finishedThisMonth) + "টি বই শেষ করলেই “মাসের চ্যাম্পিয়ন” ব্যাজ পাবেন।",
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                ) {
                    items(badges) { badge ->
                        BadgeCard(badge)
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                val text = "আমি “আমার বই” অ্যাপে নিয়মিত বই পড়ছি! পড়ার স্ট্রিক: " + bn(streak) +
                    " দিন · এই মাসে শেষ করেছি " + bn(finishedThisMonth) + "টি বই · মোট পড়েছি " +
                    bn(totalPagesRead) + " পৃষ্ঠা। তুমিও আজ থেকে পড়া শুরু করো!"
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, text)
                }
                context.startActivity(Intent.createChooser(intent, "শেয়ার করুন"))
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("অগ্রগতি শেয়ার করুন")
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

private data class Badge(val name: String, val desc: String, val earned: Boolean)

@Composable
private fun GoalChip(minutes: Int, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = if (selected) Green else MaterialTheme.colorScheme.surfaceVariant,
        contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(bn(minutes), modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
    }
}

@Composable
private fun BadgeCard(badge: Badge) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (badge.earned) GreenSoft else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(if (badge.earned) "★" else "☆", style = MaterialTheme.typography.titleLarge, color = Amber)
            Text(badge.name, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
            Text(
                badge.desc,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun Heatmap(byDay: Map<String, com.amarboi.app.data.DailyStatEntity>) {
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val weeks = remember(byDay) {
        val end = Calendar.getInstance()
        val start = (end.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -364) }
        // সোমবার থেকে শুরু করতে পেছনে যাওয়া
        while (start.get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) start.add(Calendar.DAY_OF_YEAR, -1)
        val cols = mutableListOf<List<Int>>()
        var cur = start.clone() as Calendar
        while (!cur.after(end)) {
            val week = mutableListOf<Int>()
            repeat(7) {
                val key = fmt.format(cur.time)
                week.add(byDay[key]?.minutes ?: 0)
                cur.add(Calendar.DAY_OF_YEAR, 1)
            }
            cols.add(week)
        }
        cols
    }
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        weeks.forEach { week ->
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                week.forEach { min ->
                    val color = when {
                        min <= 0 -> MaterialTheme.colorScheme.surfaceVariant
                        min < 10 -> Color(0xFFBFE3D2)
                        min < 30 -> Color(0xFF5CB98F)
                        else -> GreenDeep
                    }
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(color)
                    )
                }
            }
        }
    }
}
