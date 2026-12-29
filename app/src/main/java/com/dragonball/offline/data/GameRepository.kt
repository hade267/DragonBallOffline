package com.dragonball.offline.data

import android.content.Context
import android.content.SharedPreferences
import com.dragonball.offline.model.GameDifficulty
import com.dragonball.offline.model.InventoryItem
import com.dragonball.offline.model.ItemOption
import com.dragonball.offline.model.PetType
import com.dragonball.offline.model.PlayerState
import org.json.JSONArray
import org.json.JSONObject

class GameRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "nro_mod_prefs"
        private const val KEY_CHEAT_UNLOCKED = "cheat_unlocked"
        private const val KEY_DHVT_LAST_REG = "dhvt_last_reg_ms"
        private const val KEY_GOLD = "player_gold"
        private const val KEY_GEM = "player_gem"
        private const val KEY_POWER = "player_power"
        private const val KEY_MAP_ID = "player_map_id"
        private const val KEY_DIFFICULTY = "player_difficulty"
        private const val KEY_PET_TYPE = "player_pet_type"
        private const val KEY_PET_EQUIPPED = "player_pet_equipped"
        private const val KEY_PET_FUSED = "player_pet_fused"
        private const val KEY_COSTUME_ID = "player_costume_id"
        private const val KEY_THIEN_SU = "player_thien_su"
        private const val KEY_SPEED_Q = "game_speed_quarter"
        private const val KEY_INVENTORY = "player_inventory_json"
        private const val KEY_SOUND_MUTED = "sound_muted"
        private const val KEY_VIRTUAL_PAD = "virtual_pad"
        const val DHVT_COOLDOWN_MS = 3_600_000L
    }

    fun isCheatUnlocked(): Boolean = prefs.getBoolean(KEY_CHEAT_UNLOCKED, false)
    fun setCheatUnlocked(unlocked: Boolean) {
        prefs.edit().putBoolean(KEY_CHEAT_UNLOCKED, unlocked).apply()
    }

    fun getDhvtLastRegMs(): Long = prefs.getLong(KEY_DHVT_LAST_REG, 0L)
    fun markDhvtRegistered(): Long {
        val now = System.currentTimeMillis()
        prefs.edit().putLong(KEY_DHVT_LAST_REG, now).apply()
        return now
    }

    fun getSpeedQuarterUnits(): Int = prefs.getInt(KEY_SPEED_Q, 4).coerceIn(4, 40)
    fun setSpeedQuarterUnits(q: Int) {
        prefs.edit().putInt(KEY_SPEED_Q, q.coerceIn(4, 40)).apply()
    }

    fun isSoundMuted(): Boolean = prefs.getBoolean(KEY_SOUND_MUTED, true)
    fun setSoundMuted(muted: Boolean) {
        prefs.edit().putBoolean(KEY_SOUND_MUTED, muted).apply()
    }

    fun isVirtualPadEnabled(): Boolean = prefs.getBoolean(KEY_VIRTUAL_PAD, true)
    fun setVirtualPadEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_VIRTUAL_PAD, enabled).apply()
    }

    fun loadPlayer(): PlayerState {
        val diffId = prefs.getInt(KEY_DIFFICULTY, GameDifficulty.ORIGINAL.id)
        val difficulty = GameDifficulty.entries.find { it.id == diffId } ?: GameDifficulty.ORIGINAL
        val petId = prefs.getInt(KEY_PET_TYPE, PetType.NORMAL.typeId)
        val petType = PetType.entries.find { it.typeId == petId } ?: PetType.NORMAL
        val costumeId = prefs.getInt(KEY_COSTUME_ID, 549)
        val costumePreset = GameCatalog.knownItemTemplates[costumeId]

        return PlayerState(
            power = prefs.getLong(KEY_POWER, 45_000_000_000L),
            gold = prefs.getLong(KEY_GOLD, 1_500_000_000L),
            gem = prefs.getInt(KEY_GEM, 500),
            currentMapId = prefs.getInt(KEY_MAP_ID, 179),
            difficulty = difficulty,
            petType = petType,
            petEquippedCount = prefs.getInt(KEY_PET_EQUIPPED, 0),
            petFused = prefs.getBoolean(KEY_PET_FUSED, false),
            equippedCostumeId = costumeId,
            equippedCostumeName = costumePreset?.name ?: "Chưa mặc cải trang",
            equippedCostumeOpts = costumePreset?.defaultOptions ?: emptyList(),
            thienSuEquipped = prefs.getBoolean(KEY_THIEN_SU, false)
        )
    }

    fun savePlayer(p: PlayerState) {
        prefs.edit()
            .putLong(KEY_POWER, p.power)
            .putLong(KEY_GOLD, p.gold)
            .putInt(KEY_GEM, p.gem)
            .putInt(KEY_MAP_ID, p.currentMapId)
            .putInt(KEY_DIFFICULTY, p.difficulty.id)
            .putInt(KEY_PET_TYPE, p.petType.typeId)
            .putInt(KEY_PET_EQUIPPED, p.petEquippedCount)
            .putBoolean(KEY_PET_FUSED, p.petFused)
            .putInt(KEY_COSTUME_ID, p.equippedCostumeId)
            .putBoolean(KEY_THIEN_SU, p.thienSuEquipped)
            .apply()
    }

    fun loadInventory(): List<InventoryItem> {
        val raw = prefs.getString(KEY_INVENTORY, null)
        if (raw.isNullOrBlank()) {
            return defaultStarterInventory()
        }
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val optArr = o.optJSONArray("opts")
                    val opts = if (optArr != null) {
                        buildList {
                            for (j in 0 until optArr.length()) {
                                val op = optArr.getJSONObject(j)
                                add(ItemOption(op.getInt("id"), op.getInt("param")))
                            }
                        }
                    } else emptyList()
                    add(
                        InventoryItem(
                            id = o.getInt("id"),
                            name = o.getString("name"),
                            qty = o.getInt("qty"),
                            options = opts,
                            category = o.optString("category", "Vật phẩm")
                        )
                    )
                }
            }
        } catch (_: Throwable) {
            defaultStarterInventory()
        }
    }

    fun saveInventory(items: List<InventoryItem>) {
        val arr = JSONArray()
        items.forEach { item ->
            val o = JSONObject().apply {
                put("id", item.id)
                put("name", item.name)
                put("qty", item.qty)
                put("category", item.category)
                val opts = JSONArray()
                item.options.forEach { op ->
                    opts.put(JSONObject().apply {
                        put("id", op.optionId)
                        put("param", op.param)
                    })
                }
                put("opts", opts)
            }
            arr.put(o)
        }
        prefs.edit().putString(KEY_INVENTORY, arr.toString()).apply()
    }

    private fun defaultStarterInventory(): List<InventoryItem> = listOf(
        InventoryItem(880, "Cua rang me", 2, category = "Bổ trợ Ôsin"),
        InventoryItem(881, "Bạch tuộc nướng", 2, category = "Bổ trợ Ôsin"),
        InventoryItem(752, "Bánh tét", 1, category = "Ký gửi cấp 2"),
        InventoryItem(
            549, "Cải trang Xên Bọ Hung", 1,
            options = listOf(ItemOption(8, 5), ItemOption(50, 20)),
            category = "Cải trang"
        ),
        InventoryItem(
            577, "Cải trang Mabư mập", 1,
            options = listOf(ItemOption(24, 1), ItemOption(25, 1), ItemOption(26, 1), ItemOption(77, 22)),
            category = "Cải trang"
        )
    )
}
