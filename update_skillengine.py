import re

with open(r'src/main/java/dev/elysium/weapon/skill/SkillEngine.java', 'r', encoding='utf-8') as f:
    text = f.read()

old_code = '''        player.sendActionBar(color("&b" + skill.getName() + " &f| &7CD: &e" + finalCooldown + "s"));
        return true;
        return true;'''

new_code = '''        player.sendActionBar(color("&b" + skill.getName() + " &f| &7CD: &e" + finalCooldown + "s"));
        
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
        
        return true;'''

text = text.replace(old_code, new_code)

with open(r'src/main/java/dev/elysium/weapon/skill/SkillEngine.java', 'w', encoding='utf-8') as f:
    f.write(text)

print("SkillEngine updated with Universal Events!")