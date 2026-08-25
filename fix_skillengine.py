import re

with open(r'src/main/java/dev/elysium/weapon/skill/SkillEngine.java', 'r', encoding='utf-8') as f:
    code = f.read()

old_valid = '''    public boolean isValidTarget(Player attacker, Entity entity) {
        if (!(entity instanceof LivingEntity target) || entity == attacker) return false;
        if (target.isDead() || !target.isValid()) return false;
        if (target instanceof Player p) {
            return p.getGameMode() == GameMode.SURVIVAL || p.getGameMode() == GameMode.ADVENTURE;
        }
        return true;
    }'''

new_valid = '''    public boolean isValidTarget(Player attacker, Entity entity) {
        if (!(entity instanceof LivingEntity target) || entity == attacker) return false;
        if (target instanceof org.bukkit.entity.ArmorStand) return false;
        if (target.isDead() || !target.isValid()) return false;
        if (target instanceof Player p) {
            return p.getGameMode() == GameMode.SURVIVAL || p.getGameMode() == GameMode.ADVENTURE;
        }
        return true;
    }'''
code = code.replace(old_valid, new_valid)

with open(r'src/main/java/dev/elysium/weapon/skill/SkillEngine.java', 'w', encoding='utf-8') as f:
    f.write(code)

print("Fixed SkillEngine:", new_valid in code)