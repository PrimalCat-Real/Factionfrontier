package primalcat.factionfrontier.config

object HardcodedConfig {

    // Rule Sets
    val ruleSets = mapOf(
        "malumn_basic" to RuleSet(
            items = listOf(
                "malum:spirit_altar",
                "malum:runewood_item_pedestal",
                "malum:crude_scythe",
                "malum:ring_of_esoteric_spoils",
                "malum:gluttonous_brooch",
                "malum:glass_brooch",
                "malum:runic_brooch",
                "malum:elaborate_brooch",
                "malum:ornate_necklace",
                "malum:ornate_ring",
                "malum:gilded_belt",
                "malum:gilded_ring",
                "malum:ring_of_curative_talent",
                "malum:ring_of_arcane_prowess",
                "malum:ring_of_manaweaving",
                "malum:ring_of_alchemical_mastery",
                "malum:ring_of_desperate_voracity",
                "malum:ring_of_the_hoarder",
                "malum:ring_of_the_demolitionist",
                "malum:belt_of_the_starved",
                "malum:ring_of_the_rising_edge",
                "malum:belt_of_the_prospector",
                "malum:belt_of_the_magebane",
                "malum:ring_of_the_howling_maelstrom",
                "malum:totemic_staff",
                "malum:tuning_fork",
                "malum:concentrated_gluttony",
                "malum:necklace_of_blissful_harmony",
                "malum:necklace_of_the_narrow_edge",
                "malum:necklace_of_the_mystic_mirror",
                "malum:lamplighters_tongs",
                "malum:artificers_claw",
                "malum:soul_stained_steel_*"
            ),
            blocks = listOf(

            ),
        ),
        "malumn_advanced" to RuleSet(
            items = listOf(
                "malum:runic_workbench",
                "malum:waveform_runewood_totem_base",
                "malum:runewood_obelisk",
                "malum:runewood_totem_base"
            ),
            blocks = listOf(

            ),
        ),

        "ars_nouveau_basic" to RuleSet(
            items = listOf(
                "ars_nouveau:novice_spell_book",
                "ars_nouveau:source_jar",
                "ars_nouveau:arcane_core"
            ),
            blocks = listOf(
                "ars_nouveau:source_jar",
                "ars_nouveau:arcane_pedestal"
            ),
        ),
        "apprentice_mage" to RuleSet(
            includes = listOf("malumn_basic",),
            items = listOf(

            )
        ),
        "create_basic_automation" to RuleSet(
            items = listOf(
                "create:smart_chute",
                "create:large_water_wheel",
                "create:belt_connector",
                "create:crushing_wheel",
                "create:deployer",
                "create:portable_storage_interface",
                "create:mechanical_drill",
                "create:mechanical_saw",
                "create:cart_assembler",
                "create:mechanical_plough",
                "createcobblestone:mechanical_generator",
                "create:rope_pulley",
                "create:white_sail",
                "create:gantry_carriage",
                "create:contraption_controls",
                "create:sprinkler",
                "sliceanddice:slicer",
                "create:blaze_burner",
                "create:mechanical_mixer",
                "create:mechanical_harvester",
                "create:mechanical_bearing",
                "create:windmill_bearing",
                "create:gantry_shaft",
                "create:super_glue",

            ),
            blocks = listOf(
                "create:smart_chute",
                "create:large_water_wheel",
                "create:belt_connector",
                "create:crushing_wheel",
                "create:deployer",
                "create:portable_storage_interface",
                "create:mechanical_drill",
                "create:mechanical_saw",
                "create:cart_assembler",
                "create:mechanical_plough",
                "createcobblestone:mechanical_generator",
                "create:rope_pulley",
                "create:white_sail",
                "create:gantry_carriage",
                "create:contraption_controls",
                "sliceanddice:sprinkler",
                "sliceanddice:slicer",
                "create:blaze_burner",
                "create:mechanical_mixer",
                "create:mechanical_harvester",
                "create:mechanical_bearing",
                "create:windmill_bearing",
                "create:gantry_shaft",
                "create:super_glue",

            )
        ),

        "apprentice_tech" to RuleSet(
            includes = listOf("create_basic_automation"),
            items = listOf(
                "exposure:*",
                "create_bic_bit:*"
            ),
            blocks = listOf(
                "exposure:*",
                "create_bic_bit:*"
            )
        ),

        "create_packages" to RuleSet(
            items = listOf(
                "create:item_vault",
                "create:item_hatch",
                "create:packager",
                "create:repackager",
                "create:frogport",
                "create:stock_link",
                "create:stock_ticker",
                "create:redstone_requester",
                "create:factory_gauge",
                "create:display_link",
                "create:cardboard_package_*",
                "create:chain_conveyor",
                "create_connected:item_silo",
                "create_connected:inventory_access_port",
                "create_connected:inventory_bridge",
            ),
            blocks = listOf(
                "create:item_vault",
                "create:item_hatch",
                "create:packager",
                "create:repackager",
                "create:frogport",
                "create:stock_link",
                "create:stock_ticker",
                "create:redstone_requester",
                "create:factory_gauge",
                "create:display_link",
                "create:cardboard_package_*"
            )
        ),
        "create_fluids" to RuleSet(
            items = listOf(
                "create:fluid_tank",
                "create:*_valve_handle",
                "create:item_drain",
                "create:spout",
                "create:fluid_valve",
                "create:smart_fluid_pipe",
                "create:fluid_pipe",
                "copycats:copycat_fluid_pipe",
                "create_connected:fluid_vessel",
                "create:portable_fluid_interface",
                "create:steam_engine",
                "dndesires:fluid_gauge",
                "dndesires:fluid_hatch",
                "create_dragons_plus:*",
                "extra_gauges:*_gauge",
                "extra_gauges:*_gauge",
                "create:copper_diving_helmet",
                "create:netherite_diving_helmet",
                "create:netherite_diving_boots",
                "create:copper_diving_boots",
                "dndesires:hydraulic_press",
                "create:mechanical_pump",
                "create:hose_pulley",
            ),
            blocks = listOf(
                "create:fluid_tank",
                "create:*_valve_handle",
                "create:item_drain",
                "create:spout",
                "create:fluid_valve",
                "create:smart_fluid_pipe",
                "create:fluid_pipe",
                "copycats:copycat_fluid_pipe",
                "create_connected:fluid_vessel",
                "create:portable_fluid_interface",
                "create:steam_engine",
                "dndesires:fluid_gauge",
                "dndesires:fluid_hatch",
                "create_dragons_plus:*",
                "extra_gauges:*_gauge",
                "extra_gauges:*_gauge",
                "dndesires:hydraulic_press",
                "create:mechanical_pump",
                "create:hose_pulley",
            )
        ),

        "suburbs_tech" to RuleSet(
            includes = listOf("create_packages", "apprentice_tech", "create_fluids"),
            items = listOf(
                "extra_gauges:*",
                "createterminal:*"
            ),
            blocks = listOf(
                "extra_gauges:*",
                "createterminal:*"
            )
        ),

        "mechanic_tech" to RuleSet(
            includes = listOf("suburbs_tech", "create_train", "create_fishing"),
            items = listOf(
                "create_connected:fan_*"
            ),
            blocks = listOf(

            )
        ),
        "create_fishing" to RuleSet(
            items = listOf(
                "createfisheryindustry:*"
            ),
            blocks = listOf(
                "createfisheryindustry:*"
            )
        ),
        "create_train" to RuleSet(
            items = listOf(
                "bellsandwhistles:*",
                "create:track",
                "create:railway_casing",
                "create:schedule",
                "create:track_station",
                "create_track_signal",
                "create:track_observer",
                "create:controls",
                "create:train_door",
                "create:train_trapdoor",
                "create:steam_whistle",
                "create:track_station",
                "create:track_signal",
                "create:track_observer",
                "create:mechanical_roller",
                "create:display_board",

            ),
            blocks = listOf(
                "bellsandwhistles:*",
                "create:track",
                "create:railway_casing",
                "create:schedule",
                "create:track_station",
                "create_track_signal",
                "create:track_observer",
                "create:controls",
                "create:train_door",
                "create:train_trapdoor",
                "create:steam_whistle",
                "create:track_station",
                "create:track_signal",
                "create:track_observer",
                "create:mechanical_roller",
                "create:display_board",
            )
        ),
        "create_factory" to RuleSet(
            items = listOf(
                "tfmg:*"
            ),
            blocks = listOf(
                "tfmg:*"
            )
        ),
        "engineer_tech" to RuleSet(
            includes = listOf("mechanic_tech", "create_factory"),
            items = listOf(
            ),
            blocks = listOf(
            )
        ),
        "inventor_tech" to RuleSet(
            includes = listOf("engineer_tech"),
            items = listOf(
                "dndesire:stepped_lever",
                "dndesire:stirling_engine",
                "dndesire:industrial_fan",
                "dndesire:handheld_saw",
                "dndesire:handheld_drill",
                "dndesire:gatling_breaker",
                "create_jetpack:netherite_jetpack",
                "create_jetpack:jetpack",
            ),
            blocks = listOf(
            )
        ),
    )

