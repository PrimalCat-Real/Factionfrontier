package primalcat.factionfrontier.ui.screens

import com.simibubi.create.foundation.gui.AllGuiTextures
import com.simibubi.create.foundation.gui.AllIcons
import com.simibubi.create.foundation.gui.widget.IconButton
import com.simibubi.create.foundation.gui.widget.Indicator
import com.simibubi.create.foundation.gui.widget.Indicator.State
import com.simibubi.create.foundation.gui.widget.Label
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.CommonComponents
import net.minecraft.network.chat.Component
import net.neoforged.neoforge.network.PacketDistributor
import primalcat.factionfrontier.network.payload.SelectFactionPayload

class FactionSelectionScreen(
    private val currentTier: Int = 1
) : Screen(Component.literal("Select Your Faction")) {

    override fun init() {
        super.init()

        val centerX = width / 2
        val centerY = height / 2
        val buttonWidth = 100
        val buttonHeight = 20
        val padding = 10

        this.addRenderableWidget(
            Button.builder(Component.literal("Technicians")) {
                sendFactionSelection("technicians")
            }
                .bounds(centerX - buttonWidth - padding, centerY, buttonWidth, buttonHeight)
                .build()
        )

        this.addRenderableWidget(
            Button.builder(Component.literal("Mages")) {
                sendFactionSelection("mages")
            }
                .bounds(centerX + padding, centerY, buttonWidth, buttonHeight)
                .build()
        )
    }

    private fun sendFactionSelection(factionId: String) {

        PacketDistributor.sendToServer(SelectFactionPayload(factionId))
        this.onClose()
    }

    override fun render(graphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick)

        super.render(graphics, mouseX, mouseY, partialTick)

        graphics.drawCenteredString(font, title, width / 2, height / 2 - 40, 0xFFFFFF)
    }

    override fun isPauseScreen(): Boolean {
        return false
    }
    // Кнопки
//    private lateinit var playButton: IconButton
//    private lateinit var pauseButton: IconButton
//    private lateinit var stopButton: IconButton
//    private lateinit var confirmButton: IconButton
//    private lateinit var settingsButton: IconButton
//
//    // Індикатори
//    private lateinit var playIndicator: Indicator
//    private lateinit var pauseIndicator: Indicator
//    private lateinit var stopIndicator: Indicator
//    private lateinit var settingsIndicator: Indicator
//
//    // Кнопки з різними іконками
//    private lateinit var addButton: IconButton
//    private lateinit var removeButton: IconButton
//    private lateinit var trashButton: IconButton
//    private lateinit var refreshButton: IconButton
//
//    // Labels
//    private val labels = mutableListOf<Label>()

