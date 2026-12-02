package gg.mira.backpacks;

import org.bukkit.plugin.java.JavaPlugin;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.stream.Stream;

/** Copies legacy backpack records before the new plugin loads any storage. */
final class ValkyriaBackpacksDataMigration {
    private ValkyriaBackpacksDataMigration() {}

    static void migrate(JavaPlugin plugin) {
        Path destination = plugin.getDataFolder().toPath().toAbsolutePath().normalize();
        Path parent = destination.getParent();
        if (parent == null) return;
        Path legacy = parent.resolve("MiraBackpacks");
        if (!Files.isDirectory(legacy)) return;

        try (Stream<Path> walk = Files.walk(legacy)) {
            for (Path source : walk.filter(Files::isRegularFile).toList()) {
                Path relative = legacy.relativize(source);
                Path target = destination.resolve(relative).normalize();
                if (!target.startsWith(destination)) throw new IOException("Unsafe migration path: " + relative);
                Files.createDirectories(target.getParent());
                if (Files.notExists(target)) Files.copy(source, target, StandardCopyOption.COPY_ATTRIBUTES);
            }
            plugin.getLogger().info("Legacy backpack records copied where missing; MiraBackpacks data preserved.");
        } catch (IOException ex) {
            throw new IllegalStateException("Backpack data migration failed. Startup stopped to prevent data loss.", ex);
        }
    }
}
