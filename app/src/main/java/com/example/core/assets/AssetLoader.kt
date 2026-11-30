package com.example.core.assets

import android.content.Context
import com.example.features.levels.CollectibleDef
import com.example.features.levels.EnvironmentEventDef
import com.example.features.levels.ExitDef
import com.example.features.levels.LevelDefinition
import com.example.features.levels.LevelDifficulty
import com.example.features.levels.PlatformDef
import com.example.features.levels.PlatformStyle
import com.example.features.levels.TrapDef
import com.example.features.levels.TrapType
import com.example.features.levels.UrbanPropDef
import com.example.features.levels.UrbanPropKind
import com.example.features.levels.WildlifeBehavior
import com.example.features.levels.WildlifeDef
import com.example.features.levels.WildlifeSpecies
import com.example.features.regions.RegionCatalog
import com.example.features.regions.RegionId
import org.json.JSONArray
import org.json.JSONObject

class AssetLoader(private val context: Context) {

    fun loadAllLevels(): List<LevelDefinition> {
        val files = listOf(
            "levels/isfahan.json",
            "levels/yazd.json",
            "levels/shiraz.json",
            "levels/gilan.json",
            "levels/khuzestan.json",
            "levels/kerman.json",
            "levels/hormozgan.json",
            "levels/tehran.json",
            "levels/alborz.json",
            "levels/khorasan_razavi.json",
            "levels/kohgiluyeh.json",
            "levels/lorestan.json"
        )
        val result = mutableListOf<LevelDefinition>()
        for (path in files) {
            runCatching {
                val jsonText = context.assets.open(path).bufferedReader().use { it.readText() }
                result.addAll(parseLevelArray(jsonText))
            }
        }
        return result.sortedWith(compareBy({ RegionCatalog.getById(it.regionId).order }, { it.orderInRegion }))
    }

    fun parseLevelArray(jsonText: String): List<LevelDefinition> {
        val array = JSONArray(jsonText)
        val list = ArrayList<LevelDefinition>(array.length())
        for (i in 0 until array.length()) {
            list.add(parseLevel(array.getJSONObject(i)))
        }
        return list
    }

