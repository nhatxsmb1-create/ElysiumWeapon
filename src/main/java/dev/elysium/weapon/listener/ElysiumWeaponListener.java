package dev.elysium.weapon.listener;

import dev.elysium.weapon.ElysiumWeapon;
import dev.elysium.weapon.weapon.PlayerWeaponState;
import dev.elysium.weapon.weapon.WeaponData;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

public class ElysiumWeaponListener implements Listener {

    private final ElysiumWeapon plugin;

    public ElysiumWeaponListener(ElysiumWeapon plugin) { 
        this.plugin = plugin; 
    }

    // ── Click Detection (Dùng Chiêu) ──────────────────────────────────────────

    @EventHandler(priority = EventPriority.HIGH)
    public void onInteract(PlayerInteractEvent e) {
        if (e.getHand() != EquipmentSlot.HAND) return;
        Player player = e.getPlayer();
        WeaponData weapon = plugin.getWeaponManager().getHeldWeaponData(player);
        if (weapon == null) return;

        // Bỏ qua Florentino (Để FlorentinoListener xử lý)
        if ("FLORENTINO_SWORD".equalsIgnoreCase(weapon.getId())) return;

        PlayerWeaponState state = plugin.getWeaponManager().getState(player);
        boolean shift  = player.isSneaking();
        Action action  = e.getAction();

        boolean rightClick = action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK;
        boolean leftClick  = action == Action.LEFT_CLICK_AIR  || action == Action.LEFT_CLICK_BLOCK;

        // Vũ khí thường
        if (rightClick && !shift) {
            e.setCancelled(true);
            if (weapon.getSkill1() != null) {
                plugin.getSkillEngine().executeSkill(player, weapon, weapon.getSkill1(), state);
            }
        } else if (rightClick && shift) {
            e.setCancelled(true);
            if (weapon.getSkill2() != null) {
                plugin.getSkillEngine().executeSkill(player, weapon, weapon.getSkill2(), state);
            }
        } else if (leftClick && shift) {
            e.setCancelled(true);
            if (weapon.getUltimate() != null) {
                plugin.getSkillEngine().executeSkill(player, weapon, weapon.getUltimate(), state);
            }
        }
    }

    // ── Attack & Combo Detection ──────────────────────────────────────────────

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onAttack(EntityDamageByEntityEvent e) {
        if (!(e.getDamager() instanceof Player player)) return;
        if (!(e.getEntity() instanceof LivingEntity target)) return;

        WeaponData weapon = plugin.getWeaponManager().getHeldWeaponData(player);
        if (weapon == null) return;

        // Bỏ qua Florentino (Để FlorentinoListener xử lý)
        if ("FLORENTINO_SWORD".equalsIgnoreCase(weapon.getId())) return;

        PlayerWeaponState state = plugin.getWeaponManager().getState(player);
        if (state.isSkillDamage()) return;

        // Thiết lập dame căn bản & tính toán Nội tại
        double baseDmg = weapon.getBaseDamage();
        if (!plugin.getWeaponManager().checkAffinity(player, weapon)) {
            baseDmg *= 0.5; // Phạt 50% sát thương nếu trái hệ
        }
        e.setDamage(baseDmg);

        handlePassive(player, weapon, target, e);

        // Xử lý hệ thống Combo Đòn đánh
        if (weapon.getCombo() == null) return;
        int clicks = state.registerClick(weapon.getCombo().getWindowMs());

        if (clicks >= weapon.getCombo().getTriggerClicks() && !state.isComboActive()) {
            state.setComboActive(true);
            e.setCancelled(true);
            plugin.getSkillEngine().executeCombo(player, weapon, weapon.getCombo(), state, target);
        }
    }

    // ── Passive Handling ──────────────────────────────────────────────────────

