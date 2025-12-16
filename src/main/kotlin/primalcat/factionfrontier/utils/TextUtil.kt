package primalcat.factionfrontier.utils

import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer
import net.minecraft.core.HolderLookup
import net.minecraft.network.chat.Component

object TextUtil {

    private val miniMessage = MiniMessage.miniMessage()
    private val gsonSerializer = GsonComponentSerializer.gson()

    fun parse(text: String?, registries: HolderLookup.Provider): Component {
        if (text.isNullOrEmpty()) return Component.empty()

        return try {
            val adventureComponent = miniMessage.deserialize(text)
            val json = gsonSerializer.serialize(adventureComponent)

            Component.Serializer.fromJson(json, registries) ?: Component.literal(text)
        } catch (e: Exception) {
            Component.literal(text)
        }
    }

    fun parseLegacy(text: String?): Component {
        if (text.isNullOrEmpty()) return Component.empty()
        return Component.literal(text.replace("&", "§"))
    }
}