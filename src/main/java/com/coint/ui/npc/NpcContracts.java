package com.coint.ui.npc;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Contract pools for every NPC.
 *
 * <p>There are no eras or tiers in ATM10: every pool is a flat list. Each entry is filtered through
 * the item/fluid registry before it is used, so a contract is only offered when the mod that owns
 * it is installed. That keeps a light dev instance working with a reduced pool instead of failing.</p>
 */
final class NpcContracts {

    /** One required line: an item count or a fluid amount (in mB) held in any container item. */
    record Line(String itemId, String fluidId, int amount, net.minecraft.world.item.ItemStack stack) {
        Line(String itemId, String fluidId, int amount) {
            this(itemId, fluidId, amount, net.minecraft.world.item.ItemStack.EMPTY);
        }

        boolean fluid() {
            return fluidId != null && !fluidId.isBlank();
        }
    }

    /** One generated contract. */
    record Proto(String kind, List<Line> lines, int xp, int g, String tier, int tierIndex,
                 String title, String description,
                 List<net.minecraft.world.item.ItemStack> rewardItems) {
        Proto(String kind, List<Line> lines, int xp, int g) {
            this(kind, lines, xp, g, "", 0, "", "", List.of());
        }
    }

    private NpcContracts() {}

    /* ------------------------------------------------------------- engineer */

