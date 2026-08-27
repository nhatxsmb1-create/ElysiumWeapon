import re

with open(r'src/main/java/dev/elysium/weapon/skill/SkillEngine.java', 'r', encoding='utf-8') as f:
    text = f.read()

old_logic = '''        player.sendActionBar(color("&b" + skill.getName() + " &f| &7CD: &e" + finalCooldown + "s"));
        return true;'''

new_logic = '''        player.sendActionBar(color("&b" + skill.getName() + " &f| &7CD: &e" + finalCooldown + "s"));
        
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
        
        return true;'''

if 'UNIVERSAL API EVENTS' not in text:
    text = text.replace(old_logic, new_logic)

with open(r'src/main/java/dev/elysium/weapon/skill/SkillEngine.java', 'w', encoding='utf-8') as f:
    f.write(text)

print("SkillEngine updated with Universal Events!")