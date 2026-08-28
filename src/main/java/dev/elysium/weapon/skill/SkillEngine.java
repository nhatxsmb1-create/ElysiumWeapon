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

            public void executeCombo(Player player, WeaponData weapon, WeaponData.ComboData combo, PlayerWeaponState state, LivingEntity target) {
        if (combo == null || state.isOnCooldown("COMBO")) return;
        
        state.setCooldown("COMBO", 2); // 2s default cooldown for combos
        
        double mult = 1.0;
        if (combo.getDamages() != null && !combo.getDamages().isEmpty()) {
            mult = combo.getDamages().get(0);
        }
        
        dealDamage(player, target, mult * weapon.getBaseDamage());
        
        String pType = plugin.getWeaponManager().getSkinParticle(player, weapon.getId(), combo.getId(), combo.getParticleType());
        if (pType != null) {
            try { target.getWorld().spawnParticle(Particle.valueOf(pType), target.getLocation().add(0,1,0), 10, 0.5, 0.5, 0.5, 0.1); }
            catch (Exception ignored) {}
        }
        
        player.sendActionBar(color("&e&lâ¡ COMBO: " + combo.getName()));
        state.addWeaponExp(weapon.getId(), 10L);
    }

        public boolean executeSkill(Player player, WeaponData weapon,
                              WeaponData.SkillData skill, PlayerWeaponState state) {
        if (state.isOnCooldown(skill.getId())) {
            player.sendActionBar(color("&c⏳ Đang hồi chiêu! &e(" + state.getCooldownRemaining(skill.getId()) + "s)"));
            return false;
        }

        int manaCost = getManaCost(weapon, skill);
        if (manaCost > 0) {
            try {
                var ep = dev.elysium.core.api.CoreAPI.getPlayer(player);
                if (ep == null || ep.getMana() < manaCost) {
                    player.sendActionBar(color("&c✗ Không đủ Mana! &7(" + (ep != null ? ep.getMana() : 0) + "/" + manaCost + ")"));
                    return false;
                }
                ep.useMana(manaCost);
            } catch (Exception e) {}
        }

        String skillSlot  = getSkillSlot(weapon, skill);
        int baseCooldown  = skill.getCooldown();
        int cdModifier    = plugin.getWeaponMastery().getCooldownModifier(player, weapon.getId(), skillSlot);
        int finalCooldown = Math.max(1, baseCooldown + cdModifier);
        state.setCooldown(skill.getId(), finalCooldown);

        animationEngine.play(player, skill.getAnimationType(), skill.getParticleType());
        playSound(player, weapon, skill);

        player.sendActionBar(color("&b" + skill.getName() + " &f| &7CD: &e" + finalCooldown + "s"));
        
        // --- UNIVERSAL API EVENTS ---
        try {
            if (skillSlot.equals("ULTIMATE")) {
                org.bukkit.Bukkit.getServer().getPluginManager().callEvent(
                    new dev.elysium.core.event.ElysiumUltimateEvent(player, weapon.getId())
                );
            } else {
                org.bukkit.Bukkit.getServer().getPluginManager().callEvent(
                    new dev.elysium.core.event.ElysiumSkillCastEvent(player, weapon.getId(), skillSlot)
                );
            }
        } catch (Exception ignored) {}
        
        return true;
    }

    private double getAffinityMultiplier(Player attacker) {
        WeaponData weapon = plugin.getWeaponManager().getHeldWeaponData(attacker);
        if (weapon != null && !plugin.getWeaponManager().checkAffinity(attacker, weapon)) {
            return 0.5;
        }
        return 1.0;
    }

    public void dealDamage(Player attacker, LivingEntity target, double damage) {
        if (!isValidTarget(attacker, target)) return;
        PlayerWeaponState state = plugin.getWeaponManager().getState(attacker);
        
        double metaMult = 1.0;
        try {
            WeaponData w = plugin.getWeaponManager().getWeapon(state.getCurrentWeapon());
            if (w != null && w.getClassAffinity() != null) {
                metaMult = dev.elysium.core.api.CoreAPI.getMetaMultiplier(w.getClassAffinity().name());
            }
        } catch (Exception e) {}
        
        state.setSkillDamage(true);
        try {
            target.setNoDamageTicks(0);
            target.damage(damage * getAffinityMultiplier(attacker) * metaMult, attacker);
        } finally {
            state.setSkillDamage(false);
        }
    }

    public void dealDamageWithMastery(Player attacker, LivingEntity target, double damage, WeaponData weapon, String skillSlot) {
        if (!isValidTarget(attacker, target)) return;
        double bonus = plugin.getWeaponMastery().getDamageBonus(attacker, weapon.getId(), skillSlot);
        double affinityMult = plugin.getWeaponManager().checkAffinity(attacker, weapon) ? 1.0 : 0.5;
        
        double metaMult = 1.0;
        try {
            if (weapon.getClassAffinity() != null) {
                metaMult = dev.elysium.core.api.CoreAPI.getMetaMultiplier(weapon.getClassAffinity().name());
            }
        } catch (Exception e) {}
        
        PlayerWeaponState state = plugin.getWeaponManager().getState(attacker);
        state.setSkillDamage(true);
        try {
            target.setNoDamageTicks(0);
            target.damage(damage * bonus * affinityMult * metaMult, attacker);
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

    public boolean isValidTarget(Player attacker, Entity entity) {
        if (!(entity instanceof LivingEntity target) || entity == attacker) return false;
        if (target instanceof org.bukkit.entity.ArmorStand) return false;
        if (target.isDead() || !target.isValid()) return false;
        if (target instanceof Player p) {
            return p.getGameMode() == GameMode.SURVIVAL || p.getGameMode() == GameMode.ADVENTURE;
        }
        return true;
    }

    public String getSkillSlot(WeaponData w, WeaponData.SkillData s) {
        if (s == w.getSkill1())   return "SKILL1";
        if (s == w.getSkill2())   return "SKILL2";
        if (s == w.getUltimate()) return "ULTIMATE";
        return "SKILL1";
    }

    public int getManaCost(WeaponData w, WeaponData.SkillData s) {
        if (s == w.getSkill1())   return w.getManaCostSkill1();
        if (s == w.getSkill2())   return w.getManaCostSkill2();
        if (s == w.getUltimate()) return w.getManaCostUltimate();
        return 0;
    }

    public void playSound(Player player, WeaponData w, WeaponData.SkillData s) {
        if (s == null) return;
        String soundStr = plugin.getWeaponManager().getSkinSound(player, w.getId(), s.getId(), s.getSoundType());
        try {
            Sound sound = Sound.valueOf(soundStr.toUpperCase());
            player.playSound(player.getLocation(), sound, 1f, 1f);
        } catch (IllegalArgumentException e) {
            player.playSound(player.getLocation(), soundStr, 1f, 1f);
        } catch (Exception ignored) {}
    }

    private String color(String s) { return ChatColor.translateAlternateColorCodes('&', s); }
}