    private static List<Proto> engineer() {
        List<Proto> out = new ArrayList<>();

        /* --- Mekanism: components and machines --- */
        add(out, item("eng_mek", 110, 55, 16, "mekanism:enriched_iron"));
        add(out, item("eng_mek", 110, 55, 16, "mekanism:enriched_gold"));
        add(out, item("eng_mek", 110, 55, 16, "mekanism:enriched_redstone"));
        add(out, item("eng_mek", 110, 55, 16, "mekanism:enriched_carbon"));
        add(out, item("eng_mek", 130, 65, 8, "mekanism:enriched_diamond"));
        add(out, item("eng_mek", 110, 55, 16, "mekanism:alloy_infused"));
        add(out, item("eng_mek", 140, 70, 8, "mekanism:alloy_reinforced"));
        add(out, item("eng_mek", 180, 90, 4, "mekanism:alloy_atomic"));

        add(out, item("eng_mek", 120, 60, 16, "mekanism:basic_control_circuit"));
        add(out, item("eng_mek", 150, 75, 8, "mekanism:advanced_control_circuit"));
        add(out, item("eng_mek", 180, 90, 4, "mekanism:elite_control_circuit"));
        add(out, item("eng_mek", 230, 115, 2, "mekanism:ultimate_control_circuit"));

        add(out, item("eng_mek", 140, 70, 4, "mekanism:steel_casing"));
        add(out, item("eng_mek", 150, 75, 16, "mekanism:structural_glass"));
        add(out, item("eng_mek", 180, 90, 4, "mekanism:induction_casing"));
        add(out, item("eng_mek", 160, 80, 8, "mekanism:superheating_element"));
        add(out, item("eng_mek", 150, 75, 4, "mekanism:energy_tablet"));
        add(out, item("eng_mek", 260, 130, 1, "mekanism:teleportation_core"));

        add(out, item("eng_mek", 120, 60, 1, "mekanism:metallurgic_infuser"));
        add(out, item("eng_mek", 120, 60, 1, "mekanism:enrichment_chamber"));
        add(out, item("eng_mek", 140, 70, 1, "mekanism:crusher"));
        add(out, item("eng_mek", 140, 70, 1, "mekanism:energized_smelter"));
        add(out, item("eng_mek", 150, 75, 1, "mekanism:osmium_compressor"));
        add(out, item("eng_mek", 150, 75, 1, "mekanism:precision_sawmill"));
        add(out, item("eng_mek", 170, 85, 1, "mekanism:purification_chamber"));
        add(out, item("eng_mek", 170, 85, 1, "mekanism:chemical_injection_chamber"));
        add(out, item("eng_mek", 170, 85, 1, "mekanism:electrolytic_separator"));
        add(out, item("eng_mek", 170, 85, 1, "mekanism:chemical_infuser"));
        add(out, item("eng_mek", 170, 85, 1, "mekanism:chemical_oxidizer"));
        add(out, item("eng_mek", 170, 85, 1, "mekanism:rotary_condensentrator"));
        add(out, item("eng_mek", 220, 110, 1, "mekanism:digital_miner"));
        add(out, item("eng_mek", 180, 90, 2, "mekanism:basic_energy_cube"));
        add(out, item("eng_mek", 230, 115, 1, "mekanism:advanced_energy_cube"));

        /* --- Applied Energistics 2: parts, buses, terminals and network blocks --- */
        add(out, item("ae_crystal", 110, 55, 32, "ae2:certus_quartz_crystal", "ae2:fluix_crystal"));
        add(out, item("ae_crystal", 120, 60, 16, "ae2:fluix_crystal"));
        add(out, item("ae_crystal", 130, 65, 8, "ae2:charged_certus_quartz_crystal"));
        add(out, item("ae_crystal", 110, 55, 16, "ae2:silicon"));

        add(out, item("ae_processor", 120, 60, 8, "ae2:logic_processor"));
        add(out, item("ae_processor", 120, 60, 8, "ae2:calculation_processor"));
        add(out, item("ae_processor", 140, 70, 4, "ae2:engineering_processor"));
        add(out, item("ae_processor", 110, 55, 16, "ae2:printed_silicon"));

        add(out, item("ae_cable", 110, 55, 64, "ae2:fluix_glass_cable"));
        add(out, item("ae_cable", 120, 60, 64, "ae2:fluix_smart_cable"));
        add(out, item("ae_cable", 130, 65, 32, "ae2:fluix_covered_cable"));
        add(out, item("ae_cable", 150, 75, 16, "ae2:fluix_covered_dense_cable"));

        add(out, item("ae_machine", 140, 70, 1, "ae2:inscriber"));
        add(out, item("ae_machine", 140, 70, 1, "ae2:charger"));
        add(out, item("ae_machine", 150, 75, 1, "ae2:vibration_chamber"));
        add(out, item("ae_machine", 130, 65, 1, "ae2:energy_acceptor"));

        add(out, item("ae_bus", 130, 65, 4, "ae2:import_bus"));
        add(out, item("ae_bus", 130, 65, 4, "ae2:export_bus"));
        add(out, item("ae_bus", 130, 65, 4, "ae2:storage_bus"));
        add(out, item("ae_bus", 140, 70, 2, "ae2:annihilation_plane"));
        add(out, item("ae_bus", 140, 70, 2, "ae2:formation_plane"));

        add(out, item("ae_terminal", 150, 75, 1, "ae2:crafting_terminal"));
        add(out, item("ae_terminal", 150, 75, 1, "ae2:pattern_encoding_terminal"));

        add(out, item("ae_network", 160, 80, 1, "ae2:drive"));
        add(out, item("ae_network", 140, 70, 2, "ae2:chest"));
        add(out, item("ae_network", 150, 75, 2, "ae2:interface"));
        add(out, item("ae_network", 150, 75, 2, "ae2:pattern_provider"));
        add(out, item("ae_network", 200, 100, 1, "ae2:controller"));

        add(out, item("ae_crafting", 140, 70, 4, "ae2:crafting_unit"));
        add(out, item("ae_crafting", 140, 70, 2, "ae2:crafting_accelerator"));
        add(out, item("ae_crafting", 150, 75, 2, "ae2:1k_crafting_storage"));
        add(out, item("ae_crafting", 170, 85, 1, "ae2:4k_crafting_storage"));

        add(out, item("ae_energy", 140, 70, 2, "ae2:energy_cell"));
        add(out, item("ae_energy", 170, 85, 1, "ae2:dense_energy_cell"));

        add(out, item("ae_cell", 130, 65, 2, "ae2:item_cell_housing"));
        add(out, item("ae_cell", 140, 70, 4, "ae2:cell_component_1k"));
        add(out, item("ae_cell", 160, 80, 2, "ae2:cell_component_4k"));

        add(out, item("ae_spatial", 200, 100, 2, "ae2:quantum_ring"));
        add(out, item("ae_spatial", 200, 100, 1, "ae2:quantum_link"));
        add(out, item("ae_spatial", 180, 90, 1, "ae2:spatial_io_port"));
        add(out, item("ae_spatial", 180, 90, 2, "ae2:spatial_pylon"));

        add(out, item("ae_wireless", 220, 110, 1, "ae2:wireless_access_point"));
        add(out, item("ae_wireless", 220, 110, 1, "ae2:wireless_terminal"));
        add(out, item("ae_wireless", 220, 110, 1, "ae2:wireless_crafting_terminal"));

        /* --- Powah: energy components --- */
        add(out, item("eng_power", 100, 50, 32, "powah:dielectric_paste"));
        add(out, item("eng_power", 110, 55, 16, "powah:dielectric_rod"));
        add(out, item("eng_power", 130, 65, 8, "powah:capacitor_basic"));
        add(out, item("eng_power", 150, 75, 4, "powah:capacitor_hardened"));
        add(out, item("eng_power", 140, 70, 8, "powah:thermoelectric_plate"));
        add(out, item("eng_power", 150, 75, 2, "powah:energy_cell_basic"));
        add(out, item("eng_power", 160, 80, 2, "powah:energy_cell_hardened"));
        add(out, item("eng_power", 130, 65, 16, "powah:energy_cable_basic"));

        add(out, item("eng_power", 150, 75, 1, "powah:furnator_basic"));
        add(out, item("eng_power", 150, 75, 1, "powah:magmator_basic"));
        add(out, item("eng_power", 160, 80, 1, "powah:solar_panel_basic"));
        add(out, item("eng_power", 180, 90, 1, "powah:reactor_basic"));

        add(out, item("eng_power", 160, 80, 4, "powah:crystal_blazing"));
        add(out, item("eng_power", 180, 90, 4, "powah:crystal_spirited"));
        add(out, item("eng_power", 200, 100, 2, "powah:crystal_niotic"));
        add(out, item("eng_power", 240, 120, 1, "powah:crystal_nitro"));
        add(out, item("eng_power", 120, 60, 16, "powah:dry_ice"));
        add(out, item("eng_power", 130, 65, 16, "powah:uraninite"));

        /* --- Immersive Engineering: heavy components --- */
        add(out, item("eng_ie", 110, 55, 16, "immersiveengineering:component_iron"));
        add(out, item("eng_ie", 140, 70, 8, "immersiveengineering:component_steel"));
        add(out, item("eng_ie", 150, 75, 4, "immersiveengineering:component_electronic"));
        add(out, item("eng_ie", 190, 95, 2, "immersiveengineering:component_electronic_adv"));
        add(out, item("eng_ie", 120, 60, 8, "immersiveengineering:circuit_board"));
        add(out, item("eng_ie", 140, 70, 4, "immersiveengineering:rs_engineering"));
        add(out, item("eng_ie", 120, 60, 8, "immersiveengineering:logic_circuit"));
        add(out, item("eng_ie", 130, 65, 4, "immersiveengineering:coil_lv"));
        add(out, item("eng_ie", 160, 80, 2, "immersiveengineering:coil_mv"));
        add(out, item("eng_ie", 140, 70, 4, "immersiveengineering:capacitor_lv"));
        add(out, item("eng_ie", 170, 85, 2, "immersiveengineering:capacitor_mv"));
        add(out, item("eng_ie", 130, 65, 16, "immersiveengineering:plate_steel"));
        add(out, item("eng_ie", 120, 60, 4, "immersiveengineering:wirecoil_copper"));
        add(out, item("eng_ie", 160, 80, 2, "immersiveengineering:wirecoil_electrum"));
        return out;
    }