    private void handlePassive(Player player, WeaponData weapon,
                                LivingEntity target,
                                EntityDamageByEntityEvent event) {
        if (weapon.getPassive() == null) return;

        PlayerWeaponState state = plugin.getWeaponManager().getState(player);
        WeaponData.PassiveData passive = weapon.getPassive();

        switch (passive.getId()) {
            case "MOMENTUM" -> {
                int stacks = state.getPassiveStack("MOMENTUM");
                double perStack = passive.getDouble("damage-per-stack", 0.05);
                if (stacks > 0) {
                    event.setDamage(event.getDamage() * (1.0 + (stacks * perStack)));
                }
            }
            case "HEAVY_BLOW" -> {
                int chargeCount = passive.getInt("charge-count", 4);
                int hitCount    = state.incrementHitCount();
                if (hitCount >= chargeCount) {
                    state.resetHitCount();
                    int stunDuration = passive.getInt("stun-duration", 30);
                    target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, stunDuration, 10));
                    player.sendActionBar(color("&6&l⚡ Heavy Blow!"));
                }
            }
            case "FROSTBITE" -> {
                double chillChance = passive.getDouble("chill-chance", 0.20);
                if (Math.random() < chillChance) {
                    int freezeStacks = state.addPassiveStack("FROSTBITE", 3, 100);
                    target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 20, 0));
                    if (freezeStacks >= 3) {
                        state.clearPassiveStack("FROSTBITE");
                        int freezeDuration = passive.getInt("freeze-duration", 40);
                        target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, freezeDuration, 10));
                        player.sendActionBar(color("&b❄ Freeze!"));
                    }
                }
            }
            case "EAGLE_EYE" -> {
                if (player.getVelocity().lengthSquared() < 0.01) {
                    double bonus = passive.getDouble("damage-bonus", 0.40);
                    event.setDamage(event.getDamage() * (1.0 + bonus));
                    player.sendActionBar(color("&a🎯 Eagle Eye! +" + (int)(bonus * 100) + "% Dame"));
                }
            }
            case "LETHAL_TEMPO" -> {
                double backstabMult = passive.getDouble("backstab-multiplier", 1.5);
                Vector pDir = player.getLocation().getDirection();
                Vector eDir = target.getLocation().getDirection();
                double angle = Math.toDegrees(pDir.angle(eDir));
                
                if (angle < 60) {
                    event.setDamage(event.getDamage() * backstabMult);
                    player.sendActionBar(color("&5🗡 Backstab! +" + (int)((backstabMult - 1.0) * 100) + "% Dame"));
                }
            }
        }
    }

    // ── Cộng EXP Vũ Khí khi giết Quái / Người chơi ────────────────────────────
    
    @EventHandler
    public void onEntityDeath(org.bukkit.event.entity.EntityDeathEvent e) {
        if (e.getEntity().getKiller() != null) {
            Player killer = e.getEntity().getKiller();
            String weaponId = plugin.getWeaponManager().getHeldWeaponId(killer);
            if (weaponId != null) {
                if (!plugin.getWeaponManager().checkAffinity(killer, plugin.getWeaponManager().getWeaponData(weaponId))) {
                    return; // Trái hệ -> Không nhận EXP
                }

                // Người chơi: 50 EXP, Quái thú: 10 EXP
                long exp = (e.getEntity() instanceof Player) ? 50 : 10;
                dev.elysium.weapon.mastery.WeaponMastery.ExpSource source = 
                    (e.getEntity() instanceof Player) ? 
                    dev.elysium.weapon.mastery.WeaponMastery.ExpSource.PVP : 
                    dev.elysium.weapon.mastery.WeaponMastery.ExpSource.DUNGEON;
                
                plugin.getWeaponMastery().addExp(killer, weaponId, exp, source);
            }
        }
    }

    // ── Weapon Switch & Auto-Update ───────────────────────────────────────────

    @EventHandler
    public void onJoin(org.bukkit.event.player.PlayerJoinEvent e) {
        Player player = e.getPlayer();
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline()) return;
            
            // Cập nhật tất cả vũ khí Elysium trong túi đồ người chơi
            org.bukkit.inventory.Inventory inv = player.getInventory();
            for (int i = 0; i < inv.getSize(); i++) {
                org.bukkit.inventory.ItemStack item = inv.getItem(i);
                if (item == null || !item.hasItemMeta()) continue;
                
                var pdc = item.getItemMeta().getPersistentDataContainer();
                var key = new org.bukkit.NamespacedKey(plugin, dev.elysium.weapon.weapon.WeaponManager.WEAPON_ID_KEY);
                if (pdc.has(key)) {
                    String id = pdc.get(key, org.bukkit.persistence.PersistentDataType.STRING);
                    org.bukkit.inventory.ItemStack updated = plugin.getWeaponManager().createWeaponItemForPlayer(id, player);
                    if (updated != null) {
                        inv.setItem(i, updated);
                    }
                }
            }
            
            // Thiết lập vũ khí đang cầm hiện tại
            String currentId = plugin.getWeaponManager().getHeldWeaponId(player);
            if (currentId != null) {
                plugin.getWeaponManager().getState(player).setCurrentWeapon(currentId);
            }
        }, 20L); // Trễ 1s để chắc chắn load xong data
    }

    @EventHandler
    public void onWeaponSwitch(PlayerItemHeldEvent e) {
        Player player = e.getPlayer();

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline()) return;
            
            String newWeaponId = plugin.getWeaponManager().getHeldWeaponId(player);
            PlayerWeaponState state = plugin.getWeaponManager().getState(player);
            
            state.setCurrentWeapon(newWeaponId);
            state.resetCombo();

            if (newWeaponId != null) {
                plugin.getWeaponMastery().refreshWeaponLore(player, newWeaponId);
            }
        }, 1L);
    }

    @EventHandler
    public void onProjectileHit(org.bukkit.event.entity.ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof org.bukkit.entity.Snowball kunai)) return;
        
        org.bukkit.persistence.PersistentDataContainer pdc = kunai.getPersistentDataContainer();
        org.bukkit.NamespacedKey key = new org.bukkit.NamespacedKey(plugin, "phantom_kunai");
        if (!pdc.has(key, org.bukkit.persistence.PersistentDataType.DOUBLE)) return;
        
        if (!(kunai.getShooter() instanceof Player player)) return;
        if (!(event.getHitEntity() instanceof LivingEntity target)) return;
        if (target.equals(player)) return;

        double damage = pdc.get(key, org.bukkit.persistence.PersistentDataType.DOUBLE);
        
        // Teleport behind target
        org.bukkit.Location behind = target.getLocation().add(target.getLocation().getDirection().normalize().multiply(-1.2));
        behind.setY(target.getLocation().getY());
        player.teleport(behind);
        
        // Deal damage
        plugin.getSkillEngine().dealDamageIgnoreArmor(player, target, damage);
        
        // Particles & Sound
        player.getWorld().spawnParticle(org.bukkit.Particle.SQUID_INK, target.getLocation().add(0, 1, 0), 10, 0.5, 0.5, 0.5, 0);
        player.playSound(player.getLocation(), org.bukkit.Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 1f);
    }

    // ── Utils ─────────────────────────────────────────────────────────────────

    private double getAngleBehind(Player attacker, LivingEntity target) {
        Vector toAttacker = attacker.getLocation().subtract(target.getLocation()).toVector().normalize();
        Vector targetDir  = target.getLocation().getDirection().normalize();
        return Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, targetDir.dot(toAttacker)))));
    }

    private String color(String s) { return ChatColor.translateAlternateColorCodes('&', s); }
}
