package dev.elysium.weapon.skill.custom;

import dev.elysium.weapon.ElysiumWeapon;
import dev.elysium.weapon.weapon.PlayerWeaponState;
import dev.elysium.weapon.weapon.WeaponData;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class HoaKiem implements Listener {

    private final ElysiumWeapon plugin;

    public HoaKiem(ElysiumWeapon plugin) {
        this.plugin = plugin;
    }

    private boolean isHoldingHoaKiem(Player player) {
        WeaponData weapon = plugin.getWeaponManager().getHeldWeaponData(player);
        return weapon != null && "HOA_KIEM".equalsIgnoreCase(weapon.getId());
    }

        private void checkAndCast(Player player, WeaponData weapon, WeaponData.SkillData skillData, Runnable castAction) {
        if (skillData == null) return;
        PlayerWeaponState state = plugin.getWeaponManager().getState(player);
        if (plugin.getSkillEngine().executeSkill(player, weapon, skillData, state)) {
            castAction.run();
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInteract(PlayerInteractEvent e) {
        if (e.getHand() != EquipmentSlot.HAND) return;
        Player player = e.getPlayer();
        if (!isHoldingHoaKiem(player)) return;
        
        Action action = e.getAction();
        WeaponData weapon = plugin.getWeaponManager().getHeldWeaponData(player);
        PlayerWeaponState state = plugin.getWeaponManager().getState(player);

        if (action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) {
            e.setCancelled(true);
            if (!player.isSneaking()) {
                // Skill 1: BLADE_DASH
                checkAndCast(player, weapon, weapon.getSkill1(), () -> castBladeDash(player, weapon, state));
            } else {
                // Ultimate: SAKURA_BLOOM
                checkAndCast(player, weapon, weapon.getUltimate(), () -> castSakuraBloom(player, weapon, state));
            }
        }
        
        if (action == Action.LEFT_CLICK_AIR || action == Action.LEFT_CLICK_BLOCK) {
            if (player.isSneaking()) {
                // Skill 2: SPIN_SLASH (Shift + Left Click)
                e.setCancelled(true);
                checkAndCast(player, weapon, weapon.getSkill2(), () -> castSpinSlash(player, weapon, state));
            }
        }
    }

    // Passive: Momentum (+5% damage on kill)
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onKill(EntityDamageByEntityEvent e) {
        if (e.getDamager() instanceof Player player && isHoldingHoaKiem(player)) {
            if (e.getEntity() instanceof LivingEntity target && target.getHealth() - e.getFinalDamage() <= 0) {
                PlayerWeaponState state = plugin.getWeaponManager().getState(player);
                state.addPassiveStack("MOMENTUM", 3, 100);
            }
        }
    }
    
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onAttack(EntityDamageByEntityEvent e) {
        if (e.getDamager() instanceof Player player && isHoldingHoaKiem(player)) {
            PlayerWeaponState state = plugin.getWeaponManager().getState(player);
            int stacks = state.getPassiveStack("MOMENTUM");
            if (stacks > 0) {
                e.setDamage(e.getDamage() * (1.0 + (0.05 * stacks)));
            }
        }
    }

    private void castBladeDash(Player player, WeaponData weapon, PlayerWeaponState state) {
        Vector dir = player.getLocation().getDirection().normalize();
        player.setVelocity(dir.multiply(1.8).setY(0.1));
        try { org.bukkit.Bukkit.getServer().getPluginManager().callEvent(new dev.elysium.core.event.ElysiumDashEvent(player, "HOA_KIEM", "BLADE_DASH")); } catch (Exception ignored) {}
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1f, 1f);
        
        Set<UUID> hitTargets = new HashSet<>();

        new BukkitRunnable() {
            int ticks = 0;
            @Override public void run() {
                if (ticks++ >= 5) { cancel(); return; }
                player.getWorld().spawnParticle(Particle.CRIT, player.getLocation().add(0, 1, 0), 5, 0.2, 0.2, 0.2, 0);
                for (Entity e : player.getNearbyEntities(2.5, 2.5, 2.5)) {
                    if (e instanceof LivingEntity target && target != player && !hitTargets.contains(target.getUniqueId())) {
                        if (!plugin.getSkillEngine().isValidTarget(player, target)) continue;
                        hitTargets.add(target.getUniqueId());
                        plugin.getSkillEngine().dealDamageIgnoreArmor(player, target, weapon.getBaseDamage() * 1.6);
                    }
                }
            }
        }.runTaskTimer(plugin, 1L, 1L);
    }

    private void castSpinSlash(Player player, WeaponData weapon, PlayerWeaponState state) {
        Location loc = player.getLocation();
        loc.getWorld().spawnParticle(Particle.SWEEP_ATTACK, loc.add(0, 1, 0), 10, 3, 0.2, 3, 0);
        player.playSound(loc, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1f, 0.5f);

        for (Entity e : player.getNearbyEntities(4, 4, 4)) {
            if (e instanceof LivingEntity target && target != player) {
                if (!plugin.getSkillEngine().isValidTarget(player, target)) continue;
                plugin.getSkillEngine().dealDamageIgnoreArmor(player, target, weapon.getBaseDamage() * 1.3);
            }
        }
    }

    private void castSakuraBloom(Player player, WeaponData weapon, PlayerWeaponState state) {
        Location loc = player.getLocation();
        player.playSound(loc, Sound.ENTITY_ILLUSIONER_CAST_SPELL, 1f, 1f);
        
        new BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (ticks++ > 40 || !player.isOnline()) { cancel(); return; }
                
                double radius = ticks * 0.2;
                for (int i = 0; i < 360; i += 30) {
                    double angle = Math.toRadians(i);
                    double x = loc.getX() + radius * Math.cos(angle);
                    double z = loc.getZ() + radius * Math.sin(angle);
                    loc.getWorld().spawnParticle(Particle.CHERRY_LEAVES, x, loc.getY() + 0.2, z, 1, 0, 0, 0, 0);
                }
                
                if (ticks % 10 == 0) {
                    for (Entity e : loc.getWorld().getNearbyEntities(loc, radius, 2, radius)) {
                        if (e instanceof LivingEntity target && target != player) {
                            if (!plugin.getSkillEngine().isValidTarget(player, target)) continue;
                            plugin.getSkillEngine().dealDamageIgnoreArmor(player, target, weapon.getBaseDamage() * 0.5);
                        }
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }
}