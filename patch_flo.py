import re

with open(r'src/main/java/dev/elysium/weapon/skill/custom/FlorentinoSkill.java', 'r', encoding='utf-8') as f:
    text = f.read()

old_dmg = '''            double totalDamage = physicalDmg + trueDamage;

            target.setNoDamageTicks(0);
            target.damage(totalDamage, damager);'''

new_dmg = '''            double totalDamage = physicalDmg + trueDamage;

            try {
                double metaMult = dev.elysium.core.api.CoreAPI.getMetaMultiplier("ASSASSIN");
                totalDamage *= metaMult;
            } catch (Exception e) {}

            target.setNoDamageTicks(0);
            target.damage(totalDamage, damager);'''

text = text.replace(old_dmg, new_dmg)

with open(r'src/main/java/dev/elysium/weapon/skill/custom/FlorentinoSkill.java', 'w', encoding='utf-8') as f:
    f.write(text)

print("FlorentinoSkill patched!")