    /* -------------------------------------------------------------- chemist */

    private static List<Proto> chemist() {
        List<Proto> out = new ArrayList<>();

        // Salts and dusts.
        add(out, item("chem_base", 110, 55, 32, "mekanism:dust_sulfur"));
        add(out, item("chem_base", 110, 55, 32, "mekanism:salt"));
        add(out, item("chem_base", 120, 60, 16, "mekanism:dust_lithium"));
        add(out, item("chem_base", 120, 60, 16, "mekanism:dust_fluorite"));
        add(out, item("chem_base", 130, 65, 16, "mekanism:fluorite_gem"));
        add(out, item("chem_base", 110, 55, 32, "immersiveengineering:dust_saltpeter"));
        add(out, item("chem_base", 110, 55, 32, "immersiveengineering:dust_sulfur"));

        // Gases.
        add(out, fluid("chem_gas", 110, 55, 4000, "mekanism:oxygen"));
        add(out, fluid("chem_gas", 110, 55, 4000, "mekanism:hydrogen"));
        add(out, fluid("chem_gas", 120, 60, 2000, "mekanism:chlorine"));
        add(out, fluid("chem_gas", 130, 65, 2000, "mekanism:ethene"));
        add(out, fluid("chem_gas", 100, 50, 4000, "mekanism:steam"));
        add(out, fluid("chem_gas", 120, 60, 2000, "mekanism:brine"));

        // Acids.
        add(out, fluid("chem_acid", 130, 65, 2000, "mekanism:sulfuric_acid"));
        add(out, fluid("chem_acid", 160, 80, 1000, "mekanism:hydrofluoric_acid"));
        add(out, fluid("chem_acid", 130, 65, 2000, "modern_industrialization:hydrochloric_acid"));

        // Solvents.
        add(out, fluid("chem_solvent", 120, 60, 2000, "modern_industrialization:benzene"));
        add(out, fluid("chem_solvent", 120, 60, 2000, "modern_industrialization:ethanol"));
        add(out, fluid("chem_solvent", 120, 60, 2000, "immersiveengineering:ethanol"));
        add(out, fluid("chem_solvent", 110, 55, 4000, "immersiveengineering:creosote"));

        // Polymers.
        add(out, item("chem_polymer", 150, 75, 16, "mekanism:hdpe_pellet"));
        add(out, item("chem_polymer", 170, 85, 8, "mekanism:substrate"));
        add(out, fluid("chem_polymer", 140, 70, 2000, "modern_industrialization:polyethylene"));
        add(out, fluid("chem_polymer", 150, 75, 2000,
                "modern_industrialization:polyvinyl_chloride"));

        // Waste disposal: pays less but needs no production.
        add(out, fluid("chem_waste", 90, 45, 4000, "modern_industrialization:creosote"));
        add(out, fluid("chem_waste", 90, 45, 4000, "modern_industrialization:shale_oil"));
        add(out, fluid("chem_waste", 100, 50, 4000, "modern_industrialization:crude_oil"));

        // Rare reagents: small amount, triple pay.
        add(out, item("chem_special", 260, 130, 1, "mekanism:pellet_plutonium"));
        add(out, item("chem_special", 280, 140, 1, "mekanism:pellet_polonium"));
        add(out, item("chem_special", 340, 170, 1, "mekanism:pellet_antimatter"));
        add(out, fluid("chem_special", 260, 130, 1000, "mekanism:uranium_hexafluoride"));
        add(out, fluid("chem_special", 240, 120, 1000, "mekanism:lithium"));

        // Reaction mixtures: two or three components in one delivery.
        add(out, multi("chem_mix", 180, 90,
                fluidLine(1000, "mekanism:oxygen"),
                fluidLine(1000, "mekanism:hydrogen")));
        add(out, multi("chem_mix", 190, 95,
                fluidLine(1000, "mekanism:chlorine"),
                fluidLine(1000, "mekanism:hydrogen")));
        add(out, multi("chem_mix", 200, 100,
                fluidLine(2000, "mekanism:sulfuric_acid"),
                line(32, "mekanism:salt")));
        return out;
    }