    val factionProgressions = mapOf(
        "mages" to FactionProgressionConfig(
            id = "mage",
            icon = "minecraft:enchanted_book",
            prefix = "<gradient:#ff0000:#0000ff>[Маги]</gradient>",
            luckpermsGroup = "faction_mages",
            levels = listOf(
                FactionProgressionLevel(
                    ruleSet = "apprentice_mage",
                    description = "Начальная магия",
                    required = emptyList()
                )
            )
        ),


        "technicians" to FactionProgressionConfig(
            id = "tech",
            icon = "minecraft:iron_pickaxe",
            prefix = "<gradient:gold:yellow>[Техи]</gradient>",
            luckpermsGroup = "faction_tech",
            levels = listOf(
                FactionProgressionLevel(
                    ruleSet = "apprentice_tech",
                    description = "Базовая техника",
                    required = emptyList()
                ),
                FactionProgressionLevel(
                    ruleSet = "suburbs_tech",
                    description = "Хранилище",
                    required = emptyList()
                ),
                FactionProgressionLevel(
                    ruleSet = "mechanic_tech",
                    description = "Поезда",
                    required = emptyList()
                ),
                FactionProgressionLevel(
                    ruleSet = "engineer_tech",
                    description = "Фабрика",
                    required = emptyList()
                ),
                FactionProgressionLevel(
                    ruleSet = "inventor_tech",
                    description = "Изобретения",
                    required = emptyList()
                ),
            )
        )
    )

