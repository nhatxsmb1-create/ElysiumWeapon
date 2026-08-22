package dev.elysium.weapon.skill;

import dev.elysium.weapon.ElysiumWeapon;
import dev.elysium.weapon.animation.AnimationEngine;
import dev.elysium.weapon.weapon.WeaponData;
import dev.elysium.weapon.weapon.PlayerWeaponState;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.List;

public class SkillEngine {

    private final ElysiumWeapon plugin;
    private final AnimationEngine animationEngine;

    public SkillEngine(ElysiumWeapon plugin, AnimationEngine animationEngine) {
        this.plugin          = plugin;
        this.animationEngine = animationEngine;
    }

    // ── Execute Skill ─────────────────────────────────────────────────────────

    public void executeSkill(Player player, WeaponData weapon,
                              WeaponData.SkillData skill, PlayerWeaponState state) {
        // 1. Kiểm tra Cooldown trước
        if (state.isOnCooldown(skill.getId())) {
            long rem = state.getCooldownRemaining(skill.getId());
            // Cooldown hien tren actionbar, khong can sendMessage
            return;
        }

        // 2. Kiểm tra & Trừ Mana (Chỉ trừ khi manaCost > 0)
        int manaCost = getManaCost(weapon, skill);
        if (manaCost > 0) {
            try {
                var ep = dev.elysium.core.api.CoreAPI.getPlayer(player);
                if (ep == null || ep.getMana() < manaCost) {
                    player.sendActionBar(color("&c✗ Không đủ Mana! &7(" + (ep != null ? ep.getMana() : 0) + "/" + manaCost + ")"));
                    return;
                }
                ep.useMana(manaCost);
            } catch (Exception e) {
                plugin.getLogger().warning("Không thể truy cập CoreAPI Mana cho " + player.getName());
            }
        }

        // 3. Đặt Cooldown chuẩn với Mastery Reduction
        String skillSlot  = getSkillSlot(weapon, skill);
        int baseCooldown  = skill.getCooldown();
        int cdModifier    = plugin.getWeaponMastery().getCooldownModifier(player, weapon.getId(), skillSlot);
        int finalCooldown = Math.max(1, baseCooldown + cdModifier);
        state.setCooldown(skill.getId(), finalCooldown);

        // 4. Phân luồng xử lý Kỹ năng chuẩn
        switch (skill.getId()) {
            case "BLADE_DASH"     -> executeBladeDash(player, weapon, skill, state);
            case "SPIN_SLASH"     -> executeSpinSlash(player, weapon, skill, state);
            case "SAKURA_BLOOM"   -> executeSakuraBloom(player, weapon, skill, state);
            case "GROUND_SLAM"    -> executeGroundSlam(player, weapon, skill, state);
            case "WAR_CRY"        -> executeWarCry(player, weapon, skill, state);
            case "TITAN_FALL"     -> executeTitanFall(player, weapon, skill, state);
            case "ICE_LANCE"      -> executeIceLance(player, weapon, skill, state);
            case "FROST_NOVA"     -> executeFrostNova(player, weapon, skill, state);
            case "ABSOLUTE_ZERO"  -> executeAbsoluteZero(player, weapon, skill, state);
            case "PIERCING_SHOT"  -> executePiercingShot(player, weapon, skill, state);
            case "RAIN_OF_ARROWS" -> executeRainOfArrows(player, weapon, skill, state);
            case "ELVEN_STORM"    -> executeElvenStorm(player, weapon, skill, state);
            case "PHANTOM_KUNAI"  -> executePhantomKunai(player, weapon, skill, state);
            case "OMNISLASH"      -> executeOmnislash(player, weapon, skill, state);
            case "MOON_SLASH"     -> executeMoonSlash(player, weapon, skill, state);
            default -> player.sendMessage(color("&cKỹ năng chưa được khai báo: " + skill.getId()));
        }

        // Hiệu ứng & Âm thanh
        animationEngine.play(player, skill.getAnimationType(), skill.getParticleType());
        playSound(player, weapon, skill);

        // Thông báo ActionBar
        player.sendActionBar(color("&b" + skill.getName() + " &f| &7CD: &e" + finalCooldown + "s"));
    }

