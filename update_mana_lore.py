import re

with open(r'src/main/java/dev/elysium/weapon/weapon/WeaponManager.java', 'r', encoding='utf-8') as f:
    text = f.read()

old_logic = '''        if (data.getSkill1() != null) {
            lore.add(color(data.getSkill1().getName()));
            lore.addAll(wrapLore("&7", data.getSkill1().getDescription(), 60));
        }
        if (data.getSkill2() != null) {
            lore.add(color(data.getSkill2().getName()));
            lore.addAll(wrapLore("&7", data.getSkill2().getDescription(), 60));
        }
        if (data.getUltimate() != null) {
            lore.add(color(data.getUltimate().getName()));
            lore.addAll(wrapLore("&7", data.getUltimate().getDescription(), 60));
        }'''

new_logic = '''        if (data.getSkill1() != null) {
            String mana = data.getManaCostSkill1() > 0 ? " &b(" + data.getManaCostSkill1() + " MP)" : "";
            lore.add(color(data.getSkill1().getName() + mana));
            lore.addAll(wrapLore("&7", data.getSkill1().getDescription(), 60));
        }
        if (data.getSkill2() != null) {
            String mana = data.getManaCostSkill2() > 0 ? " &b(" + data.getManaCostSkill2() + " MP)" : "";
            lore.add(color(data.getSkill2().getName() + mana));
            lore.addAll(wrapLore("&7", data.getSkill2().getDescription(), 60));
        }
        if (data.getUltimate() != null) {
            String mana = data.getManaCostUltimate() > 0 ? " &b(" + data.getManaCostUltimate() + " MP)" : "";
            lore.add(color(data.getUltimate().getName() + mana));
            lore.addAll(wrapLore("&7", data.getUltimate().getDescription(), 60));
        }'''

text = text.replace(old_logic, new_logic)

with open(r'src/main/java/dev/elysium/weapon/weapon/WeaponManager.java', 'w', encoding='utf-8') as f:
    f.write(text)

print("WeaponManager lore updated with Mana!")