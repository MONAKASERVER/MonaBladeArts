package net.monacraft.bladearts.combat;

import net.monacraft.bladearts.MonaBladeArtsPlugin;
import net.monacraft.bladearts.item.BladeType;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Server-authoritative 3D slash animation and visual motion engine.
 * Combines multi-tick sweeping 3D particle ribbons, blade-specific elemental accents,
 * and interpolated non-persistent ItemDisplay phantom blades for vanilla clients.
 */
public final class BladeAnimationEngine {
    private final MonaBladeArtsPlugin plugin;
    private final Set<ItemDisplay> activeDisplays = new HashSet<>();

    public BladeAnimationEngine(MonaBladeArtsPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Plays a multi-frame 3D animated slash arc tailored to the combo step and stance.
     */
    public void playSlash(Player player, BladeType blade, ItemStack held, int step, boolean draw, boolean dash, boolean air, boolean hit) {
        World world = player.getWorld();
        Location eye = player.getEyeLocation();
        Vector forward = eye.getDirection().normalize();
        Vector right = forward.clone().crossProduct(new Vector(0, 1, 0));
        if (right.lengthSquared() < 0.001) right = new Vector(1, 0, 0);
        else right.normalize();
        Vector up = right.clone().crossProduct(forward).normalize();

        // Determine 3D slash plane tilt, radius, sweep direction, and arc span
        double tiltDeg;
        double spanDeg;
        double radius;
        boolean reverse;
        if (draw) {
            tiltDeg = 4.0;
            spanDeg = 165.0;
            radius = 2.65;
            reverse = false;
        } else if (dash) {
            tiltDeg = -10.0;
            spanDeg = 135.0;
            radius = 2.5;
            reverse = false;
        } else if (air) {
            tiltDeg = step == 3 ? 88.0 : (step == 1 ? 35.0 : -35.0);
            spanDeg = step == 3 ? 150.0 : 140.0;
            radius = step == 3 ? 2.6 : 2.25;
            reverse = step == 2;
        } else {
            switch (step) {
                case 1 -> { tiltDeg = 32.0;  spanDeg = 130.0; radius = 2.2;  reverse = false; } // 袈裟斬り
                case 2 -> { tiltDeg = -32.0; spanDeg = 130.0; radius = 2.2;  reverse = true;  } // 逆袈裟
                case 3 -> { tiltDeg = 82.0;  spanDeg = 140.0; radius = 2.35; reverse = true;  } // 斬り上げ
                default -> { tiltDeg = 6.0;  spanDeg = 210.0; radius = 2.85; reverse = false; } // 凪払い (wide finisher)
            }
        }

        double tiltRad = Math.toRadians(tiltDeg);
        Vector planeU = right.clone().multiply(Math.cos(tiltRad)).add(up.clone().multiply(Math.sin(tiltRad))).normalize();
        Vector planeV = forward.clone();

        Particle.DustOptions primaryDust = new Particle.DustOptions(blade.primaryColor(), (step == 4 || draw) ? 1.15f : 0.9f);
        Particle.DustOptions secondaryDust = new Particle.DustOptions(blade.secondaryColor(), 0.72f);
        Particle accent = accentParticle(blade.artStyle());

        // Animate the slash ribbon sweeping smoothly over 3 ticks
        int frames = (step == 4 || draw) ? 4 : 3;
        int pointsPerFrame = (step == 4 || draw) ? 8 : 6;
        int totalPoints = frames * pointsPerFrame;
        Location anchor = eye.clone().add(0, -0.25, 0);

        for (int f = 0; f < frames; f++) {
            final int frame = f;
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                if (!player.isOnline() || player.getWorld() != world) return;
                Location origin = anchor.clone().add(player.getEyeLocation().toVector().subtract(eye.toVector()).multiply(0.55));
                for (int p = 0; p < pointsPerFrame; p++) {
                    int idx = frame * pointsPerFrame + p;
                    double t = (double) idx / Math.max(1, totalPoints - 1);
                    if (reverse) t = 1.0 - t;
                    double angle = Math.toRadians(-spanDeg * 0.5 + spanDeg * t);
                    double sin = Math.sin(angle);
                    double cos = Math.cos(angle);

                    Location outer = origin.clone()
                            .add(planeU.clone().multiply(sin * radius))
                            .add(planeV.clone().multiply(cos * radius * 0.85));
                    Location inner = origin.clone()
                            .add(planeU.clone().multiply(sin * (radius * 0.78)))
                            .add(planeV.clone().multiply(cos * (radius * 0.68)));

                    world.spawnParticle(Particle.DUST, outer, 1, 0, 0, 0, 0, primaryDust);
                    if (p % 2 == 0) {
                        world.spawnParticle(Particle.DUST, inner, 1, 0, 0, 0, 0, secondaryDust);
                    }
                    if (accent != null && p == pointsPerFrame / 2) {
                        world.spawnParticle(accent, outer, 1, 0.08, 0.08, 0.08, 0.02);
                    }
                }
                if (frame == 1 && (step == 4 || draw || hit)) {
                    Location mid = origin.clone().add(forward.clone().multiply(radius * 0.72));
                    world.spawnParticle(Particle.SWEEP_ATTACK, mid, 1, 0, 0, 0, 0);
                }
            }, f);
        }

