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

public class Katana implements Listener {

    private final ElysiumWeapon plugin;

    public Katana(ElysiumWeapon plugin) {
        this.plugin = plugin;
    }

    private boolean isHoldingKatana(Player player) {
        WeaponData weapon = plugin.getWeaponManager().getHeldWeaponData(player);
        return weapon != null && "KATANA".equalsIgnoreCase(weapon.getId());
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
        if (!isHoldingKatana(player)) return;
        
        Action action = e.getAction();
        WeaponData weapon = plugin.getWeaponManager().getHeldWeaponData(player);
        PlayerWeaponState state = plugin.getWeaponManager().getState(player);

        if (action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) {
            e.setCancelled(true);
            if (!player.isSneaking()) {
                checkAndCast(player, weapon, weapon.getSkill1(), () -> castPhantomKunai(player, weapon, state));
            } else {
                checkAndCast(player, weapon, weapon.getSkill2(), () -> castOmnislash(player, weapon, state));
            }
        }
        
        if (action == Action.LEFT_CLICK_AIR || action == Action.LEFT_CLICK_BLOCK) {
            if (player.isSneaking()) {
                e.setCancelled(true);
                checkAndCast(player, weapon, weapon.getUltimate(), () -> castMoonSlash(player, weapon, state));
            }
        }
    }

    // Passive: 15% bonus damage on backstab
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onAttack(EntityDamageByEntityEvent e) {
        if (e.getDamager() instanceof Player player) {
            if (isHoldingKatana(player) && e.getEntity() instanceof LivingEntity target) {
                Vector attackerDir = player.getLocation().getDirection().setY(0).normalize();
                Vector targetDir = target.getLocation().getDirection().setY(0).normalize();
                
                // Dot product > 0 means pointing roughly same direction -> Backstab
                if (attackerDir.dot(targetDir) > 0.5) {
                    e.setDamage(e.getDamage() * 1.15);
                    target.getWorld().spawnParticle(Particle.CRIT, target.getLocation().add(0, 1, 0), 10);
                }
            }
        }
    }

    private void castPhantomKunai(Player player, WeaponData weapon, PlayerWeaponState state) {
        Location loc = player.getEyeLocation();
        Vector dir = loc.getDirection().normalize();
        player.playSound(loc, Sound.ENTITY_SNOWBALL_THROW, 1f, 1f);

        new BukkitRunnable() {
            int ticks = 0;
            Location current = loc.clone();
            @Override
            public void run() {
                if (ticks++ > 30) { cancel(); return; }
                current.add(dir.multiply(1.5));
                current.getWorld().spawnParticle(Particle.SQUID_INK, current, 2, 0.1, 0.1, 0.1, 0);
                
                for (Entity e : current.getWorld().getNearbyEntities(current, 1, 1, 1)) {
                    if (e instanceof LivingEntity target && target != player) {
                        plugin.getSkillEngine().dealDamageIgnoreArmor(player, target, weapon.getBaseDamage() * 1.5);
                        
                        // Teleport behind target
                        Location behind = target.getLocation().subtract(target.getLocation().getDirection().multiply(1.5));
                        behind.setDirection(target.getLocation().getDirection()); // face same way
                        player.teleport(behind);
                        player.playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 1f);
                        try { org.bukkit.Bukkit.getServer().getPluginManager().callEvent(new dev.elysium.core.event.ElysiumDashEvent(player, "KATANA", "PHANTOM_KUNAI")); } catch (Exception ignored) {}
                        
                        cancel();
                        return;
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private void castOmnislash(Player player, WeaponData weapon, PlayerWeaponState state) {
        player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 40, 0, false, false));
        player.playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 1f);
        
        new BukkitRunnable() {
            int strikes = 0;
            @Override
            public void run() {
                if (strikes++ >= 5 || !player.isOnline()) { cancel(); return; }
                
                LivingEntity target = null;
                for (Entity e : player.getNearbyEntities(6, 6, 6)) {
                    if (e instanceof LivingEntity le && le != player) {
                        target = le;
                        break;
                    }
                }
                
                if (target != null) {
                    Location tpLoc = target.getLocation().add((Math.random()-0.5)*2, 0, (Math.random()-0.5)*2);
                    tpLoc.setDirection(target.getLocation().toVector().subtract(tpLoc.toVector()));
                    player.teleport(tpLoc);
                    try { org.bukkit.Bukkit.getServer().getPluginManager().callEvent(new dev.elysium.core.event.ElysiumDashEvent(player, "KATANA", "OMNISLASH_STRIKE")); } catch (Exception ignored) {}
                    
                    plugin.getSkillEngine().dealDamageIgnoreArmor(player, target, weapon.getBaseDamage() * 1.2);
                    player.getWorld().spawnParticle(Particle.SWEEP_ATTACK, target.getLocation().add(0, 1, 0), 1);
                    player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1f, 1f);
                }
            }
        }.runTaskTimer(plugin, 5L, 5L);
    }

    private void castMoonSlash(Player player, WeaponData weapon, PlayerWeaponState state) {
        Location loc = player.getEyeLocation();
        Vector dir = loc.getDirection().normalize();
        player.playSound(loc, Sound.ENTITY_WARDEN_SONIC_BOOM, 1f, 1f);

        new BukkitRunnable() {
            int distance = 0;
            Location current = loc.clone();
            @Override
            public void run() {
                if (distance++ > 15) { cancel(); return; }
                current.add(dir.multiply(1.0));
                
                // Draw arc
                Vector right = dir.clone().crossProduct(new Vector(0, 1, 0)).normalize();
                for (double i = -1.5; i <= 1.5; i += 0.5) {
                    Location pLoc = current.clone().add(right.clone().multiply(i));
                    pLoc.getWorld().spawnParticle(Particle.SONIC_BOOM, pLoc, 1, 0, 0, 0, 0);
                }
                
                for (Entity e : current.getWorld().getNearbyEntities(current, 2, 2, 2)) {
                    if (e instanceof LivingEntity target && target != player) {
                        plugin.getSkillEngine().dealDamageIgnoreArmor(player, target, weapon.getBaseDamage() * 5.0);
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }
}