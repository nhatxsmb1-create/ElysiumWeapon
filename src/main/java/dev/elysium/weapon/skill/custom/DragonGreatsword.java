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

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DragonGreatsword implements Listener {

    private final ElysiumWeapon plugin;
    private final Map<UUID, Integer> rageStacks = new HashMap<>();

    public DragonGreatsword(ElysiumWeapon plugin) {
        this.plugin = plugin;
    }

    private boolean isHoldingGreatsword(Player player) {
        WeaponData weapon = plugin.getWeaponManager().getHeldWeaponData(player);
        return weapon != null && "DRAGON_GREATSWORD".equalsIgnoreCase(weapon.getId());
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
        if (!isHoldingGreatsword(player)) return;
        
        Action action = e.getAction();
        WeaponData weapon = plugin.getWeaponManager().getHeldWeaponData(player);
        PlayerWeaponState state = plugin.getWeaponManager().getState(player);

        if (action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) {
            e.setCancelled(true);
            if (!player.isSneaking()) {
                // Skill 1: LEAP_SMASH
                checkAndCast(player, weapon, weapon.getSkill1(), () -> castLeapSmash(player, weapon, state));
            } else {
                // Ultimate: DRAGON_EXECUTION
                checkAndCast(player, weapon, weapon.getUltimate(), () -> castExecution(player, weapon, state));
            }
        }
        
        if (action == Action.LEFT_CLICK_AIR || action == Action.LEFT_CLICK_BLOCK) {
            if (player.isSneaking()) {
                // Skill 2: WHIRLWIND (Shift + Left Click)
                e.setCancelled(true);
                checkAndCast(player, weapon, weapon.getSkill2(), () -> castWhirlwind(player, weapon, state));
            }
        }
    }

    // Passive: Damage taken -> Rage Stacks
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamageTaken(EntityDamageByEntityEvent e) {
        if (e.getEntity() instanceof Player player) {
            if (isHoldingGreatsword(player)) {
                int current = rageStacks.getOrDefault(player.getUniqueId(), 0);
                if (current < 10) {
                    rageStacks.put(player.getUniqueId(), current + 1);
                    player.getWorld().spawnParticle(Particle.LAVA, player.getLocation().add(0, 1, 0), 3, 0.3, 0.3, 0.3, 0);
                }
            }
        }
    }

    // Passive: Cleave & Consume Rage
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onAttack(EntityDamageByEntityEvent e) {
        if (e.getDamager() instanceof Player player) {
            if (isHoldingGreatsword(player)) {
                if (plugin.getWeaponManager().getState(player).isSkillDamage()) return;
                WeaponData weapon = plugin.getWeaponManager().getHeldWeaponData(player);
                double baseDamage = e.getDamage();
                
                // Consume Rage
                int stacks = rageStacks.getOrDefault(player.getUniqueId(), 0);
                if (stacks > 0) {
                    baseDamage += baseDamage * (0.05 * stacks);
                    rageStacks.put(player.getUniqueId(), 0);
                    player.getWorld().spawnParticle(Particle.FLAME, player.getLocation().add(0, 1, 0), 10, 0.5, 0.5, 0.5, 0.1);
                }
                e.setDamage(baseDamage);

                // Cleave 50%
                double cleaveDamage = baseDamage * 0.5;
                for (Entity nearby : e.getEntity().getNearbyEntities(3, 3, 3)) {
                    if (nearby instanceof LivingEntity target && target != player && target != e.getEntity()) {
                        if (!plugin.getSkillEngine().isValidTarget(player, target)) continue;
                        plugin.getSkillEngine().dealDamageIgnoreArmor(player, target, cleaveDamage);
                        target.getWorld().spawnParticle(Particle.SWEEP_ATTACK, target.getLocation().add(0, 1, 0), 1);
                    }
                }
            }
        }
    }

    private void castLeapSmash(Player player, WeaponData weapon, PlayerWeaponState state) {
        Vector dir = player.getLocation().getDirection().setY(0.6).normalize().multiply(1.5);
        player.setVelocity(dir);
        player.playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_FLAP, 1f, 1f);

        new BukkitRunnable() {
            @Override
            public void run() {
                if (player.isOnGround()) {
                    Location loc = player.getLocation();
                    loc.getWorld().spawnParticle(Particle.EXPLOSION, loc, 1);
                    loc.getWorld().playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 1f, 1f);

                    double dmg = weapon.getBaseDamage() * 1.8;
                    for (Entity e : player.getNearbyEntities(4, 4, 4)) {
                        if (e instanceof LivingEntity target && target != player) {
                            target.setVelocity(new Vector(0, 0.8, 0)); // HĂ¡ÂºÂ¥t tung
                            plugin.getSkillEngine().dealDamageIgnoreArmor(player, target, dmg);
                        }
                    }
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 10L, 1L);
    }

    private void castWhirlwind(Player player, WeaponData weapon, PlayerWeaponState state) {
        player.playSound(player.getLocation(), Sound.ITEM_TRIDENT_RIPTIDE_1, 1f, 1f);
        new BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (ticks++ >= 60 || !player.isOnline()) { // 3 seconds
                    cancel();
                    return;
                }
                Location loc = player.getLocation();
                loc.getWorld().spawnParticle(Particle.SWEEP_ATTACK, loc.add(0, 1, 0), 3, 1.5, 0.2, 1.5, 0);
                if (ticks % 10 == 0) { // MĂ¡Â»â€”i 0.5s gÄ‚Â¢y dame
                    loc.getWorld().playSound(loc, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1f, 0.5f);
                    double dmg = weapon.getBaseDamage() * 0.8;
                    for (Entity e : player.getNearbyEntities(3, 3, 3)) {
                        if (e instanceof LivingEntity target && target != player) {
                            if (!plugin.getSkillEngine().isValidTarget(player, target)) continue;
                            plugin.getSkillEngine().dealDamageIgnoreArmor(player, target, dmg);
                        }
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private void castExecution(Player player, WeaponData weapon, PlayerWeaponState state) {
        Location loc = player.getLocation();
        Vector dir = loc.getDirection().setY(0).normalize();
        Location hitLoc = loc.add(dir.multiply(3));
        
        hitLoc.getWorld().strikeLightningEffect(hitLoc);
        hitLoc.getWorld().spawnParticle(Particle.FLASH, hitLoc, 5);
        
        double dmg = weapon.getBaseDamage() * 4.0;
        for (Entity e : hitLoc.getWorld().getNearbyEntities(hitLoc, 3, 3, 3)) {
            if (e instanceof LivingEntity target && target != player) {
                if (!plugin.getSkillEngine().isValidTarget(player, target)) continue;
                if (target.getMaxHealth() > 0 && (target.getHealth() / target.getMaxHealth()) <= 0.3) {
                    // KĂ¡ÂºÂ¿t liĂ¡Â»â€¦u
                    target.getWorld().spawnParticle(Particle.SOUL, target.getLocation().add(0, 1, 0), 20, 0.5, 1, 0.5, 0.1);
                    target.getWorld().playSound(target.getLocation(), Sound.ENTITY_WITHER_DEATH, 1f, 1f);
                    target.setHealth(0);
                } else {
                    plugin.getSkillEngine().dealDamageIgnoreArmor(player, target, dmg);
                }
            }
        }
    }
}