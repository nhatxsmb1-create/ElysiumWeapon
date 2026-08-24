package dev.elysium.weapon.skill.custom;

import dev.elysium.weapon.ElysiumWeapon;
import dev.elysium.weapon.weapon.PlayerWeaponState;
import dev.elysium.weapon.weapon.WeaponData;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Arrow;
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

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class HunterBow implements Listener {

    private final ElysiumWeapon plugin;
    private final Map<UUID, Boolean> poisonArrows = new HashMap<>();

    public HunterBow(ElysiumWeapon plugin) {
        this.plugin = plugin;
    }

    private boolean isHoldingBow(Player player) {
        WeaponData weapon = plugin.getWeaponManager().getHeldWeaponData(player);
        return weapon != null && "HUNTER_BOW".equalsIgnoreCase(weapon.getId());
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
        if (!isHoldingHunterBow(player)) return;
        
        Action action = e.getAction();
        WeaponData weapon = plugin.getWeaponManager().getHeldWeaponData(player);
        PlayerWeaponState state = plugin.getWeaponManager().getState(player);

        if (action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) {
            e.setCancelled(true);
            if (!player.isSneaking()) {
                // Skill 1: RAPID_FIRE
                checkAndCast(player, weapon, weapon.getSkill1(), () -> castRapidFire(player, weapon, state));
            } else {
                // Ultimate: ARROW_RAIN
                checkAndCast(player, weapon, weapon.getUltimate(), () -> castArrowRain(player, weapon, state));
            }
        }
        
        if (action == Action.LEFT_CLICK_AIR || action == Action.LEFT_CLICK_BLOCK) {
            if (player.isSneaking()) {
                // Skill 2: POISON_ARROW (Shift + Left Click)
                e.setCancelled(true);
                checkAndCast(player, weapon, weapon.getSkill2(), () -> castPoisonArrow(player, weapon, state));
            }
        }
    }

    // Passive: Marksman (More damage at distance)
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onArrowHit(EntityDamageByEntityEvent e) {
        if (e.getDamager() instanceof Arrow arrow && arrow.getShooter() instanceof Player player) {
            if (isHoldingBow(player) && e.getEntity() instanceof LivingEntity target) {
                double distance = player.getLocation().distance(target.getLocation());
                double bonus = Math.min(0.5, distance * 0.05); // +5% per block, max +50%
                e.setDamage(e.getDamage() * (1.0 + bonus));

                if (arrow.hasMetadata("poison_arrow")) {
                    target.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 100, 1));
                    target.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, target.getLocation().add(0, 1, 0), 10);
                }
            }
        }
    }

    private void castRapidFire(Player player, WeaponData weapon, PlayerWeaponState state) {
        new BukkitRunnable() {
            int count = 0;
            @Override
            public void run() {
                if (count++ >= 3 || !player.isOnline()) { cancel(); return; }
                Arrow arrow = player.launchProjectile(Arrow.class, player.getLocation().getDirection().multiply(2.5));
                arrow.setDamage(weapon.getBaseDamage() * 0.6);
                player.playSound(player.getLocation(), Sound.ENTITY_ARROW_SHOOT, 1f, 1.2f);
            }
        }.runTaskTimer(plugin, 0L, 4L);
    }

    private void castPoisonArrow(Player player, WeaponData weapon, PlayerWeaponState state) {
        Arrow arrow = player.launchProjectile(Arrow.class, player.getLocation().getDirection().multiply(3));
        arrow.setMetadata("poison_arrow", new org.bukkit.metadata.FixedMetadataValue(plugin, true));
        arrow.setDamage(weapon.getBaseDamage());
        player.playSound(player.getLocation(), Sound.ENTITY_SPIDER_DEATH, 1f, 1f);
        
        new BukkitRunnable() {
            @Override
            public void run() {
                if (arrow.isDead() || arrow.isOnGround()) { cancel(); return; }
                arrow.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, arrow.getLocation(), 2, 0, 0, 0, 0);
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private void castArrowRain(Player player, WeaponData weapon, PlayerWeaponState state) {
        Location targetLoc = null;
        for (int i = 1; i <= 20; i++) {
            Location check = player.getEyeLocation().add(player.getLocation().getDirection().multiply(i));
            if (check.getBlock().getType().isSolid()) {
                targetLoc = check;
                break;
            }
            targetLoc = check; // Default to max distance if no solid block
        }

        if (targetLoc == null) return;
        Location rainCenter = targetLoc.clone().add(0, 10, 0);
        player.playSound(player.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_BLAST, 1f, 1f);

        new BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (ticks++ > 40) { cancel(); return; }
                
                Location drop = rainCenter.clone().add((Math.random() - 0.5) * 8, 0, (Math.random() - 0.5) * 8);
                Arrow arrow = rainCenter.getWorld().spawn(drop, Arrow.class);
                arrow.setVelocity(new Vector(0, -1.5, 0));
                arrow.setShooter(player);
                arrow.setDamage(weapon.getBaseDamage() * 0.4);
                arrow.setPickupStatus(Arrow.PickupStatus.DISALLOWED);
                
                if (ticks % 5 == 0) {
                    rainCenter.getWorld().spawnParticle(Particle.CAMPFIRE_COSY_SMOKE, rainCenter.clone().subtract(0, 5, 0), 20, 4, 1, 4, 0);
                }
            }
        }.runTaskTimer(plugin, 0L, 2L);
    }
}