    /* ------------------------------------------------------------ geologist */

    private static List<Proto> geologist() {
        List<Proto> out = new ArrayList<>();

        // Common ore: 512 items = 8 stacks, still fits any inventory.
        for (String id : List.of("minecraft:raw_iron", "minecraft:raw_copper", "minecraft:raw_gold",
                "mekanism:raw_osmium", "mekanism:raw_lead", "mekanism:raw_tin",
                "undergarden:raw_cloggrum", "undergarden:raw_froststeel")) {
            add(out, item("geo_common", 100, 50, 512, id));
        }

        // Bulk: 1024 items = 16 stacks. The hard cap is the inventory itself.
        for (String id : List.of("minecraft:raw_iron", "minecraft:raw_copper",
                "mekanism:raw_osmium", "mekanism:raw_lead", "mekanism:raw_tin")) {
            add(out, item("geo_bulk", 140, 70, 1024, id));
        }

        // Rock: cheap bulk filler.
        for (String id : List.of("minecraft:granite", "minecraft:diorite", "minecraft:andesite",
                "minecraft:deepslate", "minecraft:basalt", "minecraft:blackstone",
                "minecraft:tuff", "minecraft:calcite", "minecraft:dripstone_block",
                "minecraft:smooth_basalt", "undergarden:depthrock",
                "allthemodium:ancient_stone")) {
            add(out, item("geo_stone", 80, 40, 1024, id));
        }

        // Rare ore: small counts, triple pay.
        add(out, item("geo_rare", 300, 150, 32, "mekanism:raw_uranium"));
        add(out, item("geo_rare", 300, 150, 16, "occultism:raw_iesnium"));
        add(out, item("geo_rare", 300, 150, 8, "minecraft:ancient_debris"));
        add(out, item("geo_rare", 320, 160, 8, "allthemodium:raw_allthemodium"));
        add(out, item("geo_rare", 360, 180, 4, "allthemodium:raw_vibranium"));
        add(out, item("geo_rare", 420, 210, 2, "allthemodium:raw_unobtainium"));

        // Gems: small counts, moderate pay.
        add(out, item("geo_gem", 130, 65, 64, "minecraft:quartz"));
        add(out, item("geo_gem", 140, 70, 32, "minecraft:amethyst_shard"));
        add(out, item("geo_gem", 150, 75, 32, "minecraft:emerald"));
        add(out, item("geo_gem", 160, 80, 32, "minecraft:diamond"));
        add(out, item("geo_gem", 130, 65, 32, "minecraft:lapis_lazuli"));
        add(out, item("geo_gem", 150, 75, 32, "mekanism:fluorite_gem"));
        add(out, item("geo_gem", 170, 85, 16, "undergarden:utherium_crystal"));
        add(out, item("geo_gem", 170, 85, 16, "undergarden:regalium_crystal"));
        add(out, item("geo_gem", 220, 110, 4, "allthemodium:allthemodium_crystal"));
        add(out, item("geo_gem", 280, 140, 2, "allthemodium:vibranium_crystal"));

        // Alloys - the metallurgy branch. 32 ingots = half a stack.
        add(out, item("geo_alloy", 140, 70, 32, "mekanism:ingot_steel"));
        add(out, item("geo_alloy", 140, 70, 32, "mekanism:ingot_osmium"));
        add(out, item("geo_alloy", 130, 65, 32, "mekanism:ingot_lead"));
        add(out, item("geo_alloy", 130, 65, 32, "mekanism:ingot_tin"));
        add(out, item("geo_alloy", 140, 70, 32, "mekanism:ingot_bronze"));
        add(out, item("geo_alloy", 160, 80, 32, "mekanism:ingot_uranium"));
        add(out, item("geo_alloy", 180, 90, 16, "mekanism:ingot_refined_obsidian"));
        add(out, item("geo_alloy", 160, 80, 16, "mekanism:ingot_refined_glowstone"));

        add(out, item("geo_alloy", 140, 70, 32, "immersiveengineering:ingot_steel"));
        add(out, item("geo_alloy", 130, 65, 32, "immersiveengineering:ingot_aluminum"));
        add(out, item("geo_alloy", 140, 70, 32, "immersiveengineering:ingot_constantan"));
        add(out, item("geo_alloy", 140, 70, 32, "immersiveengineering:ingot_electrum"));
        add(out, item("geo_alloy", 130, 65, 32, "immersiveengineering:ingot_nickel"));
        add(out, item("geo_alloy", 140, 70, 32, "immersiveengineering:ingot_silver"));
        add(out, item("geo_alloy", 140, 70, 32, "immersiveengineering:ingot_lead"));
        add(out, item("geo_alloy", 160, 80, 16, "immersiveengineering:ingot_uranium"));
        add(out, item("geo_alloy", 130, 65, 32, "silentgems:silver_ingot"));
        add(out, item("geo_alloy", 130, 65, 32, "undergarden:cloggrum_ingot"));
        add(out, item("geo_alloy", 140, 70, 32, "undergarden:froststeel_ingot"));
        add(out, item("geo_alloy", 170, 85, 16, "undergarden:forgotten_ingot"));

        add(out, item("geo_alloy", 190, 95, 16, "allthemodium:allthemodium_ingot"));
        add(out, item("geo_alloy", 260, 130, 8, "allthemodium:vibranium_ingot"));
        add(out, item("geo_alloy", 320, 160, 4, "allthemodium:unobtainium_ingot"));
        add(out, item("geo_alloy", 300, 150, 4,
                "allthemodium:vibranium_allthemodium_alloy_ingot"));
        add(out, item("geo_alloy", 340, 170, 4,
                "allthemodium:unobtainium_vibranium_alloy_ingot"));
        add(out, item("geo_alloy", 380, 190, 2,
                "allthemodium:unobtainium_allthemodium_alloy_ingot"));

        // Ore set: three kinds in one delivery.
        add(out, multi("geo_set", 220, 110,
                line(256, "minecraft:raw_iron"),
                line(256, "mekanism:raw_osmium"),
                line(256, "mekanism:raw_lead")));
        add(out, multi("geo_set", 250, 125,
                line(128, "mekanism:raw_tin"),
                line(128, "minecraft:raw_copper"),
                line(128, "undergarden:raw_cloggrum")));
        return out;
    }