    // ── WARRIOR Skills ────────────────────────────────────────────────────────

    private void executeBladeDash(Player player, WeaponData w, WeaponData.SkillData s, PlayerWeaponState state) {
        double dist    = s.getDouble("dash-distance", 6.0);
        double dmgMult = s.getDouble("damage-multiplier", 1.6);
        Vector dir     = player.getLocation().getDirection().normalize();

        player.setVelocity(dir.multiply(dist * 0.3).setY(0.1));
        
        java.util.Set<java.util.UUID> hitTargets = new java.util.HashSet<>();

        new BukkitRunnable() {
            int ticks = 0;
            @Override public void run() {
                if (ticks++ >= 5) { cancel(); return; }
                spawnParticles(player, w, s, player.getLocation().add(0, 1, 0), 5, 0.2);
                for (Entity e : player.getNearbyEntities(2.5, 2.5, 2.5)) {
                    if (!isValidTarget(player, e) || hitTargets.contains(e.getUniqueId())) continue;
                    hitTargets.add(e.getUniqueId());
                    dealDamageWithMastery(player, (LivingEntity) e, w.getBaseDamage() * dmgMult, w, "SKILL1");
                }
            }
        }.runTaskTimer(plugin, 1L, 1L);
    }

    private void executeSpinSlash(Player player, WeaponData w, WeaponData.SkillData s, PlayerWeaponState state) {
        double radius  = s.getDouble("radius", 4.0);
        double dmgMult = s.getDouble("damage-multiplier", 1.3);
        double radSq   = radius * radius;
        Location loc   = player.getLocation();

        for (Entity e : player.getNearbyEntities(radius, radius, radius)) {
            if (!isValidTarget(player, e) || e.getLocation().distanceSquared(loc) > radSq) continue;
            dealDamageWithMastery(player, (LivingEntity) e, w.getBaseDamage() * dmgMult, w, "SKILL2");
        }
        spawnRingParticles(player, w, s, loc, radius);
    }

    private void executeSakuraBloom(Player player, WeaponData w, WeaponData.SkillData s, PlayerWeaponState state) {
        int    count   = s.getInt("projectile-count", 5);
        double dmgMult = s.getDouble("damage-multiplier", 2.0);

        new BukkitRunnable() {
            int fired = 0;
            @Override public void run() {
                if (fired >= count || !player.isOnline()) { cancel(); return; }
                
                double angle = (360.0 / count) * fired;
                double rad = Math.toRadians(angle);
                Vector dir = new Vector(Math.cos(rad), 0.1, Math.sin(rad)).normalize();

                Arrow arrow = player.getWorld().spawnArrow(player.getEyeLocation(), dir, 1.5f, 5f);
                arrow.setShooter(player);
                arrow.setDamage(w.getBaseDamage() * dmgMult * getAffinityMultiplier(player));
                arrow.setPickupStatus(Arrow.PickupStatus.DISALLOWED);

                spawnParticles(player, w, s, arrow.getLocation(), 5, 0.1);
                fired++;
            }
        }.runTaskTimer(plugin, 0L, 2L);
    }

    private void executeGroundSlam(Player player, WeaponData w, WeaponData.SkillData s, PlayerWeaponState state) {
        double radius  = s.getDouble("radius", 5.0);
        double dmgMult = s.getDouble("damage-multiplier", 2.4);
        double kb      = s.getDouble("knockback", 4.0);
        double radSq   = radius * radius;
        Location loc   = player.getLocation();

        for (Entity e : player.getNearbyEntities(radius, radius, radius)) {
            if (!isValidTarget(player, e) || e.getLocation().distanceSquared(loc) > radSq) continue;
            LivingEntity target = (LivingEntity) e;
            dealDamageWithMastery(player, target, w.getBaseDamage() * dmgMult, w, "SKILL1");
            
            Vector kbVec;
            if (target.getLocation().distanceSquared(loc) < 0.01) {
                kbVec = new Vector(0, 0.4, 0);
            } else {
                kbVec = target.getLocation().subtract(loc).toVector().normalize().multiply(kb * 0.3);
                kbVec.setY(0.4);
            }
            target.setVelocity(kbVec);
        }
        spawnRingParticles(player, w, s, loc, radius);
        loc.getWorld().createExplosion(loc, 0f, false, false);
    }