        // 3D spinning blade afterimage on finisher, draw slash, or dash cut
        if (step == 4 || draw || dash) {
            spawnSlashAfterimage(player, held, forward, tiltRad, draw ? 1.55f : 1.35f, 5);
        }

        // Dash sonic ring
        if (dash) {
            spawnRing(world, eye.clone().add(forward.clone().multiply(0.8)), forward, right, up, 1.15, 14, secondaryDust);
        }

        // Draw slash hilt glint
        if (draw) {
            Location glint = eye.clone().add(right.clone().multiply(-0.45)).add(0, -0.35, 0);
            world.spawnParticle(Particle.END_ROD, glint, 6, 0.12, 0.12, 0.12, 0.04);
            world.playSound(player.getLocation(), Sound.ITEM_TRIDENT_THROW, SoundCategory.PLAYERS, 0.9f, 1.75f);
        }

        player.swingMainHand();
        float pitch = draw ? 1.55f : dash ? 1.45f : (1.15f + step * 0.11f);
        world.playSound(player.getLocation(), hit ? Sound.ENTITY_PLAYER_ATTACK_SWEEP : Sound.ENTITY_PLAYER_ATTACK_NODAMAGE,
                SoundCategory.PLAYERS, 1.0f, pitch);
        if (hit) {
            world.playSound(player.getLocation(), Sound.ENTITY_PLAYER_ATTACK_CRIT, SoundCategory.PLAYERS, 0.55f, 1.35f + step * 0.06f);
        }
        if (blade.isSlimefunMech() || blade.artStyle() == BladeType.ArtStyle.INF_MATRIX) {
            world.playSound(player.getLocation(), Sound.BLOCK_PISTON_EXTEND, SoundCategory.PLAYERS, 0.35f, 1.85f + step * 0.05f);
        }
        if (blade.isInfinityExpansion() || blade.isMonaProjectE()) {
            world.playSound(player.getLocation(), Sound.BLOCK_AMETHYST_CLUSTER_BREAK, SoundCategory.PLAYERS, 0.6f, 1.65f + step * 0.08f);
        }
    }

    /**
     * Plays a Helm-Breaker (兜割り) plunge ground shockwave animation.
     */
    public void playPlungeImpact(Player player, BladeType blade, Location impact) {
        World world = impact.getWorld();
        if (world == null) return;
        Particle.DustOptions primary = new Particle.DustOptions(blade.primaryColor(), 1.3f);
        Particle.DustOptions secondary = new Particle.DustOptions(blade.secondaryColor(), 0.9f);
        Particle accent = accentParticle(blade.artStyle());

        for (int wave = 0; wave < 3; wave++) {
            final double r = 1.2 + wave * 1.1;
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                for (int i = 0; i < 20; i++) {
                    double a = Math.PI * 2.0 * i / 20.0;
                    Location pt = impact.clone().add(Math.cos(a) * r, 0.15, Math.sin(a) * r);
                    world.spawnParticle(Particle.DUST, pt, 1, 0, 0, 0, 0, primary);
                    if (i % 4 == 0) {
                        world.spawnParticle(Particle.DUST, pt.clone().add(0, 0.5, 0), 1, 0, 0, 0, 0, secondary);
                    }
                }
                if (accent != null) {
                    world.spawnParticle(accent, impact.clone().add(0, 0.4, 0), 8, r * 0.5, 0.25, r * 0.5, 0.05);
                }
            }, wave * 2L);
        }
        world.playSound(impact, Sound.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 0.65f, 1.6f);
        world.playSound(impact, Sound.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 1.1f, 0.85f);
    }

    /**
     * Launches a 3D flying ItemDisplay phantom blade (幻影剣) along a trajectory.
     */
    public void playSummonedSword(Player player, BladeType blade, ItemStack held, Location start, Location end, boolean hit) {
        World world = start.getWorld();
        if (world == null) return;
        Vector delta = end.toVector().subtract(start.toVector());
        double dist = Math.max(0.5, delta.length());
        Vector dir = delta.clone().normalize();
        Particle.DustOptions trail = new Particle.DustOptions(blade.primaryColor(), 0.9f);
        Particle accent = accentParticle(blade.artStyle());

        // Spawn 3D flying phantom katana
        ItemDisplay display = spawnTrackedDisplay(start, held, 0.9f, dir);
        int flightTicks = Math.max(3, Math.min(7, (int) Math.round(dist / 4.2)));

        for (int t = 1; t <= flightTicks; t++) {
            final int step = t;
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                double frac = (double) step / flightTicks;
                Location pos = start.clone().add(dir.clone().multiply(dist * frac));
                if (display != null && display.isValid()) {
                    display.teleport(pos);
                }
                world.spawnParticle(Particle.DUST, pos, 2, 0.05, 0.05, 0.05, 0, trail);
                world.spawnParticle(Particle.END_ROD, pos, 1, 0, 0, 0, 0);
                if (step == flightTicks) {
                    if (hit) {
                        world.spawnParticle(Particle.CRIT, end, 10, 0.25, 0.25, 0.25, 0.15);
                        if (accent != null) world.spawnParticle(accent, end, 8, 0.25, 0.25, 0.25, 0.06);
                        world.playSound(end, Sound.ENTITY_PLAYER_ATTACK_CRIT, SoundCategory.PLAYERS, 0.9f, 1.7f);
                    }
                    removeDisplay(display);
                }
            }, t);
        }

        world.playSound(player.getLocation(), Sound.ENTITY_ALLAY_ITEM_THROWN, SoundCategory.PLAYERS, 1.1f, 1.65f);
        if (blade.artStyle() == BladeType.ArtStyle.MECH_RAIL
                || blade.artStyle() == BladeType.ArtStyle.MECH_OVERDRIVE
                || blade.isInfinityExpansion()) {
            world.playSound(player.getLocation(), Sound.ENTITY_WARDEN_SONIC_BOOM, SoundCategory.PLAYERS, 0.45f, 1.9f);
        }
    }

    /**
     * Spawns orbiting 3D phantom blades around the player for a Special Art (奥義) cast.
     */
    public void playSpecialOrbit(Player player, BladeType blade, ItemStack held) {
        World world = player.getWorld();
        int bladeCount = blade.artStyle() == BladeType.ArtStyle.INF_ETERNITY ? 8
                : (blade.artStyle() == BladeType.ArtStyle.MECH_OVERDRIVE
                || blade.artStyle() == BladeType.ArtStyle.PE_RED_MATTER
                || blade.artStyle() == BladeType.ArtStyle.PE_KLEIN_OMEGA
                || blade.isInfinityExpansion()) ? 6 : 4;
        ItemDisplay[] orbiters = new ItemDisplay[bladeCount];
        Location center = player.getLocation().add(0, 1.35, 0);

        for (int i = 0; i < bladeCount; i++) {
            double a = (Math.PI * 2.0 * i) / bladeCount;
            Location spawnLoc = center.clone().add(Math.cos(a) * 1.9, 0.2, Math.sin(a) * 1.9);
            Vector tangent = new Vector(-Math.sin(a), 0.15, Math.cos(a)).normalize();
            orbiters[i] = spawnTrackedDisplay(spawnLoc, held, 1.15f, tangent);
        }

        Particle.DustOptions dust = new Particle.DustOptions(blade.primaryColor(), 1.1f);
        Particle accent = accentParticle(blade.artStyle());

        for (int tick = 1; tick <= 14; tick++) {
            final int frame = tick;
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                if (!player.isOnline() || player.getWorld() != world) {
                    for (ItemDisplay d : orbiters) removeDisplay(d);
                    return;
                }
                Location base = player.getLocation().add(0, 1.35, 0);
                double radius = frame < 11 ? 1.9 + frame * 0.08 : Math.max(0.4, 2.7 - (frame - 10) * 0.6);
                for (int i = 0; i < bladeCount; i++) {
                    ItemDisplay d = orbiters[i];
                    if (d == null || !d.isValid()) continue;
                    double a = (Math.PI * 2.0 * i) / bladeCount + frame * 0.45;
                    Location next = base.clone().add(Math.cos(a) * radius, Math.sin(frame * 0.4 + i) * 0.35, Math.sin(a) * radius);
                    d.teleport(next);
                    if (frame % 2 == 0) {
                        world.spawnParticle(Particle.DUST, next, 1, 0, 0, 0, 0, dust);
                    }
                    if (frame == 14) {
                        if (accent != null) world.spawnParticle(accent, next, 4, 0.2, 0.2, 0.2, 0.05);
                        removeDisplay(d);
                    }
                }
            }, tick);
        }
    }

    /**
     * Renders a 3D dimensional cross-slash lattice (次元斬) on a target during Special Art waves.
     */
    public void playSpecialSlashWave(Location center, BladeType blade, int pass) {
        World world = center.getWorld();
        if (world == null) return;
        boolean finale = pass == 4;
        Color color = finale ? blade.secondaryColor() : blade.primaryColor();
        Particle.DustOptions dust = new Particle.DustOptions(color, finale ? 1.45f : 0.95f);
        Particle accent = accentParticle(blade.artStyle());

        double yaw = Math.toRadians(pass * 42.0);
        double pitch = Math.toRadians((pass % 2 == 0 ? 1 : -1) * 32.0);
        Vector dir = new Vector(
                Math.cos(yaw) * Math.cos(pitch),
                Math.sin(pitch),
                Math.sin(yaw) * Math.cos(pitch)
        ).normalize();

        double halfLen = finale ? 3.1 : 2.3;
        for (double d = -halfLen; d <= halfLen; d += 0.28) {
            world.spawnParticle(Particle.DUST, center.clone().add(dir.clone().multiply(d)), 1, 0, 0, 0, 0, dust);
        }
        if (finale) {
            // Dimensional sphere burst on final wave
            for (int i = 0; i < 16; i++) {
                double a = Math.PI * 2.0 * i / 16.0;
                Location ringPt = center.clone().add(Math.cos(a) * 1.9, Math.sin(a * 2.0) * 0.6, Math.sin(a) * 1.9);
                world.spawnParticle(Particle.DUST, ringPt, 1, 0, 0, 0, 0, dust);
            }
            world.spawnParticle(Particle.SWEEP_ATTACK, center, 2, 0.4, 0.4, 0.4, 0);
        }
        if (accent != null) {
            world.spawnParticle(accent, center, finale ? 10 : 4, 0.55, 0.55, 0.55, 0.05);
        }
        world.playSound(center, finale ? Sound.ENTITY_PLAYER_ATTACK_SWEEP : Sound.ENTITY_PLAYER_ATTACK_CRIT,
                SoundCategory.PLAYERS, finale ? 1.15f : 0.8f, 1.15f + pass * 0.14f);
    }

    /**
     * Plays a crisp 3D parry ring & counter flash for Just Guard (直前防御).
     */
    public void playJustGuard(Player player, BladeType blade) {
        World world = player.getWorld();
        Location eye = player.getEyeLocation();
        Vector forward = eye.getDirection().normalize();
        Vector right = forward.clone().crossProduct(new Vector(0, 1, 0));
        if (right.lengthSquared() < 0.001) right = new Vector(1, 0, 0);
        else right.normalize();
        Vector up = right.clone().crossProduct(forward).normalize();

        Particle.DustOptions ringDust = new Particle.DustOptions(blade.secondaryColor(), 1.25f);
        Location center = eye.clone().add(forward.clone().multiply(0.9)).add(0, -0.2, 0);
        spawnRing(world, center, forward, right, up, 1.25, 18, ringDust);
        world.spawnParticle(Particle.FLASH, center, 1);
        world.spawnParticle(Particle.END_ROD, center, 10, 0.35, 0.35, 0.35, 0.08);
        world.playSound(player.getLocation(), Sound.ITEM_SHIELD_BLOCK, SoundCategory.PLAYERS, 1.2f, 1.85f);
        world.playSound(player.getLocation(), Sound.BLOCK_ANVIL_LAND, SoundCategory.PLAYERS, 0.35f, 2.0f);
    }

    /**
     * Plays subtle metallic deflection sparks for normal Guard.
     */
    public void playGuardSparks(Player player, BladeType blade) {
        Location loc = player.getEyeLocation().add(player.getEyeLocation().getDirection().multiply(0.8)).add(0, -0.25, 0);
        player.getWorld().spawnParticle(Particle.CRIT, loc, 6, 0.2, 0.2, 0.2, 0.12);
        player.getWorld().playSound(player.getLocation(), Sound.ITEM_SHIELD_BLOCK, SoundCategory.PLAYERS, 0.7f, 1.35f);
    }

    /**
     * Launches a piercing horizontal (DRIVE) or towering vertical (VERTICAL_DRIVE) crescent wave.
     */
    public void playDriveWave(Player player, BladeType blade, boolean vertical, java.util.function.Consumer<Location> hitStep) {
        World world = player.getWorld();
        Location start = player.getEyeLocation().add(0, -0.2, 0);
        Vector forward = start.getDirection().normalize();
        Vector right = forward.clone().crossProduct(new Vector(0, 1, 0));
        if (right.lengthSquared() < 0.001) right = new Vector(1, 0, 0);
        else right.normalize();
        Vector up = right.clone().crossProduct(forward).normalize();
        Vector axis = vertical ? up : right;

        Particle.DustOptions primary = new Particle.DustOptions(blade.primaryColor(), 1.35f);
        Particle.DustOptions secondary = new Particle.DustOptions(blade.secondaryColor(), 0.9f);
        Particle accent = accentParticle(blade.artStyle());

        world.playSound(player.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 1.2f, vertical ? 0.9f : 1.35f);
        for (int step = 1; step <= 14; step++) {
            final int s = step;
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                Location center = start.clone().add(forward.clone().multiply(s * 1.25));
                for (int i = -6; i <= 6; i++) {
                    double frac = i / 6.0;
                    double bow = (1.0 - frac * frac) * 0.75;
                    Location pt = center.clone()
                            .add(axis.clone().multiply(frac * (vertical ? 2.4 : 2.6)))
                            .add(forward.clone().multiply(bow));
                    world.spawnParticle(Particle.DUST, pt, 1, 0, 0, 0, 0, primary);
                    if (i % 2 == 0) {
                        world.spawnParticle(Particle.DUST, pt.clone().subtract(forward.clone().multiply(0.35)), 1, 0, 0, 0, 0, secondary);
                    }
                }
                if (accent != null && s % 2 == 0) {
                    world.spawnParticle(accent, center, 4, 0.5, 0.5, 0.5, 0.04);
                }
                hitStep.accept(center);
            }, step);
        }
    }

    /**
     * Deploys 6-8 floating 3D phantom swords orbiting the player (Spiral Swords), slicing nearby foes.
     */
    public void playSpiralSwords(Player player, BladeType blade, ItemStack held, int count, java.util.function.Consumer<Location> sliceTick) {
        World world = player.getWorld();
        ItemDisplay[] swords = new ItemDisplay[count];
        Location origin = player.getLocation().add(0, 1.15, 0);
        for (int i = 0; i < count; i++) {
            double a = (Math.PI * 2.0 * i) / count;
            Vector tangent = new Vector(-Math.sin(a), 0, Math.cos(a)).normalize();
            swords[i] = spawnTrackedDisplay(origin.clone().add(Math.cos(a) * 2.2, 0, Math.sin(a) * 2.2), held, 0.95f, tangent);
        }
        Particle.DustOptions dust = new Particle.DustOptions(blade.primaryColor(), 0.9f);
        world.playSound(player.getLocation(), Sound.BLOCK_ENCHANTMENT_TABLE_USE, SoundCategory.PLAYERS, 1.0f, 1.6f);

        int duration = 60;
        for (int t = 1; t <= duration; t++) {
            final int frame = t;
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                if (!player.isOnline() || player.isDead() || player.getWorld() != world) {
                    for (ItemDisplay d : swords) removeDisplay(d);
                    return;
                }
                Location base = player.getLocation().add(0, 1.15, 0);
                for (int i = 0; i < count; i++) {
                    ItemDisplay d = swords[i];
                    if (d == null || !d.isValid()) continue;
                    double a = (Math.PI * 2.0 * i) / count + frame * 0.28;
                    Location pos = base.clone().add(Math.cos(a) * 2.35, Math.sin(frame * 0.25 + i) * 0.18, Math.sin(a) * 2.35);
                    d.teleport(pos);
                    if (frame % 3 == 0) world.spawnParticle(Particle.DUST, pos, 1, 0, 0, 0, 0, dust);
                    if (frame == duration) removeDisplay(d);
                }
                if (frame % 6 == 0) sliceTick.accept(base);
            }, t);
        }
    }

    /**
     * Surrounds a target with 6-8 inward-pointing 3D phantom swords that converge & impale (Storm Swords).
     */
    public void playStormSwords(Player player, BladeType blade, ItemStack held, LivingEntity target, int count, Runnable onImpale) {
        World world = target.getWorld();
        Location center = target.getLocation().add(0, target.getHeight() * 0.55, 0);
        ItemDisplay[] swords = new ItemDisplay[count];
        Vector[] offsets = new Vector[count];
        for (int i = 0; i < count; i++) {
            double a = (Math.PI * 2.0 * i) / count;
            offsets[i] = new Vector(Math.cos(a) * 3.0, 0.35 + (i % 2) * 0.4, Math.sin(a) * 3.0);
            Location spawnLoc = center.clone().add(offsets[i]);
            Vector inward = center.toVector().subtract(spawnLoc.toVector()).normalize();
            swords[i] = spawnTrackedDisplay(spawnLoc, held, 0.95f, inward);
        }
        Particle.DustOptions dust = new Particle.DustOptions(blade.primaryColor(), 1.0f);
        world.playSound(center, Sound.ENTITY_ALLAY_ITEM_THROWN, SoundCategory.PLAYERS, 1.1f, 1.4f);

        for (int t = 1; t <= 12; t++) {
            final int frame = t;
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                Location curCenter = target.isValid() && !target.isDead()
                        ? target.getLocation().add(0, target.getHeight() * 0.55, 0) : center;
                double radiusScale = frame <= 7 ? 1.0 : Math.max(0.05, 1.0 - (frame - 7) * 0.22);
                for (int i = 0; i < count; i++) {
                    ItemDisplay d = swords[i];
                    if (d == null || !d.isValid()) continue;
                    Location pos = curCenter.clone().add(offsets[i].clone().multiply(radiusScale));
                    d.teleport(pos);
                    if (frame % 2 == 0) world.spawnParticle(Particle.DUST, pos, 1, 0, 0, 0, 0, dust);
                    if (frame == 12) removeDisplay(d);
                }
                if (frame == 10) {
                    world.spawnParticle(Particle.CRIT, curCenter, 16, 0.5, 0.5, 0.5, 0.15);
                    world.playSound(curCenter, Sound.ENTITY_PLAYER_ATTACK_CRIT, SoundCategory.PLAYERS, 1.2f, 1.5f);
                    onImpale.run();
                }
            }, t);
        }
    }

    /**
     * Rains 6-8 vertical 3D phantom swords from the sky onto a target zone (Heavy Rain Swords).
     */
    public void playHeavyRainSwords(Player player, BladeType blade, ItemStack held, Location zone, int count, java.util.function.Consumer<Location> onDropImpact) {
        World world = zone.getWorld();
        if (world == null) return;
        Particle.DustOptions dust = new Particle.DustOptions(blade.primaryColor(), 1.0f);
        Vector down = new Vector(0, -1, 0);
        world.playSound(zone, Sound.ENTITY_ALLAY_ITEM_THROWN, SoundCategory.PLAYERS, 1.1f, 1.75f);

        for (int i = 0; i < count; i++) {
            double a = (Math.PI * 2.0 * i) / count;
            double r = (i == 0) ? 0.0 : (1.1 + (i % 2) * 1.1);
            Location impact = zone.clone().add(Math.cos(a) * r, 0.2, Math.sin(a) * r);
            Location sky = impact.clone().add(0, 7.0, 0);
            final long delay = i * 2L;
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                ItemDisplay d = spawnTrackedDisplay(sky, held, 0.95f, down);
                for (int step = 1; step <= 5; step++) {
                    final int s = step;
                    plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                        Location pos = sky.clone().add(0, -7.0 * (s / 5.0), 0);
                        if (d != null && d.isValid()) d.teleport(pos);
                        world.spawnParticle(Particle.DUST, pos, 1, 0, 0, 0, 0, dust);
                        if (s == 5) {
                            world.spawnParticle(Particle.CRIT, impact, 6, 0.25, 0.2, 0.25, 0.1);
                            world.playSound(impact, Sound.ENTITY_PLAYER_ATTACK_CRIT, SoundCategory.PLAYERS, 0.7f, 1.6f);
                            onDropImpact.accept(impact);
                            removeDisplay(d);
                        }
                    }, step);
                }
            }, delay);
        }
    }

    /**
     * Super SA (超必殺技) — 12 orbiting 3D phantom blades + colossal Judgment Cut End sphere.
     */
    public void playSuperSaOrbit(Player player, BladeType blade, ItemStack held) {
        World world = player.getWorld();
        int count = 12;
        ItemDisplay[] orbiters = new ItemDisplay[count];
        Location center = player.getLocation().add(0, 1.6, 0);
        for (int i = 0; i < count; i++) {
            double a = (Math.PI * 2.0 * i) / count;
            Vector tangent = new Vector(-Math.sin(a), 0.1, Math.cos(a)).normalize();
            orbiters[i] = spawnTrackedDisplay(center.clone().add(Math.cos(a) * 3.0, 0, Math.sin(a) * 3.0), held, 1.4f, tangent);
        }
        Particle.DustOptions dust = new Particle.DustOptions(blade.secondaryColor(), 1.5f);
        world.playSound(player.getLocation(), Sound.ENTITY_WITHER_SPAWN, SoundCategory.PLAYERS, 0.8f, 1.3f);
        world.playSound(player.getLocation(), Sound.ENTITY_WARDEN_SONIC_BOOM, SoundCategory.PLAYERS, 0.65f, 1.6f);

        for (int t = 1; t <= 24; t++) {
            final int frame = t;
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                if (!player.isOnline() || player.getWorld() != world) {
                    for (ItemDisplay d : orbiters) removeDisplay(d);
                    return;
                }
                Location base = player.getLocation().add(0, 1.6, 0);
                double r = frame < 18 ? 3.2 + frame * 0.12 : Math.max(0.5, 5.2 - (frame - 17) * 0.75);
                for (int i = 0; i < count; i++) {
                    ItemDisplay d = orbiters[i];
                    if (d == null || !d.isValid()) continue;
                    double a = (Math.PI * 2.0 * i) / count + frame * 0.55;
                    Location pos = base.clone().add(Math.cos(a) * r, Math.sin(frame * 0.35 + i) * 0.7, Math.sin(a) * r);
                    d.teleport(pos);
                    if (frame % 2 == 0) world.spawnParticle(Particle.DUST, pos, 1, 0, 0, 0, 0, dust);
                    if (frame == 24) removeDisplay(d);
                }
                if (frame == 22) {
                    world.spawnParticle(Particle.FLASH, base, 2);
                    world.playSound(base, Sound.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 0.9f, 1.4f);
                }
            }, t);
        }
    }

    public void clear() {
        for (ItemDisplay display : List.copyOf(activeDisplays)) {
            if (display != null && display.isValid()) display.remove();
        }
        activeDisplays.clear();
    }

    private void spawnSlashAfterimage(Player player, ItemStack held, Vector forward, double tiltRad, float scale, int lifeTicks) {
        Location start = player.getEyeLocation().add(forward.clone().multiply(1.35)).add(0, -0.2, 0);
        ItemDisplay display = spawnTrackedDisplay(start, held, scale, forward);
        if (display == null) return;
        display.setInterpolationDelay(0);
        display.setInterpolationDuration(lifeTicks);
        Quaternionf spin = new Quaternionf()
                .rotateY((float) Math.toRadians(-player.getYaw()))
                .rotateZ((float) (tiltRad + Math.PI * 0.65))
                .rotateX((float) Math.toRadians(75));
        display.setTransformation(new Transformation(
                new Vector3f(0f, 0f, 0f),
                spin,
                new Vector3f(scale, scale, scale),
                new Quaternionf()
        ));
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> removeDisplay(display), lifeTicks + 1L);
    }

    private ItemDisplay spawnTrackedDisplay(Location loc, ItemStack item, float scale, Vector aim) {
        World world = loc.getWorld();
        if (world == null || item == null) return null;
        ItemStack visual = item.clone();
        visual.setAmount(1);
        ItemDisplay display = world.spawn(loc, ItemDisplay.class, entity -> {
            entity.setItemStack(visual);
            entity.setPersistent(false);
            entity.setBillboard(Display.Billboard.FIXED);
            entity.setBrightness(new Display.Brightness(15, 15));
            entity.setViewRange(0.75f);
            float yawRad = (float) Math.atan2(-aim.getX(), aim.getZ());
            float pitchRad = (float) Math.asin(Math.max(-1.0, Math.min(1.0, aim.getY())));
            Quaternionf rot = new Quaternionf()
                    .rotateY(-yawRad)
                    .rotateX(pitchRad + (float) Math.toRadians(90));
            entity.setTransformation(new Transformation(
                    new Vector3f(0f, 0f, 0f),
                    rot,
                    new Vector3f(scale, scale, scale),
                    new Quaternionf()
            ));
        });
        activeDisplays.add(display);
        return display;
    }

    private void removeDisplay(ItemDisplay display) {
        if (display == null) return;
        activeDisplays.remove(display);
        if (display.isValid()) display.remove();
    }

    private void spawnRing(World world, Location center, Vector forward, Vector right, Vector up, double radius, int count, Particle.DustOptions dust) {
        for (int i = 0; i < count; i++) {
            double a = (Math.PI * 2.0 * i) / count;
            Location pt = center.clone()
                    .add(right.clone().multiply(Math.cos(a) * radius))
                    .add(up.clone().multiply(Math.sin(a) * radius));
            world.spawnParticle(Particle.DUST, pt, 1, 0, 0, 0, 0, dust);
        }
    }

    private Particle accentParticle(BladeType.ArtStyle style) {
        return switch (style) {
            case SAKURA -> Particle.CHERRY_LEAVES;
            case FROST -> Particle.SNOWFLAKE;
            case THUNDER, MECH_VIBRO, MECH_PLASMA, MECH_RAIL -> Particle.ELECTRIC_SPARK;
            case FLAME, SOLAR, MECH_THERMAL, PE_RED_MATTER -> Particle.FLAME;
            case GALE -> Particle.CLOUD;
            case VOID, BLOOD, INF_VOID, PE_DARK_MATTER -> Particle.PORTAL;
            case LUNAR, AETHER, MECH_OVERDRIVE, INF_SINGULARITY, INF_ETERNITY, PE_KLEIN_OMEGA -> Particle.END_ROD;
            case PE_ALCHEMICAL -> Particle.ENCHANT;
            case MECH_CHRONO, INF_MATRIX -> Particle.SCULK_CHARGE_POP;
            case CLASSIC -> Particle.CRIT;
        };
    }
}