    /* ---------------------------------------------------------------- witch */

    private static List<Proto> witch() {
        List<Proto> out = new ArrayList<>();

        /* --- Ars Nouveau --- */
        add(out, item("witch_source", 120, 60, 32, "ars_nouveau:source_gem"));
        add(out, item("witch_source", 110, 55, 32, "ars_nouveau:magebloom"));
        add(out, item("witch_source", 110, 55, 32, "ars_nouveau:magebloom_fiber"));
        add(out, item("witch_source", 140, 70, 16, "ars_nouveau:experience_gem"));
        add(out, item("witch_source", 150, 75, 16, "ars_nouveau:source_gem_block"));
        add(out, item("witch_source", 140, 70, 4, "ars_nouveau:jar_of_light"));
        add(out, item("witch_source", 150, 75, 8, "ars_nouveau:greater_experience_gem"));

        // Glyphs.
        add(out, item("witch_glyph", 120, 60, 32, "ars_nouveau:blank_parchment"));
        add(out, item("witch_glyph", 130, 65, 16, "ars_nouveau:spell_parchment"));
        for (String glyph : List.of("glyph_projectile", "glyph_amplify", "glyph_aoe",
                "glyph_harm", "glyph_break", "glyph_light", "glyph_cut", "glyph_crush",
                "glyph_bounce", "glyph_blink")) {
            add(out, item("witch_glyph", 160, 80, 8, "ars_nouveau:" + glyph));
        }
        for (String glyph : List.of("glyph_explosion", "glyph_delay", "glyph_dispel",
                "glyph_summon_undead", "glyph_smelt")) {
            add(out, item("witch_glyph", 180, 90, 4, "ars_nouveau:" + glyph));
        }

        // Wilden trophies and familiar tokens.
        for (String trophy : List.of("wilden_horn", "wilden_spike", "wilden_wing")) {
            add(out, item("witch_wilden", 150, 75, 8, "ars_nouveau:" + trophy));
        }
        add(out, multi("witch_wilden", 220, 110,
                line(8, "ars_nouveau:wilden_horn"),
                line(8, "ars_nouveau:wilden_spike"),
                line(8, "ars_nouveau:wilden_wing")));
        add(out, item("witch_wilden", 200, 100, 1, "ars_nouveau:wilden_tribute"));
        add(out, item("witch_familiar", 170, 85, 4, "ars_nouveau:whirlisprig_shards"));
        add(out, item("witch_familiar", 170, 85, 4, "ars_nouveau:drygmy_shard"));
        add(out, item("witch_familiar", 170, 85, 4, "ars_nouveau:starbuncle_shards"));
        add(out, item("witch_familiar", 170, 85, 4, "ars_nouveau:wixie_shards"));
        add(out, item("witch_familiar", 160, 80, 4, "ars_nouveau:summon_focus"));
        add(out, item("witch_familiar", 130, 65, 16, "ars_nouveau:blank_thread"));

        // Essences.
        for (String essence : List.of("air_essence", "fire_essence", "earth_essence",
                "water_essence")) {
            add(out, item("witch_essence", 140, 70, 16, "ars_nouveau:" + essence));
        }
        for (String essence : List.of("abjuration_essence", "conjuration_essence",
                "manipulation_essence")) {
            add(out, item("witch_essence", 170, 85, 8, "ars_nouveau:" + essence));
        }
        add(out, multi("witch_essence", 190, 95,
                line(8, "ars_nouveau:air_essence"),
                line(8, "ars_nouveau:fire_essence"),
                line(8, "ars_nouveau:water_essence")));

        // Tomes and magic infrastructure.
        add(out, item("witch_tome", 200, 100, 1, "ars_nouveau:novice_spell_book"));
        add(out, item("witch_tome", 260, 130, 1, "ars_nouveau:apprentice_spell_book"));
        add(out, item("witch_tome", 400, 200, 1, "ars_nouveau:archmage_spell_book"));
        add(out, item("witch_tome", 260, 130, 1, "ars_nouveau:caster_tome"));
        add(out, item("witch_arcane", 300, 150, 2, "ars_nouveau:enchanting_apparatus"));
        add(out, item("witch_arcane", 200, 100, 2, "ars_nouveau:arcane_pedestal"));
        add(out, item("witch_arcane", 320, 160, 1, "ars_nouveau:arcane_core"));

        /* --- Occultism --- */
        add(out, item("witch_occult", 100, 50, 64, "occultism:otherworld_log"));
        add(out, item("witch_occult", 100, 50, 64, "occultism:otherstone"));
        add(out, item("witch_occult", 100, 50, 64, "occultism:otherplanks"));
        add(out, item("witch_occult", 110, 55, 8, "occultism:otherworld_sapling"));
        add(out, item("witch_occult", 150, 75, 16, "occultism:raw_iesnium"));
        add(out, item("witch_occult", 180, 90, 8, "occultism:iesnium_ingot"));
        add(out, item("witch_occult", 160, 80, 16, "occultism:iesnium_dust"));
        add(out, item("witch_occult", 200, 100, 4, "occultism:spirit_attuned_gem"));
        add(out, item("witch_occult", 230, 115, 2, "occultism:spirit_attuned_crystal"));
        add(out, item("witch_occult", 200, 100, 2, "occultism:infused_lenses"));

        add(out, item("witch_occult", 120, 60, 16, "occultism:chalk_white"));
        add(out, item("witch_occult", 140, 70, 8, "occultism:chalk_red"));
        add(out, item("witch_occult", 160, 80, 4, "occultism:chalk_gold"));
        add(out, item("witch_occult", 180, 90, 4, "occultism:chalk_purple"));
        add(out, item("witch_occult", 240, 120, 1, "occultism:chalk_void"));

        add(out, item("witch_occult", 200, 100, 1, "occultism:book_of_binding_bound_foliot"));
        add(out, item("witch_occult", 260, 130, 1, "occultism:book_of_binding_bound_djinni"));
        add(out, item("witch_occult", 320, 160, 1, "occultism:book_of_binding_bound_afrit"));
        add(out, item("witch_occult", 380, 190, 1, "occultism:book_of_binding_bound_marid"));
        add(out, item("witch_occult", 200, 100, 1, "occultism:magic_lamp_empty"));
        add(out, item("witch_occult", 220, 110, 2, "occultism:soul_gem"));
        add(out, item("witch_occult", 300, 150, 1, "occultism:trinity_gem"));
        add(out, item("witch_occult", 260, 130, 1, "occultism:familiar_ring"));
        add(out, item("witch_occult", 180, 90, 1, "occultism:dictionary_of_spirits"));

        /* --- Mystical Agriculture --- */
        add(out, item("witch_seed", 100, 50, 64, "mysticalagriculture:inferium_essence"));
        add(out, item("witch_seed", 120, 60, 32, "mysticalagriculture:prudentium_essence"));
        add(out, item("witch_seed", 140, 70, 16, "mysticalagriculture:tertium_essence"));
        add(out, item("witch_seed", 160, 80, 8, "mysticalagriculture:imperium_essence"));
        add(out, item("witch_seed", 200, 100, 4, "mysticalagriculture:supremium_essence"));
        add(out, item("witch_seed", 260, 130, 2,
                "mysticalagriculture:awakened_supremium_essence"));
        add(out, item("witch_seed", 110, 55, 16, "mysticalagriculture:prosperity_shard"));
        add(out, item("witch_seed", 110, 55, 32, "mysticalagriculture:soulium_dust"));
        add(out, item("witch_seed", 120, 60, 4, "mysticalagriculture:inferium_seeds"));
        add(out, item("witch_seed", 140, 70, 4, "mysticalagriculture:mystical_seeds"));
        add(out, item("witch_seed", 120, 60, 8, "mysticalagriculture:experience_essence"));
        add(out, item("witch_seed", 120, 60, 8, "mysticalagriculture:nature_essence"));

        /* --- Nature's Aura and Evilcraft relics --- */
        add(out, item("witch_aura", 130, 65, 16, "naturesaura:infused_iron"));
        add(out, item("witch_aura", 140, 70, 16, "naturesaura:tainted_gold"));
        add(out, item("witch_aura", 180, 90, 8, "naturesaura:sky_ingot"));
        add(out, item("witch_aura", 180, 90, 8, "naturesaura:depth_ingot"));
        add(out, item("witch_aura", 120, 60, 8, "naturesaura:ancient_stick"));
        add(out, item("witch_aura", 120, 60, 8, "naturesaura:aura_bloom"));
        add(out, item("witch_aura", 200, 100, 2, "naturesaura:eye"));
        add(out, item("witch_aura", 280, 140, 1, "naturesaura:eye_improved"));
        add(out, item("witch_aura", 220, 110, 1, "naturesaura:conversion_catalyst"));
        add(out, item("witch_aura", 220, 110, 1, "naturesaura:crushing_catalyst"));
        add(out, item("witch_aura", 200, 100, 2, "naturesaura:aura_cache"));
        for (String token : List.of("token_joy", "token_sorrow", "token_anger")) {
            add(out, item("witch_aura", 240, 120, 1, "naturesaura:" + token));
        }

        add(out, item("witch_aura", 130, 65, 16, "evilcraft:dark_gem"));
        add(out, item("witch_aura", 120, 60, 32, "evilcraft:dark_gem_crushed"));
        add(out, item("witch_aura", 180, 90, 4, "evilcraft:dark_power_gem"));
        add(out, item("witch_aura", 160, 80, 8, "evilcraft:vengeance_essence"));
        add(out, item("witch_aura", 170, 85, 8, "evilcraft:hardened_blood_shard"));
        add(out, item("witch_aura", 200, 100, 2, "evilcraft:blood_pearl_of_teleportation"));
        add(out, item("witch_aura", 260, 130, 1, "evilcraft:origins_of_darkness"));
        add(out, item("witch_aura", 320, 160, 1, "evilcraft:bowl_of_promises_tier3"));
        return out;
    }

