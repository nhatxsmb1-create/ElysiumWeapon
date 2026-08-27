import re

with open(r'src/main/java/dev/elysium/weapon/weapon/WeaponManager.java', 'r', encoding='utf-8') as f:
    text = f.read()

old_s1 = '''            String mana = data.getManaCostSkill1() > 0 ? " &b(" + data.getManaCostSkill1() + " MP)" : "";
            lore.add(color(data.getSkill1().getName() + mana));'''
new_s1 = '''            String mana = data.getManaCostSkill1() > 0 ? " &b(" + data.getManaCostSkill1() + " MP)" : "";
            String cd = " &e(" + data.getSkill1().getCooldown() + "s CD)";
            lore.add(color(data.getSkill1().getName() + mana + cd));'''

old_s2 = '''            String mana = data.getManaCostSkill2() > 0 ? " &b(" + data.getManaCostSkill2() + " MP)" : "";
            lore.add(color(data.getSkill2().getName() + mana));'''
new_s2 = '''            String mana = data.getManaCostSkill2() > 0 ? " &b(" + data.getManaCostSkill2() + " MP)" : "";
            String cd = " &e(" + data.getSkill2().getCooldown() + "s CD)";
            lore.add(color(data.getSkill2().getName() + mana + cd));'''

old_ult = '''            String mana = data.getManaCostUltimate() > 0 ? " &b(" + data.getManaCostUltimate() + " MP)" : "";
            lore.add(color(data.getUltimate().getName() + mana));'''
new_ult = '''            String mana = data.getManaCostUltimate() > 0 ? " &b(" + data.getManaCostUltimate() + " MP)" : "";
            String cd = " &e(" + data.getUltimate().getCooldown() + "s CD)";
            lore.add(color(data.getUltimate().getName() + mana + cd));'''

text = text.replace(old_s1, new_s1).replace(old_s2, new_s2).replace(old_ult, new_ult)

with open(r'src/main/java/dev/elysium/weapon/weapon/WeaponManager.java', 'w', encoding='utf-8') as f:
    f.write(text)

print("Added Cooldown to Lore!")