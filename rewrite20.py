import re

with open('src/main/java/dev/elysium/weapon/weapon/WeaponManager.java', 'r', encoding='utf-8') as f:
    content = f.read()

pattern = r'private void loadWeapons\(\) \{'
replacement = '''public void loadWeapons() {
        weaponDataMap.clear();'''

content = re.sub(pattern, replacement, content)

with open('src/main/java/dev/elysium/weapon/weapon/WeaponManager.java', 'w', encoding='utf-8') as f:
    f.write(content)
