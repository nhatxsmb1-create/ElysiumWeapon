import re

with open(r'src/main/java/dev/elysium/weapon/skill/custom/FlorentinoSkill.java', 'r', encoding='utf-8') as f:
    text = f.read()

old_logic = '''        try {
            org.bukkit.Bukkit.getServer().getPluginManager().callEvent(new dev.elysium.core.event.ElysiumDashEvent(player, "FLORENTINO_SWORD", "ULTIMATE_DASH"));
        } catch (Exception ignored) {}'''

new_logic = '''        try {
            org.bukkit.Bukkit.getServer().getPluginManager().callEvent(new dev.elysium.core.event.ElysiumDashEvent(player, "FLORENTINO_SWORD", "ULTIMATE_DASH"));
            org.bukkit.Bukkit.getServer().getPluginManager().callEvent(new dev.elysium.core.event.ElysiumUltimateEvent(player, "FLORENTINO_SWORD"));
        } catch (Exception ignored) {}'''

text = text.replace(old_logic, new_logic)

with open(r'src/main/java/dev/elysium/weapon/skill/custom/FlorentinoSkill.java', 'w', encoding='utf-8') as f:
    f.write(text)

print("FlorentinoSkill updated with Ultimate event!")