//    override fun init() {
//        super.init()
//
//        val centerX = width / 2
//        var yOffset = 40
//
//        // === LABELS (текст) ===
//
//        // Великий заголовок
//        val titleLabel = Label(centerX - 80, yOffset, Component.literal("MAGE ACADEMY"))
//            .colored(0xAA22FF)
//            .withShadow()
//        labels.add(titleLabel)
//        addRenderableOnly(titleLabel)
//
//        yOffset += 25
//
//        val tierLabel = Label(centerX - 50, yOffset, Component.literal("Current Tier: $currentTier"))
//            .colored(0x55FF55)
//            .withShadow()
//        labels.add(tierLabel)
//        addRenderableOnly(tierLabel)
//
//        yOffset += 40
//
//        // === ICON BUTTONS з індикаторами (як в Schematicannon) ===
//
//        val buttonsStartX = centerX - 60
//
//        // Play button
//        playButton = IconButton(buttonsStartX, yOffset, AllIcons.I_PLAY)
//        playButton.withCallback<IconButton> {
//            playIndicator.state = State.GREEN
//            pauseIndicator.state = State.OFF
//            stopIndicator.state = State.OFF
//        }
//        playIndicator = Indicator(buttonsStartX, yOffset - 6, CommonComponents.EMPTY)
//        playIndicator.state = State.OFF
//        addRenderableWidget(playButton)
//        addRenderableOnly(playIndicator)
//
//        // Pause button
//        pauseButton = IconButton(buttonsStartX + 18, yOffset, AllIcons.I_PAUSE)
//        pauseButton.withCallback<IconButton> {
//            playIndicator.state = State.OFF
//            pauseIndicator.state = State.YELLOW
//            stopIndicator.state = State.OFF
//        }
//        pauseIndicator = Indicator(buttonsStartX + 18, yOffset - 6, CommonComponents.EMPTY)
//        pauseIndicator.state = State.OFF
//        addRenderableWidget(pauseButton)
//        addRenderableOnly(pauseIndicator)
//
//        // Stop button
//        stopButton = IconButton(buttonsStartX + 36, yOffset, AllIcons.I_STOP)
//        stopButton.withCallback<IconButton> {
//            playIndicator.state = State.OFF
//            pauseIndicator.state = State.OFF
//            stopIndicator.state = State.RED
//        }
//        stopIndicator = Indicator(buttonsStartX + 36, yOffset - 6, CommonComponents.EMPTY)
//        stopIndicator.state = State.RED
//        addRenderableWidget(stopButton)
//        addRenderableOnly(stopIndicator)
//
//        yOffset += 35
//
//        // === Інші іконки ===
//
//        val iconsStartX = centerX - 90
//
//        // Confirm button (зелена галочка)
//        confirmButton = IconButton(iconsStartX, yOffset, AllIcons.I_CONFIRM)
//        confirmButton.withCallback<IconButton> {
//            minecraft?.player?.sendSystemMessage(Component.literal("Confirmed!"))
//        }
//        addRenderableWidget(confirmButton)
//
//        // Add button
//        addButton = IconButton(iconsStartX + 20, yOffset, AllIcons.I_ADD)
//        addButton.withCallback<IconButton> {
//            minecraft?.player?.sendSystemMessage(Component.literal("Add clicked"))
//        }
//        addRenderableWidget(addButton)
//
//
//        // Trash button
//        trashButton = IconButton(iconsStartX + 60, yOffset, AllIcons.I_TRASH)
//        trashButton.withCallback<IconButton> {
//            minecraft?.player?.sendSystemMessage(Component.literal("Trash clicked"))
//        }
//        addRenderableWidget(trashButton)
//
//        // Refresh button
//        refreshButton = IconButton(iconsStartX + 80, yOffset, AllIcons.I_REFRESH)
//        refreshButton.withCallback<IconButton> {
//            minecraft?.player?.sendSystemMessage(Component.literal("Refresh clicked"))
//        }
//        addRenderableWidget(refreshButton)
//
//        // Settings button з індикатором
//        settingsButton = IconButton(iconsStartX + 100, yOffset, AllIcons.I_PLACEMENT_SETTINGS)
//        settingsButton.withCallback<IconButton> {
//            settingsIndicator.state = if (settingsIndicator.state == State.OFF) State.GREEN else State.OFF
//        }
//        settingsButton.setToolTip(Component.literal("Show Settings"))
//        settingsIndicator = Indicator(iconsStartX + 100, yOffset - 6, CommonComponents.EMPTY)
//        settingsIndicator.state = State.OFF
//        addRenderableWidget(settingsButton)
//        addRenderableOnly(settingsIndicator)
//
//        yOffset += 35
//
//        // === Replace mode buttons (як в Schematicannon) ===
//
//        val replaceStartX = centerX - 36
//
//        val replaceModes = listOf(
//            Triple(AllIcons.I_DONT_REPLACE, "Don't Replace", 0),
//            Triple(AllIcons.I_REPLACE_SOLID, "Replace Solid", 1),
//            Triple(AllIcons.I_REPLACE_ANY, "Replace Any", 2),
//            Triple(AllIcons.I_REPLACE_EMPTY, "Replace Empty", 3)
//        )
//
//        replaceModes.forEachIndexed { index, (icon, tooltip, mode) ->
//            val btn = IconButton(replaceStartX + index * 18, yOffset, icon)
//            btn.withCallback<IconButton> {
//                minecraft?.player?.sendSystemMessage(Component.literal("Replace mode: $tooltip (mode $mode)"))
//            }
//            btn.setToolTip(Component.literal(tooltip))
//            addRenderableWidget(btn)
//        }
//
//        yOffset += 35
//
//        // === Більше іконок для демонстрації ===
//
//        val moreIconsX = centerX - 72
//
//        val moreIcons = listOf(
//            AllIcons.I_ACTIVE,
//            AllIcons.I_PASSIVE,
//            AllIcons.I_PRIORITY_LOW,
//            AllIcons.I_PRIORITY_HIGH,
//            AllIcons.I_TARGET,
//        )
//
//        moreIcons.forEachIndexed { index, icon ->
//            val btn = IconButton(moreIconsX + index * 18, yOffset, icon)
//            btn.withCallback<IconButton> {
//                minecraft?.player?.sendSystemMessage(Component.literal("Icon $index clicked"))
//            }
//            addRenderableWidget(btn)
//        }
//
//        yOffset += 30
//
//        // Підпис знизу
//        val infoLabel = Label(centerX - 100, yOffset,
//            Component.literal("All Create UI Widgets Demo"))
//            .colored(0xFFFFFF)
//            .withShadow()
//        addRenderableOnly(infoLabel)
//    }
//
//
//    override fun render(graphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
//        renderBackground(graphics, mouseX, mouseY, partialTick)
//
//        // Рендеримо панель з текстурою Create
//        renderCreateStylePanel(graphics)
//
//        super.render(graphics, mouseX, mouseY, partialTick)
//    }
//
//    private fun renderCreateStylePanel(graphics: GuiGraphics) {
//        val panelX = width / 2 - 120
//        val panelY = 150
//
//        // Можна використати текстури з Create
//        // Наприклад AllGuiTextures.PLAYER_INVENTORY
//        AllGuiTextures.PLAYER_INVENTORY.render(graphics, panelX, panelY)
//    }
//
//    override fun renderBackground(graphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
//        // Темний напівпрозорий фон
//        graphics.fill(0, 0, width, height, 0xCC000000.toInt())
//    }
//
//    override fun isPauseScreen(): Boolean = false
}
