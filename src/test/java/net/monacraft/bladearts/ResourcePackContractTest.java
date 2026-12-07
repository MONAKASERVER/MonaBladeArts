package net.monacraft.bladearts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ResourcePackContractTest {
    private static final List<String> BLADE_IDS = List.of(
            "blade_wood", "blade_bamboo", "blade_silver_bamboo", "blade_nameless",
            "blade_rusted", "blade_sakura", "blade_ruby", "blade_white",
            "blade_kitsune_white", "blade_kitsune_black", "blade_frost", "blade_gale",
            "blade_thunder", "blade_crimson", "blade_umbra", "blade_solar",
            "blade_void", "blade_aether",
            "blade_mech_vibro", "blade_mech_thermal", "blade_mech_plasma",
            "blade_mech_rail", "blade_mech_chrono", "blade_mech_overdrive",
            "blade_pe_alchemical", "blade_pe_dark_matter", "blade_pe_red_matter", "blade_pe_klein_omega",
            "blade_inf_void_edge", "blade_inf_singularity", "blade_inf_matrix", "blade_inf_eternity");

    private static final List<String> SAYA_IDS = List.of(
            "saya_classic", "saya_white", "saya_crimson", "saya_void", "saya_mech", "saya_celestial");

    private static final List<String> MODEL_IDS = List.of(
            "blade_wood", "blade_bamboo", "blade_silver_bamboo", "blade_nameless",
            "blade_rusted", "blade_sakura", "blade_ruby", "blade_white",
            "blade_kitsune_white", "blade_kitsune_black", "blade_frost", "blade_gale",
            "blade_thunder", "blade_crimson", "blade_umbra", "blade_solar",
            "blade_void", "blade_aether",
            "blade_mech_vibro", "blade_mech_thermal", "blade_mech_plasma",
            "blade_mech_rail", "blade_mech_chrono", "blade_mech_overdrive",
            "blade_pe_alchemical", "blade_pe_dark_matter", "blade_pe_red_matter", "blade_pe_klein_omega",
            "blade_inf_void_edge", "blade_inf_singularity", "blade_inf_matrix", "blade_inf_eternity",
            "saya_classic", "saya_white", "saya_crimson", "saya_void", "saya_mech", "saya_celestial",
            "soul_fragment", "blade_soul", "soul_ingot", "soul_crystal", "soul_sphere",
            "soul_trapezohedron");

    @Test
    void everyCustomItemHasAModernItemDefinitionAndModel() throws IOException {
        Path assets = Path.of("craftengine-pack", "resourcepack", "assets", "monabladearts");

        for (String modelId : MODEL_IDS) {
            Path itemDefinition = assets.resolve(Path.of("items", modelId + ".json"));
            Path model = assets.resolve(Path.of("models", "item", modelId + ".json"));

            assertTrue(Files.isRegularFile(itemDefinition), "Missing item definition: " + modelId);
            assertTrue(Files.isRegularFile(model), "Missing item model: " + modelId);
            assertEquals(
                    "{\"model\":{\"type\":\"minecraft:model\",\"model\":\"monabladearts:item/"
                            + modelId + "\"}}",
                    Files.readString(itemDefinition).trim());
        }
    }

    @Test
    void everyBladeIsDetailedAndHasUniqueGeometry() throws IOException {
        Path models = Path.of("craftengine-pack", "resourcepack", "assets", "monabladearts", "models", "item");
        Set<String> geometries = new HashSet<>();

        Path textures = Path.of("craftengine-pack", "resourcepack", "assets", "monabladearts", "textures", "item");

        for (String blade : BLADE_IDS) {
            String json = Files.readString(models.resolve(blade + ".json"));
            int elementCount = json.split("\\\"from\\\"").length - 1;
            assertTrue(elementCount >= 20, blade + " must contain at least 20 modeled elements");
            assertTrue(json.contains("monabladearts:item/blade_base"), blade + " must inherit held-item transforms");
            assertTrue(json.contains("\"monabladearts:item/" + blade + "\""), blade + " must reference its custom texture atlas");
            assertTrue(geometries.add(json), blade + " must not be a color-only duplicate");

            Path png = textures.resolve(blade + ".png");
            assertTrue(Files.isRegularFile(png), "Missing blade texture: " + png);
            byte[] header = Files.readAllBytes(png);
            assertTrue(header.length > 8
                    && header[0] == (byte) 0x89 && header[1] == 0x50
                    && header[2] == 0x4E && header[3] == 0x47,
                    blade + ".png must be a valid PNG file");
        }

        for (String saya : SAYA_IDS) {
            Path png = textures.resolve(saya + ".png");
            assertTrue(Files.isRegularFile(png), "Missing saya texture: " + png);
        }

        for (net.monacraft.bladearts.item.BladeMaterialItem mat : net.monacraft.bladearts.item.BladeMaterialItem.values()) {
            String mid = "mat_" + mat.id();
            assertTrue(Files.isRegularFile(Path.of("craftengine-pack", "resourcepack", "assets", "monabladearts", "items", mid + ".json")), "Missing material item def: " + mid);
            assertTrue(Files.isRegularFile(models.resolve(mid + ".json")), "Missing material model: " + mid);
            assertTrue(Files.isRegularFile(textures.resolve(mid + ".png")), "Missing material texture: " + mid);
        }

        String base = Files.readString(models.resolve("blade_base.json"));
        for (String transform : List.of("gui", "ground", "fixed", "firstperson_righthand", "thirdperson_righthand")) {
            assertTrue(base.contains("\"" + transform + "\""), "Missing display transform: " + transform);
        }
    }
}
