package plex.deathcoords;

import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.PluginDescriptionFile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.InputStreamReader;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

class DeathPlaceholdersTest {
    @TempDir
    Path directory;

    @Test
    void returnsFormattedValuesForSavedDeathAndBlanksOtherwise() throws Exception {
        UUID playerId = UUID.randomUUID();
        Settings settings = settings("coordinate-precision: 1\n");
        try (DeathStore store = new DeathStore(directory.resolve("deaths.yml"), Logger.getLogger(getClass().getName()))) {
            DeathPlaceholders placeholders = new DeathPlaceholders(store, () -> settings,
                    new PluginDescriptionFile("PlexDeathCoords", "1.2.0", "plex.deathcoords.PlexDeathCoords"));
            OfflinePlayer player = player(playerId);
            assertEquals("plexdeathcoords", placeholders.getIdentifier());
            assertEquals("1.2.0", placeholders.getVersion());
            assertTrue(placeholders.persist());
            assertEquals("false", placeholders.onRequest(player, "has_death"));
            assertEquals("", placeholders.onRequest(player, "x"));
            assertNull(placeholders.onRequest(player, "unknown"));
            long timestamp = System.currentTimeMillis() - 120_000;
            store.put(playerId, new DeathLocation(UUID.randomUUID(), "world_nether", -10.26, 64, 20.04, timestamp));
            assertEquals("true", placeholders.onRequest(player, "has_death"));
            assertEquals("-10.3", placeholders.onRequest(player, "x"));
            assertEquals("64.0", placeholders.onRequest(player, "Y"));
            assertEquals("20.0", placeholders.onRequest(player, "z"));
            assertEquals("-10.3, 64.0, 20.0", placeholders.onRequest(player, "coordinates"));
            assertEquals("world_nether", placeholders.onRequest(player, "world"));
            assertEquals("2m", placeholders.onRequest(player, "ago"));
            assertEquals(Long.toString(timestamp), placeholders.onRequest(player, "timestamp"));
            assertNull(placeholders.onRequest(player, "unknown"));
            assertEquals("", placeholders.onRequest(null, "x"));
        }
    }

    private OfflinePlayer player(UUID id) {
        return (OfflinePlayer) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] {OfflinePlayer.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getUniqueId" -> id;
                    case "toString" -> "OfflinePlayer";
                    default -> throw new AssertionError("Unexpected interaction: " + method.getName());
                });
    }

    private Settings settings(String yaml) throws Exception {
        Path file = directory.resolve("config.yml");
        Files.writeString(file, yaml);
        try (var reader = new InputStreamReader(Objects.requireNonNull(getClass().getResourceAsStream("/config.yml")),
                StandardCharsets.UTF_8)) {
            return Settings.load(file, reader);
        }
    }
}