    private void executeWarCry(Player player, WeaponData w, WeaponData.SkillData s, PlayerWeaponState state) {
        double buffPct   = s.getDouble("damage-buff", 0.40);
        int    buffTicks = s.getInt("buff-duration", 120);
        double fearRad   = s.getDouble("fear-radius", 8.0);
        int    fearTicks = s.getInt("fear-duration", 40);
        double fearRadSq = fearRad * fearRad;

        state.addPassiveStack("WAR_CRY_BUFF", 1, buffTicks);

        for (Entity e : player.getNearbyEntities(fearRad, fearRad, fearRad)) {
            if (!isValidTarget(player, e) || e.getLocation().distanceSquared(player.getLocation()) > fearRadSq) continue;
            LivingEntity target = (LivingEntity) e;
            target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, fearTicks, 3));
            target.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, fearTicks, 0));
        }

        player.sendActionBar(color("&6War Cry! &f+" + (int)(buffPct * 100) + "% Dame trong " + (buffTicks / 20) + "s"));
    }

    private void executeTitanFall(Player player, WeaponData w, WeaponData.SkillData s, PlayerWeaponState state) {
        double radius  = s.getDouble("radius", 8.0);
        double dmgMult = s.getDouble("damage-multiplier", 5.0);
        double radSq   = radius * radius;

        player.setVelocity(new Vector(0, 2.2, 0));

        new BukkitRunnable() {
            @Override public void run() {
                player.setVelocity(player.getLocation().getDirection().setY(-3.5));

                new BukkitRunnable() {
                    @Override public void run() {
                        Location impact = player.getLocation();
                        for (Entity e : impact.getWorld().getNearbyEntities(impact, radius, radius, radius)) {
                            if (!isValidTarget(player, e) || e.getLocation().distanceSquared(impact) > radSq) continue;
                            LivingEntity target = (LivingEntity) e;
                            dealDamageWithMastery(player, target, w.getBaseDamage() * dmgMult, w, "ULTIMATE");
                            target.setVelocity(new Vector(
                                    (target.getLocation().getX() - impact.getX()) * 0.3,
                                    1.3,
                                    (target.getLocation().getZ() - impact.getZ()) * 0.3
                            ));
                        }
                        spawnRingParticles(player, w, s, impact, radius);
                        impact.getWorld().createExplosion(impact, 0f, false, false);
                    }
                }.runTaskLater(plugin, 12L);
            }
        }.runTaskLater(plugin, 20L);
    }

    // ── MAGE Skills ───────────────────────────────────────────────────────────

    private void executeIceLance(Player player, WeaponData w, WeaponData.SkillData s, PlayerWeaponState state) {
        double dmgMult = s.getDouble("damage-multiplier", 2.0);
        boolean pierce = s.getBoolean("pierce", true);

        new BukkitRunnable() {
            final Location loc = player.getEyeLocation();
            final Vector   dir = loc.getDirection().normalize().multiply(1.5);
            int ticks = 0;
            java.util.Set<java.util.UUID> hitTargets = new java.util.HashSet<>();

            @Override public void run() {
                if (ticks++ > 30 || !player.isOnline()) { cancel(); return; }
                loc.add(dir);
                spawnParticles(player, w, s, loc, 3, 0.1);

                for (Entity e : loc.getWorld().getNearbyEntities(loc, 1.2, 1.2, 1.2)) {
                    if (!isValidTarget(player, e) || hitTargets.contains(e.getUniqueId())) continue;
                    hitTargets.add(e.getUniqueId());
                    LivingEntity target = (LivingEntity) e;
                    dealDamageWithMastery(player, target, w.getBaseDamage() * dmgMult, w, "SKILL1");
                    target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 60, 1));
                    if (!pierce) { cancel(); return; }
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private void executeFrostNova(Player player, WeaponData w, WeaponData.SkillData s, PlayerWeaponState state) {
        double radius      = s.getDouble("radius", 3.5);
        int    freezeTicks = s.getInt("freeze-duration", 40);
        double radSq       = radius * radius;
        Location loc       = player.getLocation();

        for (Entity e : player.getNearbyEntities(radius, radius, radius)) {
            if (!isValidTarget(player, e) || e.getLocation().distanceSquared(loc) > radSq) continue;
            LivingEntity target = (LivingEntity) e;
            dealDamageWithMastery(player, target, w.getBaseDamage(), w, "SKILL2");
            target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, freezeTicks, 10));
        }
        spawnRingParticles(player, w, s, loc, radius);
    }

    private void executeAbsoluteZero(Player player, WeaponData w, WeaponData.SkillData s, PlayerWeaponState state) {
        double radius       = s.getDouble("radius", 12.0);
        int    duration     = s.getInt("duration", 100);
        double finalDmgMult = s.getDouble("final-damage-multiplier", 4.0);
        int    slowAmp      = s.getInt("slow-amplifier", 3);
        Location center     = player.getLocation().clone();
        double radSq        = radius * radius;

        new BukkitRunnable() {
            int tick = 0;
            @Override public void run() {
                if (tick++ >= duration) {
                    for (Entity e : center.getWorld().getNearbyEntities(center, radius, radius, radius)) {
                        if (!isValidTarget(player, e) || e.getLocation().distanceSquared(center) > radSq) continue;
                        dealDamageWithMastery(player, (LivingEntity) e, w.getBaseDamage() * finalDmgMult, w, "ULTIMATE");
                    }
                    spawnRingParticles(player, w, s, center, radius);
                    cancel(); return;
                }
                if (tick % 5 == 0) {
                    for (Entity e : center.getWorld().getNearbyEntities(center, radius, radius, radius)) {
                        if (!isValidTarget(player, e) || e.getLocation().distanceSquared(center) > radSq) continue;
                        ((LivingEntity) e).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 10, slowAmp));
                    }
                    spawnParticles(player, w, s, center, 15, radius * 0.4);
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    // ── RANGER Skills ─────────────────────────────────────────────────────────

    private void executePiercingShot(Player player, WeaponData w, WeaponData.SkillData s, PlayerWeaponState state) {
        double dmgMult = s.getDouble("damage-multiplier", 1.5);
        Arrow arrow    = player.launchProjectile(Arrow.class);
        arrow.setDamage(w.getBaseDamage() * dmgMult * getAffinityMultiplier(player));
        arrow.setPickupStatus(Arrow.PickupStatus.DISALLOWED);
        arrow.setPierceLevel(10);
        spawnParticles(player, w, s, arrow.getLocation(), 5, 0.2);
    }

    private void executeRainOfArrows(Player player, WeaponData w, WeaponData.SkillData s, PlayerWeaponState state) {
        int    count   = s.getInt("arrow-count", 12);
        double radius  = s.getDouble("radius", 6.0);
        double dmgMult = s.getDouble("damage-multiplier", 0.7);
        int    duration= s.getInt("duration", 60);

        Location targetLoc = player.getTargetBlockExact(30) != null
                ? player.getTargetBlockExact(30).getLocation().add(0.5, 6, 0.5)
                : player.getLocation().add(player.getLocation().getDirection().multiply(12)).add(0, 6, 0);

        long interval = Math.max(1L, (long) (duration / count));
        
        new BukkitRunnable() {
            int fired = 0;
            @Override public void run() {
                if (fired++ >= count || !player.isOnline()) { cancel(); return; }
                double offX = (Math.random() - 0.5) * radius * 2;
                double offZ = (Math.random() - 0.5) * radius * 2;
                Location from = targetLoc.clone().add(offX, 0, offZ);
                Vector   dir  = new Vector(0, -1, 0);

                Arrow arrow = player.getWorld().spawnArrow(from, dir, 2.5f, 0f);
                arrow.setShooter(player);
                arrow.setDamage(w.getBaseDamage() * dmgMult * getAffinityMultiplier(player));
                arrow.setPickupStatus(Arrow.PickupStatus.DISALLOWED);
            }
        }.runTaskTimer(plugin, 0L, interval);
    }

    private void executeElvenStorm(Player player, WeaponData w, WeaponData.SkillData s, PlayerWeaponState state) {
        int    chargeTicks = s.getInt("charge-time", 60);
        double dmgMult     = s.getDouble("damage-multiplier", 6.0);

        state.startCharge();
        player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, chargeTicks, 5));

        new BukkitRunnable() {
            int tick = 0;
            @Override public void run() {
                if (!state.isCharging() || tick++ >= chargeTicks) {
                    state.stopCharge();
                    Arrow arrow = player.launchProjectile(Arrow.class);
                    arrow.setDamage(w.getBaseDamage() * dmgMult * getAffinityMultiplier(player));
                    arrow.setPickupStatus(Arrow.PickupStatus.DISALLOWED);
                    arrow.setVelocity(player.getLocation().getDirection().multiply(4.5));
                    cancel(); return;
                }
                double progress = (double) tick / chargeTicks;
                player.sendActionBar(color("&a▶ Đang tụ lực: &f" + String.format("%.0f%%", progress * 100)));
                spawnParticles(player, w, s, player.getLocation(), 5, progress * 1.5);
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    // ── ASSASSIN Skills ───────────────────────────────────────────────────────

    private void executePhantomKunai(Player player, WeaponData w, WeaponData.SkillData s, PlayerWeaponState state) {
        double dmgMult = s.getDouble("damage-multiplier", 1.5);
        
        org.bukkit.entity.Snowball kunai = player.launchProjectile(org.bukkit.entity.Snowball.class);
        kunai.setItem(new org.bukkit.inventory.ItemStack(org.bukkit.Material.FLINT));
        kunai.setVelocity(player.getLocation().getDirection().multiply(2.5));
        
        // Luu tru metadata de xu ly khi projectile trung dich
        kunai.getPersistentDataContainer().set(new org.bukkit.NamespacedKey(plugin, "phantom_kunai"), org.bukkit.persistence.PersistentDataType.DOUBLE, w.getBaseDamage() * dmgMult);
        
        new BukkitRunnable() {
            int ticks = 0;
            @Override public void run() {
                if (ticks++ >= 60 || !kunai.isValid() || kunai.isDead()) { cancel(); return; }
                spawnParticles(player, w, s, kunai.getLocation(), 2, 0.1);
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private void executeOmnislash(Player player, WeaponData w, WeaponData.SkillData s, PlayerWeaponState state) {
        int hits = s.getInt("hit-count", 5);
        double dmgMult = s.getDouble("damage-multiplier", 1.2);
        double radius = s.getDouble("radius", 6.0);
        
        // Tim cac muc tieu hop le
        java.util.List<LivingEntity> targets = new java.util.ArrayList<>();
        for (Entity e : player.getNearbyEntities(radius, radius, radius)) {
            if (isValidTarget(player, e)) targets.add((LivingEntity) e);
        }
        
        if (targets.isEmpty()) {
            player.sendMessage(color("&cKhông có kẻ địch xung quanh để thi triển!"));
            return;
        }

        player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, hits * 4 + 10, 1, false, false, false));
        
        new BukkitRunnable() {
            int count = 0;
            LivingEntity lastTarget = null;
            
            @Override public void run() {
                if (count >= hits || !player.isOnline()) { 
                    player.removePotionEffect(PotionEffectType.INVISIBILITY);
                    cancel(); 
                    return; 
                }
                
                targets.removeIf(t -> !t.isValid() || t.isDead() || t.getLocation().distanceSquared(player.getLocation()) > 100);
                if (targets.isEmpty()) {
                    player.removePotionEffect(PotionEffectType.INVISIBILITY);
                    cancel();
                    return;
                }
                
                LivingEntity target = targets.get(new java.util.Random().nextInt(targets.size()));
                lastTarget = target;
                
                Location behind = target.getLocation().add(target.getLocation().getDirection().normalize().multiply(-1.2));
                behind.setY(target.getLocation().getY());
                player.teleport(behind);
                
                dealDamageWithMastery(player, target, w.getBaseDamage() * dmgMult, w, "SKILL2");
                spawnParticles(player, w, s, target.getLocation().add(0, 1, 0), 10, 0.5);
                playSound(player, w, s);
                
                count++;
            }
        }.runTaskTimer(plugin, 0L, 4L); // Chem 1 phat moi 4 ticks (0.2s)
    }

    private void executeMoonSlash(Player player, WeaponData w, WeaponData.SkillData s, PlayerWeaponState state) {
        double dmgMult = s.getDouble("damage-multiplier", 5.0);
        double range = s.getDouble("range", 15.0);
        
        Vector direction = player.getLocation().getDirection().normalize();
        Location startLoc = player.getLocation().add(0, 1.2, 0);
        
        new BukkitRunnable() {
            double traveled = 0;
            Location current = startLoc.clone();
            java.util.Set<java.util.UUID> hitTargets = new java.util.HashSet<>();
            
            @Override public void run() {
                if (traveled > range) { cancel(); return; }
                
                current.add(direction.clone().multiply(1.5));
                traveled += 1.5;
                
                // Ve hinh luoi liem don gian (Sweep)
                Vector right = direction.clone().crossProduct(new Vector(0, 1, 0)).normalize();
                for (double i = -2; i <= 2; i += 0.5) {
                    Location pLoc = current.clone().add(right.clone().multiply(i));
                    spawnParticles(player, w, s, pLoc, 1, 0);
                }
                
                for (Entity e : current.getWorld().getNearbyEntities(current, 2.5, 2.5, 2.5)) {
                    if (!isValidTarget(player, e) || hitTargets.contains(e.getUniqueId())) continue;
                    hitTargets.add(e.getUniqueId());
                    dealDamageIgnoreArmor(player, (LivingEntity) e, w.getBaseDamage() * dmgMult);
                    spawnRingParticles(player, w, s, e.getLocation(), 2.0);
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    // ── Combo Execution ───────────────────────────────────────────────────────

    public void executeCombo(Player player, WeaponData weapon, WeaponData.ComboData combo, PlayerWeaponState state, LivingEntity exactTarget) {
        List<Double> damages = combo.getDamages();
        LivingEntity target  = exactTarget != null ? exactTarget : getClosestTarget(player, 5);
        if (target == null) return;

        for (int i = 0; i < damages.size(); i++) {
            final int    idx    = i;
            final double dmgMult= damages.get(i);
            new BukkitRunnable() {
                @Override public void run() {
                    if (!target.isValid() || target.isDead()) return;

                    boolean ignoreArmor = false;
                    if (combo.getId().equals("IAIDO") && idx == 1) {
                        ignoreArmor = combo.getBoolean("second-hit-ignore-armor", true);
                    }

                    double masteryBonus = plugin.getWeaponMastery().getDamageBonus(player, weapon.getId(), "SKILL1");
                    double finalDmg     = weapon.getBaseDamage() * dmgMult * masteryBonus;

                    if (ignoreArmor) dealDamageIgnoreArmor(player, target, finalDmg);
                    else             dealDamage(player, target, finalDmg);

                    spawnParticlesRaw(target.getLocation().add(0, 1, 0), combo.getParticleType(), 8, 0.3);
                    playSoundRaw(player, combo.getSoundType());
                }
            }.runTaskLater(plugin, i * 4L);
        }

        if (combo.getId().equals("HEAVY_COMBO")) {
            double stunChance = combo.getDouble("stun-chance", 0.35);
            if (Math.random() < stunChance) {
                target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 30, 10));
            }
        }

        state.resetCombo();
        animationEngine.play(player, combo.getAnimationType(), combo.getParticleType());
        player.sendActionBar(color("&e&l⚡ COMBO: " + combo.getName()));
        state.addWeaponExp(weapon.getId(), 10L);
    }

    // ── Damage Utils ──────────────────────────────────────────────────────────

    private double getAffinityMultiplier(Player attacker) {
        WeaponData weapon = plugin.getWeaponManager().getHeldWeaponData(attacker);
        if (weapon != null && !plugin.getWeaponManager().checkAffinity(attacker, weapon)) {
            return 0.5; // Trái hệ giảm 50% sát thương kỹ năng
        }
        return 1.0;
    }

    public void dealDamage(Player attacker, LivingEntity target, double damage) {
        if (!isValidTarget(attacker, target)) return;
        PlayerWeaponState state = plugin.getWeaponManager().getState(attacker);
        state.setSkillDamage(true);
        try {
            target.setNoDamageTicks(0);
            target.damage(damage * getAffinityMultiplier(attacker), attacker);
        } finally {
            state.setSkillDamage(false);
        }
    }

    public void dealDamageWithMastery(Player attacker, LivingEntity target, double damage, WeaponData weapon, String skillSlot) {
        if (!isValidTarget(attacker, target)) return;
        double bonus = plugin.getWeaponMastery().getDamageBonus(attacker, weapon.getId(), skillSlot);
        double affinityMult = plugin.getWeaponManager().checkAffinity(attacker, weapon) ? 1.0 : 0.5;
        
        PlayerWeaponState state = plugin.getWeaponManager().getState(attacker);
        state.setSkillDamage(true);
        try {
            target.setNoDamageTicks(0);
            target.damage(damage * bonus * affinityMult, attacker);
        } finally {
            state.setSkillDamage(false);
        }
    }

    public void dealDamageIgnoreArmor(Player attacker, LivingEntity target, double damage) {
        if (!isValidTarget(attacker, target)) return;
        PlayerWeaponState state = plugin.getWeaponManager().getState(attacker);
        
        double finalDamage = damage * getAffinityMultiplier(attacker);
        
        state.setSkillDamage(true);
        try {
            target.setNoDamageTicks(0);
            double currentHealth = target.getHealth();
            target.damage(0.01, attacker);
            double newHealth = Math.max(0.0, currentHealth - finalDamage);
            if (newHealth == 0.0) {
                target.setHealth(0.0);
            } else {
                target.setHealth(Math.min(target.getMaxHealth(), newHealth));
            }
        } finally {
            state.setSkillDamage(false);
        }
    }

    // ── Safe Helpers ──────────────────────────────────────────────────────────

    private boolean isValidTarget(Player attacker, Entity entity) {
        if (!(entity instanceof LivingEntity target) || entity == attacker) return false;
        if (target.isDead() || !target.isValid()) return false;
        if (target instanceof Player p) {
            return p.getGameMode() == GameMode.SURVIVAL || p.getGameMode() == GameMode.ADVENTURE;
        }
        return true;
    }

    private LivingEntity getClosestTarget(Player player, double range) {
        LivingEntity closest = null;
        double minDistSq = range * range;
        for (Entity e : player.getNearbyEntities(range, range, range)) {
            if (!isValidTarget(player, e)) continue;
            double dSq = player.getLocation().distanceSquared(e.getLocation());
            if (dSq < minDistSq) {
                minDistSq = dSq;
                closest = (LivingEntity) e;
            }
        }
        return closest;
    }
    private String getSkillSlot(WeaponData w, WeaponData.SkillData s) {
        if (s == w.getSkill1())   return "SKILL1";
        if (s == w.getSkill2())   return "SKILL2";
        if (s == w.getUltimate()) return "ULTIMATE";
        return "SKILL1";
    }

    private int getManaCost(WeaponData w, WeaponData.SkillData s) {
        if (s == w.getSkill1())   return w.getManaCostSkill1();
        if (s == w.getSkill2())   return w.getManaCostSkill2();
        if (s == w.getUltimate()) return w.getManaCostUltimate();
        return 0;
    }

    private void spawnParticles(Player player, WeaponData w, WeaponData.SkillData s, Location loc, int count, double spread) {
        if (loc == null || loc.getWorld() == null || s == null) return;
        String type = plugin.getWeaponManager().getSkinParticle(player, w.getId(), s.getId(), s.getParticleType());
        Particle p;
        try { p = Particle.valueOf(type); } catch (Exception e) { p = Particle.CRIT; }
        loc.getWorld().spawnParticle(p, loc, count, spread, spread, spread, 0.05);
    }

    private void spawnParticlesRaw(Location loc, String type, int count, double spread) {
        if (loc == null || loc.getWorld() == null) return;
        Particle p;
        try { p = Particle.valueOf(type); } catch (Exception e) { p = Particle.CRIT; }
        loc.getWorld().spawnParticle(p, loc, count, spread, spread, spread, 0.05);
    }

    private void spawnRingParticles(Player player, WeaponData w, WeaponData.SkillData s, Location center, double radius) {
        if (center == null || center.getWorld() == null || s == null) return;
        String type = plugin.getWeaponManager().getSkinParticle(player, w.getId(), s.getId(), s.getParticleType());
        Particle p;
        try { p = Particle.valueOf(type); } catch (Exception e) { p = Particle.CRIT; }
        
        World world = center.getWorld();
        for (int i = 0; i < 36; i += 2) {
            double angle = Math.toRadians(i * 10);
            double x = center.getX() + radius * Math.cos(angle);
            double z = center.getZ() + radius * Math.sin(angle);
            world.spawnParticle(p, x, center.getY() + 0.2, z, 1, 0, 0, 0, 0);
        }
    }

    private void spawnRingParticlesRaw(Location center, String type, double radius) {
        if (center == null || center.getWorld() == null) return;
        Particle p;
        try { p = Particle.valueOf(type); } catch (Exception e) { p = Particle.CRIT; }
        
        World world = center.getWorld();
        for (int i = 0; i < 36; i += 2) {
            double angle = Math.toRadians(i * 10);
            double x = center.getX() + radius * Math.cos(angle);
            double z = center.getZ() + radius * Math.sin(angle);
            world.spawnParticle(p, x, center.getY() + 0.2, z, 1, 0, 0, 0, 0);
        }
    }

    private void playSound(Player player, WeaponData w, WeaponData.SkillData s) {
        if (s == null) return;
        String soundStr = plugin.getWeaponManager().getSkinSound(player, w.getId(), s.getId(), s.getSoundType());
        try {
            Sound sound = Sound.valueOf(soundStr.toUpperCase());
            player.playSound(player.getLocation(), sound, 1f, 1f);
        } catch (IllegalArgumentException e) {
            // Nỗ lực phát dưới dạng Custom Sound từ ResourcePack nếu không thuộc danh sách mặc định
            player.playSound(player.getLocation(), soundStr, 1f, 1f);
        } catch (Exception ignored) {}
    }

    private void playSoundRaw(Player player, String soundStr) {
        if (soundStr == null) return;
        try {
            Sound sound = Sound.valueOf(soundStr.toUpperCase());
            player.playSound(player.getLocation(), sound, 1f, 1f);
        } catch (IllegalArgumentException e) {
            // Nỗ lực phát dưới dạng Custom Sound từ ResourcePack nếu không thuộc danh sách mặc định
            player.playSound(player.getLocation(), soundStr, 1f, 1f);
        } catch (Exception ignored) {}
    }

    private String color(String s) { return ChatColor.translateAlternateColorCodes('&', s); }
}
