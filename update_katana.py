import re

with open(r'src/main/java/dev/elysium/weapon/skill/custom/Katana.java', 'r', encoding='utf-8') as f:
    text = f.read()

# Fix 1: Phantom Kunai Dash Event
old_kunai = '''                        player.teleport(behind);
                        player.playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 1f);
                        
                        cancel();'''

new_kunai = '''                        player.teleport(behind);
                        player.playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 1f);
                        try { org.bukkit.Bukkit.getServer().getPluginManager().callEvent(new dev.elysium.core.event.ElysiumDashEvent(player, "KATANA", "PHANTOM_KUNAI")); } catch (Exception ignored) {}
                        
                        cancel();'''
text = text.replace(old_kunai, new_kunai)


# Fix 2: Omnislash Dash Event
old_omni = '''                    player.teleport(tpLoc);
                    
                    plugin.getSkillEngine().dealDamageIgnoreArmor(player, target, weapon.getBaseDamage() * 1.2);'''

new_omni = '''                    player.teleport(tpLoc);
                    try { org.bukkit.Bukkit.getServer().getPluginManager().callEvent(new dev.elysium.core.event.ElysiumDashEvent(player, "KATANA", "OMNISLASH_STRIKE")); } catch (Exception ignored) {}
                    
                    plugin.getSkillEngine().dealDamageIgnoreArmor(player, target, weapon.getBaseDamage() * 1.2);'''
text = text.replace(old_omni, new_omni)

with open(r'src/main/java/dev/elysium/weapon/skill/custom/Katana.java', 'w', encoding='utf-8') as f:
    f.write(text)

print("Katana updated!")