    private fun parseLevel(obj: JSONObject): LevelDefinition {
        val platformsArr = obj.optJSONArray("platforms") ?: JSONArray()
        val platforms = ArrayList<PlatformDef>(platformsArr.length())
        for (i in 0 until platformsArr.length()) {
            val p = platformsArr.getJSONObject(i)
            platforms.add(
                PlatformDef(
                    id = p.optString("id", "p_$i"),
                    x = p.getDouble("x").toFloat(),
                    y = p.getDouble("y").toFloat(),
                    width = p.getDouble("width").toFloat(),
                    height = p.getDouble("height").toFloat(),
                    style = PlatformStyle.entries.find {
                        it.name.equals(p.optString("style", "SOLID_TILE"), ignoreCase = true)
                    } ?: PlatformStyle.SOLID_TILE,
                    oneWay = p.optBoolean("oneWay", false),
                    moveDx = p.optDouble("moveDx", 0.0).toFloat(),
                    moveDy = p.optDouble("moveDy", 0.0).toFloat(),
                    moveSpeed = p.optDouble("moveSpeed", 0.0).toFloat(),
                    pauseSec = p.optDouble("pauseSec", 0.0).toFloat(),
                    visualStyle = p.optString("visualStyle", "")
                )
            )
        }

        val trapsArr = obj.optJSONArray("traps") ?: JSONArray()
        val traps = ArrayList<TrapDef>(trapsArr.length())
        for (i in 0 until trapsArr.length()) {
            val t = trapsArr.getJSONObject(i)
            val tx = t.getDouble("x").toFloat()
            val ty = t.getDouble("y").toFloat()
            traps.add(
                TrapDef(
                    id = t.optString("id", "t_$i"),
                    type = TrapType.fromString(t.optString("type", "HIDDEN_SPIKE")),
                    x = tx,
                    y = ty,
                    width = t.getDouble("width").toFloat(),
                    height = t.getDouble("height").toFloat(),
                    triggerX = t.optDouble("triggerX", tx.toDouble()).toFloat(),
                    triggerY = t.optDouble("triggerY", ty.toDouble()).toFloat(),
                    triggerRadius = t.optDouble("triggerRadius", 90.0).toFloat(),
                    moveDx = t.optDouble("moveDx", 0.0).toFloat(),
                    moveDy = t.optDouble("moveDy", 0.0).toFloat(),
                    speed = t.optDouble("speed", 160.0).toFloat(),
                    delaySec = t.optDouble("delaySec", 0.22).toFloat(),
                    cycleSec = t.optDouble("cycleSec", 0.0).toFloat(),
                    initiallyVisible = t.optBoolean("initiallyVisible", true),
                    labelFa = t.optString("labelFa", ""),
                    visualStyle = t.optString("visualStyle", ""),
                    linkId = t.optString("linkId", ""),
                    targetId = t.optString("targetId", "")
                )
            )
        }

        val collArr = obj.optJSONArray("collectibles") ?: JSONArray()
        val collectibles = ArrayList<CollectibleDef>(collArr.length())
        for (i in 0 until collArr.length()) {
            val c = collArr.getJSONObject(i)
            val rawRelic = c.optString("relicId", "").takeIf { it.isNotBlank() }
            collectibles.add(
                CollectibleDef(
                    id = c.optString("id", "c_$i"),
                    x = c.getDouble("x").toFloat(),
                    y = c.getDouble("y").toFloat(),
                    kind = com.example.features.levels.CollectibleKind.fromString(c.optString("kind", "GEM")),
                    relicId = rawRelic
                )
            )
        }

        val exitObj = obj.getJSONObject("exit")
        val exit = ExitDef(
            x = exitObj.getDouble("x").toFloat(),
            y = exitObj.getDouble("y").toFloat(),
            width = exitObj.optDouble("width", 48.0).toFloat(),
            height = exitObj.optDouble("height", 72.0).toFloat(),
            moveDx = exitObj.optDouble("moveDx", 0.0).toFloat(),
            moveDy = exitObj.optDouble("moveDy", 0.0).toFloat(),
            triggerDistance = exitObj.optDouble("triggerDistance", 0.0).toFloat(),
            speed = exitObj.optDouble("speed", 240.0).toFloat()
        )

        val envArr = obj.optJSONArray("environmentEvents") ?: JSONArray()
        val envEvents = ArrayList<EnvironmentEventDef>(envArr.length())
        for (i in 0 until envArr.length()) {
            val e = envArr.getJSONObject(i)
            envEvents.add(
                EnvironmentEventDef(
                    type = e.optString("type", "WIND_GUST"),
                    forceX = e.optDouble("forceX", 0.0).toFloat(),
                    periodSec = e.optDouble("periodSec", 4.0).toFloat(),
                    activeDurationSec = e.optDouble("activeDurationSec", 1.6).toFloat()
                )
            )
        }

        val cpArr = obj.optJSONArray("checkpoints") ?: JSONArray()
        val checkpoints = ArrayList<com.example.features.levels.CheckpointDef>(cpArr.length())
        for (i in 0 until cpArr.length()) {
            val cp = cpArr.getJSONObject(i)
            checkpoints.add(
                com.example.features.levels.CheckpointDef(
                    id = cp.optString("id", "cp_$i"),
                    x = cp.getDouble("x").toFloat(),
                    y = cp.getDouble("y").toFloat()
                )
            )
        }

        val wildArr = obj.optJSONArray("wildlife") ?: JSONArray()
        val wildlife = ArrayList<WildlifeDef>(wildArr.length())
        for (i in 0 until wildArr.length()) {
            val w = wildArr.getJSONObject(i)
            wildlife.add(
                WildlifeDef(
                    id = w.optString("id", "w_$i"),
                    species = WildlifeSpecies.fromString(w.optString("species", "SHEEP")),
                    x = w.getDouble("x").toFloat(),
                    y = w.getDouble("y").toFloat(),
                    patrolDx = w.optDouble("patrolDx", 90.0).toFloat(),
                    speed = w.optDouble("speed", 38.0).toFloat(),
                    behavior = WildlifeBehavior.fromString(w.optString("behavior", "ROAM")),
                    count = w.optInt("count", 1).coerceIn(1, 5),
                    scale = w.optDouble("scale", 1.0).toFloat()
                )
            )
        }

        val urbanArr = obj.optJSONArray("urbanProps") ?: JSONArray()
        val urbanProps = ArrayList<UrbanPropDef>(urbanArr.length())
        for (i in 0 until urbanArr.length()) {
            val u = urbanArr.getJSONObject(i)
            urbanProps.add(
                UrbanPropDef(
                    id = u.optString("id", "u_$i"),
                    kind = UrbanPropKind.fromString(u.optString("kind", "STREET_LAMP")),
                    x = u.getDouble("x").toFloat(),
                    y = u.getDouble("y").toFloat(),
                    width = u.optDouble("width", 64.0).toFloat(),
                    height = u.optDouble("height", 80.0).toFloat(),
                    moveDx = u.optDouble("moveDx", 0.0).toFloat(),
                    speed = u.optDouble("speed", 0.0).toFloat()
                )
            )
        }

        val levelId = obj.getString("levelId")
        val regionId = RegionId.fromId(obj.getString("regionId"))
        val background = obj.optString("background", regionId.id)
        val visualTheme = com.example.features.levels.StageVisualTheme.resolve(
            rawTheme = obj.optString("visualTheme", ""),
            levelId = levelId,
            regionId = regionId
        )

        return LevelDefinition(
            levelId = levelId,
            regionId = regionId,
            orderInRegion = obj.getInt("orderInRegion"),
            levelName = obj.getString("levelName"),
            subRegionFa = obj.optString("subRegionFa", ""),
            difficulty = LevelDifficulty.fromString(obj.optString("difficulty", "EASY")),
            background = background,
            visualTheme = visualTheme,
            worldWidth = obj.optDouble("worldWidth", 960.0).toFloat(),
            worldHeight = obj.optDouble("worldHeight", 540.0).toFloat(),
            spawnX = obj.getDouble("spawnX").toFloat(),
            spawnY = obj.getDouble("spawnY").toFloat(),
            hasDash = obj.optBoolean("hasDash", false),
            parTimeSec = obj.optDouble("parTimeSec", 22.0).toFloat(),
            hintFa = obj.optString("hintFa", "مراقب حرکت غیرمنتظره زمین و موانع باش!"),
            specialMechanicFa = obj.optString("specialMechanicFa", "پرش دقیق"),
            platforms = platforms,
            traps = traps,
            collectibles = collectibles,
            exit = exit,
            environmentEvents = envEvents,
            checkpoints = checkpoints,
            wildlife = wildlife,
            urbanProps = urbanProps
        )
    }
}
