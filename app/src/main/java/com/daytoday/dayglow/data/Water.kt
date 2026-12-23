package com.daytoday.dayglow.data

import android.content.Context

const val GLASS_ML = 250
val GOAL_RANGE = 500..6000

data class Water(val drunkMl: Int, val goalMl: Int) {
    val reached get() = drunkMl >= goalMl
    val fraction get() = (drunkMl.toFloat() / goalMl).coerceIn(0f, 1f)
}

/** A new day starts from zero; undo never goes below it. */
fun mlAfter(storedDay: Long, storedMl: Int, today: Long, deltaMl: Int): Int =
    ((if (storedDay == today) storedMl else 0) + deltaMl).coerceAtLeast(0)

/** Today's intake in preferences, so the Room schema (and existing tasks) stay untouched. */
object WaterStore {
    private fun prefs(context: Context) = context.getSharedPreferences("water", Context.MODE_PRIVATE)

    fun read(context: Context, today: Long): Water {
        val p = prefs(context)
        val drunk = mlAfter(p.getLong("day", -1), p.getInt("ml", 0), today, 0)
        return Water(drunk, p.getInt("goal", 2000))
    }

    fun add(context: Context, today: Long, deltaMl: Int): Water {
        val p = prefs(context)
        val ml = mlAfter(p.getLong("day", -1), p.getInt("ml", 0), today, deltaMl)
        prefs(context).edit().putLong("day", today).putInt("ml", ml).apply()
        return read(context, today)
    }

    fun setGoal(context: Context, goalMl: Int) {
        prefs(context).edit().putInt("goal", goalMl.coerceIn(GOAL_RANGE)).apply()
    }
}
