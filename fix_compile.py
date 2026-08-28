import re

with open(r'src/main/java/dev/elysium/weapon/skill/SkillEngine.java', 'r', encoding='utf-8') as f:
    text = f.read()

text = text.replace('plugin.getWeaponManager().getWeapon(', 'plugin.getWeaponManager().getWeaponData(')
text = text.replace('.getClassAffinity()', '.getAffinity()')

with open(r'src/main/java/dev/elysium/weapon/skill/SkillEngine.java', 'w', encoding='utf-8') as f:
    f.write(text)

print("Fixed compile errors in SkillEngine!")