    /* --------------------------------------------------------------- pools */

    /** Code-defined pool, used as a seed for JSON and as a fallback when the file is broken. */
    static List<Proto> builtinOffers(NpcKind kind) {
        return switch (kind) {
            case CHEMIST -> chemist();
            case GEOLOGIST -> geologist();
            case WITCH -> witch();
            case ENGINEER -> engineer();
        };
    }

    /** Materialises every built-in entry for the first-run {@code contracts.json}. */
    static List<ContractDef> seedContracts() {
        List<ContractDef> out = new ArrayList<>();
        java.util.Set<String> seen = new java.util.HashSet<>();
        int index = 0;
        for (NpcKind kind : NpcKind.values()) {
            for (Proto proto : builtinOffers(kind)) {
                String sig = kind.id() + "|" + signature(proto);
                if (!seen.add(sig)) continue;
                ContractDef def = new ContractDef();
                def.id = "builtin_" + kind.id().toLowerCase(Locale.ROOT) + "_" + (index++);
                def.npc = kind.id();
                def.kind = proto.kind();
                def.origin = "SYSTEM";
                def.minEra = "";
                def.xp = proto.xp();
                def.gluons = proto.g();
                for (Line line : proto.lines()) {
                    ContractDef.Requirement req = new ContractDef.Requirement();
                    req.amount = line.amount();
                    if (line.fluid()) {
                        req.fluid = line.fluidId();
                    } else {
                        Item item = BuiltInRegistries.ITEM.get(
                                ResourceLocation.parse(line.itemId()));
                        if (item == null || item == Items.AIR) continue;
                        req.stack = snbt(new ItemStack(item, 1));
                    }
                    def.requirements.add(req);
                }
                if (!def.requirements.isEmpty()) out.add(def);
            }
        }
        return out;
    }

