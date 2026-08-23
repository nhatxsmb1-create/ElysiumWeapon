import re

with open('src/main/java/dev/elysium/weapon/skill/custom/FlorentinoSkill.java', 'r', encoding='utf-8') as f:
    content = f.read()

# Add event firing to executeDashAttack
pattern1 = r'(player\.setVelocity\(dashVector\);)'
replacement1 = """\\1
        try {
            org.bukkit.Bukkit.getServer().getPluginManager().callEvent(new dev.elysium.core.event.ElysiumDashEvent(player, "FLORENTINO_SWORD", "PASSIVE_DASH"));
        } catch (Exception ignored) {}"""
content = re.sub(pattern1, replacement1, content)

# Add event firing to castUltimate
pattern2 = r'(player\.setVelocity\(dir\);)'
replacement2 = """\\1
        try {
            org.bukkit.Bukkit.getServer().getPluginManager().callEvent(new dev.elysium.core.event.ElysiumDashEvent(player, "FLORENTINO_SWORD", "ULTIMATE_DASH"));
        } catch (Exception ignored) {}"""
content = re.sub(pattern2, replacement2, content)

with open('src/main/java/dev/elysium/weapon/skill/custom/FlorentinoSkill.java', 'w', encoding='utf-8') as f:
    f.write(content)
