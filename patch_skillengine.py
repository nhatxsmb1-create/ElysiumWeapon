import re

with open(r'src/main/java/dev/elysium/weapon/skill/SkillEngine.java', 'r', encoding='utf-8') as f:
    text = f.read()

# Modify dealDamage
old_deal = '''    public void dealDamage(Player attacker, LivingEntity target, double damage) {
        if (!isValidTarget(attacker, target)) return;
        PlayerWeaponState state = plugin.getWeaponManager().getState(attacker);
        state.setSkillDamage(true);
        try {
            target.setNoDamageTicks(0);
            target.damage(damage * getAffinityMultiplier(attacker), attacker);
        } finally {
            state.setSkillDamage(false);
        }
    }'''
new_deal = '''    public void dealDamage(Player attacker, LivingEntity target, double damage) {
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
    }'''
text = text.replace(old_deal, new_deal)

# Modify dealDamageWithMastery
old_mastery = '''    public void dealDamageWithMastery(Player attacker, LivingEntity target, double damage, WeaponData weapon, String skillSlot) {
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
    }'''
new_mastery = '''    public void dealDamageWithMastery(Player attacker, LivingEntity target, double damage, WeaponData weapon, String skillSlot) {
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
    }'''
text = text.replace(old_mastery, new_mastery)

# Modify dealDamageIgnoreArmor
old_ignore = '''    public void dealDamageIgnoreArmor(Player attacker, LivingEntity target, double damage) {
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
                target.setHealth(newHealth);
            }
        } finally {
            state.setSkillDamage(false);
        }
    }'''
new_ignore = '''    public void dealDamageIgnoreArmor(Player attacker, LivingEntity target, double damage) {
        if (!isValidTarget(attacker, target)) return;
        PlayerWeaponState state = plugin.getWeaponManager().getState(attacker);
        
        double metaMult = 1.0;
        try {
            WeaponData w = plugin.getWeaponManager().getWeapon(state.getCurrentWeapon());
            if (w != null && w.getClassAffinity() != null) {
                metaMult = dev.elysium.core.api.CoreAPI.getMetaMultiplier(w.getClassAffinity().name());
            }
        } catch (Exception e) {}
        
        double finalDamage = damage * getAffinityMultiplier(attacker) * metaMult;
        
        state.setSkillDamage(true);
        try {
            target.setNoDamageTicks(0);
            double currentHealth = target.getHealth();
            target.damage(0.01, attacker);
            double newHealth = Math.max(0.0, currentHealth - finalDamage);
            if (newHealth == 0.0) {
                target.setHealth(0.0);
            } else {
                target.setHealth(newHealth);
            }
        } finally {
            state.setSkillDamage(false);
        }
    }'''
text = text.replace(old_ignore, new_ignore)

with open(r'src/main/java/dev/elysium/weapon/skill/SkillEngine.java', 'w', encoding='utf-8') as f:
    f.write(text)

print("SkillEngine patched with Meta Rotation!")