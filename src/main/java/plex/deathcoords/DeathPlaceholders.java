package plex.deathcoords;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.OfflinePlayer;
import io.papermc.paper.plugin.configuration.PluginMeta;

import java.util.Locale;
import java.util.function.Supplier;

final class DeathPlaceholders extends PlaceholderExpansion {
    private final DeathStore store;
    private final Supplier<Settings> settings;
    private final PluginMeta description;

    DeathPlaceholders(DeathStore store, Supplier<Settings> settings, PluginMeta description) {
        this.store = store;
        this.settings = settings;
        this.description = description;
    }

    @Override
    public String getIdentifier() {
        return "plexdeathcoords";
    }

    @Override
    public String getAuthor() {
        return description.getAuthors().isEmpty() ? description.getName() : String.join(", ", description.getAuthors());
    }

    @Override
    public String getVersion() {
        return description.getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onRequest(OfflinePlayer player, String params) {
        if (player == null) {
            return "";
        }
        String key = params.toLowerCase(Locale.ROOT);
        DeathLocation death = store.get(player.getUniqueId());
        if (key.equals("has_death")) {
            return Boolean.toString(death != null);
        }
        if (death == null) {
            return switch (key) {
                case "x", "y", "z", "world", "coordinates", "ago", "timestamp" -> "";
                default -> null;
            };
        }
        Settings current = settings.get();
        return switch (key) {
            case "x" -> current.coordinate(death.x());
            case "y" -> current.coordinate(death.y());
            case "z" -> current.coordinate(death.z());
            case "world" -> death.worldName();
            case "coordinates" -> current.coordinates(death);
            case "ago" -> PlainTextComponentSerializer.plainText().serialize(current.age(death, System.currentTimeMillis()));
            case "timestamp" -> Long.toString(death.timestamp());
            default -> null;
        };
    }
}