    private static String signature(Proto proto) {
        StringBuilder sb = new StringBuilder();
        for (Line line : proto.lines()) {
            sb.append('|').append(line.itemId()).append(':')
                    .append(line.fluidId() == null ? "" : line.fluidId()).append(':')
                    .append(line.amount());
        }
        return sb.toString();
    }

    /** ItemStack -> SNBT, the format used by the editable JSON file. */
    static String snbt(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return "";
        return com.coint.common.ItemStacks.save(stack).toString();
    }

    /* ------------------------------------------------------------- helpers */

    private static void add(List<Proto> out, Proto proto) {
        if (proto != null) out.add(proto);
    }

    private static Proto item(String kind, int xp, int g, int amount, String... ids) {
        for (String id : ids) {
            if (itemExists(id)) {
                return new Proto(kind, List.of(new Line(id, "", amount)), xp, g);
            }
        }
        return null;
    }

    private static Proto fluid(String kind, int xp, int g, int mb, String fluidId) {
        String cell = cellFor(mb);
        if (cell == null || !fluidExists(fluidId)) return null;
        return new Proto(kind, List.of(new Line(cell, fluidId, mb)), xp, g);
    }

    private static Line line(int amount, String... ids) {
        for (String id : ids) {
            if (itemExists(id)) return new Line(id, "", amount);
        }
        return null;
    }

