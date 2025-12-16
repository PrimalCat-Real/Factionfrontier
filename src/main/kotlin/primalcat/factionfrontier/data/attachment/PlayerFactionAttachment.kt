package primalcat.factionfrontier.data.attachment

import com.mojang.serialization.Codec
import net.neoforged.neoforge.attachment.AttachmentType
import net.neoforged.neoforge.registries.DeferredRegister
import net.neoforged.neoforge.registries.NeoForgeRegistries
import primalcat.factionfrontier.Factionfrontier

import java.util.function.Supplier

object PlayerFactionAttachment {
    val ATTACHMENT_TYPES: DeferredRegister<AttachmentType<*>> =
        DeferredRegister.create(
            NeoForgeRegistries.ATTACHMENT_TYPES,
            Factionfrontier.ID
        )


    val PLAYER_FACTION: Supplier<AttachmentType<String>> =
        ATTACHMENT_TYPES.register("player_faction", Supplier {
            AttachmentType.builder(Supplier { "" })
                .serialize(Codec.STRING)
                .build()
        })

}