package com.crimson.music.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object FavouritesRepository {
    private const val PREFS = "crimson_prefs"
    private const val KEY_IDS = "favourites"
    private const val KEY_TRACKS = "favourite_tracks"
    private val gson = Gson()

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun getIds(ctx: Context): Set<String> =
        prefs(ctx).getStringSet(KEY_IDS, emptySet()) ?: emptySet()

    fun isFavourite(ctx: Context, id: String): Boolean = id in getIds(ctx)

    fun getAllTracks(ctx: Context): List<Track> {
        val json = prefs(ctx).getString(KEY_TRACKS, null) ?: return emptyList()
        return runCatching {
            val type = object : TypeToken<List<Track>>() {}.type
            gson.fromJson<List<Track>>(json, type) ?: emptyList()
        }.getOrDefault(emptyList())
    }

    // Returns true if added, false if removed
    fun toggle(ctx: Context, track: Track): Boolean {
        val ids = getIds(ctx).toMutableSet()
        val tracks = getAllTracks(ctx).toMutableList()
        val added = if (track.id in ids) {
            ids.remove(track.id)
            tracks.removeAll { it.id == track.id }
            false
        } else {
            ids.add(track.id)
            tracks.add(0, track)
            true
        }
        prefs(ctx).edit()
            .putStringSet(KEY_IDS, ids)
            .putString(KEY_TRACKS, gson.toJson(tracks))
            .apply()
        return added
    }
}