    /** Fluid line for a multi-ingredient contract; {@code mb} is measured in mB. */
    private static Line fluidLine(int mb, String fluidId) {
        String cell = cellFor(mb);
        if (cell == null || !fluidExists(fluidId)) return null;
        return new Line(cell, fluidId, mb);
    }

    private static Proto multi(String kind, int xp, int g, Line... lines) {
        List<Line> ok = new ArrayList<>();
        for (Line line : lines) {
            if (line == null) return null;
            ok.add(line);
        }
        return new Proto(kind, List.copyOf(ok), xp, g);
    }

    /**
     * Display container for a fluid contract. Turn-in accepts any {@code IFluidHandlerItem}, so the
     * icon is just a plain bucket; a single bucket holds 1000 mB, larger orders are shown with the
     * same icon and the exact mB count in the card.
     */
    static String cellFor(int mb) {
        return itemExists("minecraft:bucket") ? "minecraft:bucket" : null;
    }

    static boolean itemExists(String id) {
        if (id == null || id.isBlank()) return false;
        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
        return item != null && item != Items.AIR;
    }

    static boolean fluidExists(String id) {
        if (id == null || id.isBlank()) return false;
        ResourceLocation key = ResourceLocation.parse(id);
        Fluid fluid = BuiltInRegistries.FLUID.get(key);
        // The fluid registry is defaulted: unknown ids resolve to minecraft:empty.
        return fluid != null && key.equals(BuiltInRegistries.FLUID.getKey(fluid));
    }
}
