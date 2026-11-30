package com.example.paraules.data

import android.content.Context
import org.json.JSONObject

fun loadCategories(context: Context): List<WordCategory> {
    val json = context.assets.open("substantius_300_ca.json")
        .bufferedReader(Charsets.UTF_8)
        .use { it.readText() }
    val objectJson = JSONObject(json)
    return objectJson.keys().asSequence().map { category ->
        val words = objectJson.getJSONArray(category)
        WordCategory(category, List(words.length()) { index -> words.getString(index) })
    }.toList()
}
