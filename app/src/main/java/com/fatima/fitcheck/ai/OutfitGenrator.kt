package com.fatima.fitcheck.ai

import android.graphics.Bitmap
import com.fatima.fitcheck.data.ClosetItem
import com.fatima.fitcheck.data.Outfit
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import org.json.JSONObject

data class ItemTags(
    val name: String,
    val category: String,
    val color: String,
    val style: String
)

class OutfitGenerator {

    private val model = Firebase.ai(backend = GenerativeBackend.googleAI())
        .generativeModel(
            modelName = "gemini-3.5-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
            }
        )

    suspend fun generate(items: List<ClosetItem>, occasion: String): List<Outfit> {
        val response = model.generateContent(buildPrompt(items, occasion))
        val text = response.text ?: return emptyList()
        return parse(text, items)
    }

    suspend fun tagItem(bitmap: Bitmap): ItemTags {
        val response = model.generateContent(
            content {
                image(bitmap)
                text(
                    """
                    Look at this clothing item. Reply only with JSON:
                    {"name":"short name like Blue denim jeans","category":"one of Top, Bottom, Full outfit, Shoes, Jacket","color":"main color","style":"one of casual, formal, party, ethnic"}

                    Category rules: shirt, tee, kurta, blouse = Top. Jeans, trousers, plazo, skirt = Bottom. Dress, saree, lehenga, anarkali suit set, co-ord set = Full outfit.
                    """.trimIndent()
                )
            }
        )
        val clean = response.text.orEmpty()
            .replace("```json", "").replace("```", "").trim()
        val o = JSONObject(clean)
        val category = o.getString("category")
            .takeIf { it in listOf("Top", "Bottom", "Full outfit", "Shoes", "Jacket") } ?: "Top"
        val style = o.getString("style")
            .takeIf { it in listOf("casual", "formal", "party", "ethnic") } ?: "casual"
        return ItemTags(o.getString("name"), category, o.getString("color"), style)
    }
    private fun buildPrompt(items: List<ClosetItem>, occasion: String): String {
        val list = items.joinToString("\n") {
            "- id=${it.id}, ${it.name}, ${it.category}, ${it.color}, ${it.style}"
        }
        return """
            You are a fashion stylist for a college student. Create exactly 3 different outfits for this occasion: $occasion.

            Rules:
            - Use ONLY the items listed below, by id. Never invent items.
            - An outfit is either (a) one Top + one Bottom, or (b) a single "Full outfit" piece on its own. Never combine a Full outfit piece with another Top or Bottom.
            - You may add Shoes and one Jacket if they suit the outfit. Use 2 to 4 items per outfit.
            - The 3 outfits must look clearly different. Do not reuse the same Top, Bottom or Full outfit piece in more than one outfit, unless the closet has too few items.
            - Match the dress code: for party or festive occasions prefer style "party" or "ethnic", for college or casual prefer "casual", for interview or formal prefer "formal". Shoes must match the formality.
            - In "reason" write one short, specific sentence on why the pieces work together (colors, formality).

            Items:
            $list

            Reply only with JSON in this format:
            {"outfits":[{"name":"short catchy name","itemIds":["id1","id2"],"reason":"..."}]}
        """.trimIndent()
    }


    private fun parse(raw: String, items: List<ClosetItem>): List<Outfit> {
        val clean = raw.replace("```json", "").replace("```", "").trim()
        val validIds = items.map { it.id }.toSet()
        val array = JSONObject(clean).getJSONArray("outfits")

        return List(array.length()) { i ->
            val o = array.getJSONObject(i)
            val ids = o.getJSONArray("itemIds")
            Outfit(
                name = o.getString("name"),
                itemIds = List(ids.length()) { ids.getString(it) }
                    .filter { it in validIds },
                reason = o.getString("reason")
            )
        }.filter { it.itemIds.isNotEmpty() }
    }
}