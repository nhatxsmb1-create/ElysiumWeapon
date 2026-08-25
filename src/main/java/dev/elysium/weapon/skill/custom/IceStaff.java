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
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class IceStaff implements Listener {

    private final ElysiumWeapon plugin;

    public IceStaff(ElysiumWeapon plugin) {
        this.plugin = plugin;
    }

    private boolean isHoldingIceStaff(Player player) {
        WeaponData weapon = plugin.getWeaponManager().getHeldWeaponData(player);
        return weapon != null && "ICE_STAFF".equalsIgnoreCase(weapon.getId());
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
        if (!isHoldingIceStaff(player)) return;
        
        Action action = e.getAction();
        WeaponData weapon = plugin.getWeaponManager().getHeldWeaponData(player);
        PlayerWeaponState state = plugin.getWeaponManager().getState(player);

        if (action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) {
            e.setCancelled(true);
            if (!player.isSneaking()) {
                // Skill 1: ICE_SHARD
                checkAndCast(player, weapon, weapon.getSkill1(), () -> castIceShard(player, weapon, state));
            } else {
                // Ultimate: ABSOLUTE_ZERO
                checkAndCast(player, weapon, weapon.getUltimate(), () -> castAbsoluteZero(player, weapon, state));
            }
        }
        
        if (action == Action.LEFT_CLICK_AIR || action == Action.LEFT_CLICK_BLOCK) {
            if (player.isSneaking()) {
                // Skill 2: BLIZZARD (Shift + Left Click)
                e.setCancelled(true);
                checkAndCast(player, weapon, weapon.getSkill2(), () -> castBlizzard(player, weapon, state));
            }
        }
    }

    // Passive: Frostbite
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onAttack(EntityDamageByEntityEvent e) {
        if (e.getDamager() instanceof Player player) {
            if (isHoldingIceStaff(player) && e.getEntity() instanceof LivingEntity target) {
                target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 40, 0, false, true, true));
                target.getWorld().spawnParticle(Particle.SNOWFLAKE, target.getLocation().add(0, 1, 0), 5, 0.3, 0.3, 0.3, 0.05);
            }
        }
    }

    private void castIceShard(Player player, WeaponData weapon, PlayerWeaponState state) {
        Location loc = player.getEyeLocation();
        Vector dir = loc.getDirection().normalize();
        player.playSound(loc, Sound.BLOCK_GLASS_BREAK, 1f, 1f);

        new BukkitRunnable() {
            int ticks = 0;
            Location current = loc.clone();
            @Override
            public void run() {
                if (ticks++ > 30) { cancel(); return; }
                current.add(dir.multiply(1.5));
                current.getWorld().spawnParticle(Particle.SNOWFLAKE, current, 3, 0.1, 0.1, 0.1, 0);
                
                for (Entity e : current.getWorld().getNearbyEntities(current, 1, 1, 1)) {
                    if (e instanceof LivingEntity target && target != player) {
                        if (!plugin.getSkillEngine().isValidTarget(player, target)) continue;
                        plugin.getSkillEngine().dealDamageIgnoreArmor(player, target, weapon.getBaseDamage() * 1.2);
                        target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 40, 0));
                        cancel();
                        return;
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private void castBlizzard(Player player, WeaponData weapon, PlayerWeaponState state) {
        Location center = player.getLocation();
        center.getWorld().playSound(center, Sound.WEATHER_RAIN, 1f, 1f);
        
        new BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (ticks++ > 60 || !player.isOnline()) { cancel(); return; }
                
                center.getWorld().spawnParticle(Particle.SNOWFLAKE, center.clone().add(0, 2, 0), 30, 4, 1, 4, 0.05);
                
                if (ticks % 10 == 0) {
                    for (Entity e : center.getWorld().getNearbyEntities(center, 4, 4, 4)) {
                        if (e instanceof LivingEntity target && target != player) {
                            if (!plugin.getSkillEngine().isValidTarget(player, target)) continue;
                            plugin.getSkillEngine().dealDamageIgnoreArmor(player, target, weapon.getBaseDamage() * 0.5);
                            target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 20, 1));
                        }
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private void castAbsoluteZero(Player player, WeaponData weapon, PlayerWeaponState state) {
        Location loc = player.getLocation();
        loc.getWorld().playSound(loc, Sound.ENTITY_PLAYER_HURT_FREEZE, 1f, 0.5f);
        loc.getWorld().spawnParticle(Particle.FIREWORK, loc.add(0, 1, 0), 100, 5, 2, 5, 0.2);

        for (Entity e : loc.getWorld().getNearbyEntities(loc, 6, 6, 6)) {
            if (e instanceof LivingEntity target && target != player) {
                if (!plugin.getSkillEngine().isValidTarget(player, target)) continue;
                plugin.getSkillEngine().dealDamageIgnoreArmor(player, target, weapon.getBaseDamage() * 2.5);
                target.setFreezeTicks(100);
                target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 60, 4));
                target.getWorld().spawnParticle(Particle.BLOCK, target.getLocation().add(0, 1, 0), 30, 0.5, 1, 0.5, org.bukkit.Material.ICE.createBlockData());
            }
        }
    }
}