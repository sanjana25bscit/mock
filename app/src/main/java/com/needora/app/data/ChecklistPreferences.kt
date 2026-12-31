package com.needora.app.data

import android.content.Context
import com.needora.app.model.ChecklistGroup
import com.needora.app.model.PreparednessItem
import org.json.JSONArray
import org.json.JSONObject

class ChecklistPreferences(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadCheckedIds(defaultIds: Set<String>): Set<String> {
        if (!prefs.contains(KEY_CHECKED_IDS)) return defaultIds
        return prefs.getStringSet(KEY_CHECKED_IDS, emptySet())?.toSet() ?: emptySet()
    }

    fun saveCheckedIds(ids: Set<String>) {
        prefs.edit().putStringSet(KEY_CHECKED_IDS, ids).apply()
    }

    fun loadCustomItems(): List<PreparednessItem> {
        val raw = prefs.getString(KEY_CUSTOM_ITEMS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val groupName = obj.optString("group", ChecklistGroup.ESSENTIALS.name)
                    val group = ChecklistGroup.entries.firstOrNull { it.name == groupName }
                        ?: ChecklistGroup.ESSENTIALS
                    add(
                        PreparednessItem(
                            id = obj.getString("id"),
                            title = obj.getString("title"),
                            subtitle = obj.optString("subtitle", "Custom safety item"),
                            group = group,
                            isCustom = true
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveCustomItems(items: List<PreparednessItem>) {
        val array = JSONArray()
        items.filter { it.isCustom }.forEach { item ->
            array.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("subtitle", item.subtitle)
                    put("group", item.group.name)
                }
            )
        }
        prefs.edit().putString(KEY_CUSTOM_ITEMS, array.toString()).apply()
    }

    private companion object {
        const val PREFS_NAME = "needora_checklist_prefs"
        const val KEY_CHECKED_IDS = "checked_item_ids"
        const val KEY_CUSTOM_ITEMS = "custom_checklist_items"
    }
}
