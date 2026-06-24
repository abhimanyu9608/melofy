package com.crimson.music.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object RecentlyPlayedRepository {
    private const val PREFS = "crimson_prefs"
    private const val KEY = "recently_played"
    private const val MAX = 50
    private val gson = Gson()

    fun getAll(ctx: Context): List<Track> {
        val json = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, null) ?: return emptyList()
        return runCatching {
            val type = object : TypeToken<List<Track>>() {}.type
            gson.fromJson<List<Track>>(json, type) ?: emptyList()
        }.getOrDefault(emptyList())
    }

    fun add(ctx: Context, track: Track) {
        val list = getAll(ctx).toMutableList()
        list.removeAll { it.id == track.id }
        list.add(0, track)
        val json = gson.toJson(list.take(MAX))
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, json).apply()
    }

    fun clear(ctx: Context) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().remove(KEY).apply()
    }
}