    fun resolveRuleSet(ruleSetId: String, visited: Set<String> = emptySet()): RuleSet {
        if (ruleSetId in visited) {
            System.err.println("ERROR: Circular dependency detected in rule set: $ruleSetId")
            return RuleSet()
        }


        val ruleSet = ruleSets[ruleSetId]

        if (ruleSet == null) {
            System.err.println("WARNING: Rule set '$ruleSetId' not found in Config. Skipping.")
            return RuleSet()
        }

        if (ruleSet.includes.isEmpty()) {
            return ruleSet
        }

        val newVisited = visited + ruleSetId
        val resolvedItems = mutableListOf<String>()
        val resolvedBlocks = mutableListOf<String>()
        val resolvedCrafting = mutableListOf<String>()
        val resolvedMods = mutableListOf<String>()

        resolvedItems.addAll(ruleSet.items)
        resolvedBlocks.addAll(ruleSet.blocks)
        resolvedCrafting.addAll(ruleSet.crafting)
        resolvedMods.addAll(ruleSet.mods)

        for (includedId in ruleSet.includes) {
            val included = resolveRuleSet(includedId, newVisited)

            resolvedItems.addAll(included.items)
            resolvedBlocks.addAll(included.blocks)
            resolvedCrafting.addAll(included.crafting)
            resolvedMods.addAll(included.mods)
        }

        return RuleSet(
            items = resolvedItems.distinct(),
            blocks = resolvedBlocks.distinct(),
            crafting = resolvedCrafting.distinct(),
            mods = resolvedMods.distinct()
        )
    }
}