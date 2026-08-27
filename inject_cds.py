import re

with open(r'src/main/resources/weapons.yml', 'r', encoding='utf-8') as f:
    text = f.read()

def inject_cd(weapon, s1, s2, ult):
    global text
    # s1
    pattern1 = r'(' + weapon + r':.*?skill1:\s*\n.*?)description:(.*?)\n'
    text = re.sub(pattern1, r'\g<1>description:\g<2>\n      cooldown: ' + str(s1) + '\n', text, flags=re.DOTALL)
    # s2
    pattern2 = r'(' + weapon + r':.*?skill2:\s*\n.*?)description:(.*?)\n'
    text = re.sub(pattern2, r'\g<1>description:\g<2>\n      cooldown: ' + str(s2) + '\n', text, flags=re.DOTALL)
    # ult
    pattern3 = r'(' + weapon + r':.*?ultimate:\s*\n.*?)description:(.*?)\n'
    text = re.sub(pattern3, r'\g<1>description:\g<2>\n      cooldown: ' + str(ult) + '\n', text, flags=re.DOTALL)

inject_cd('HOA_KIEM', 3, 8, 25)
inject_cd('DRAGON_GREATSWORD', 5, 12, 30)
inject_cd('KATANA', 1, 8, 20)
inject_cd('HUNTER_BOW', 3, 10, 20)
inject_cd('ICE_STAFF', 2, 8, 20)
inject_cd('FLORENTINO_SWORD', 4, 2, 20)

with open(r'src/main/resources/weapons.yml', 'w', encoding='utf-8') as f:
    f.write(text)

print("Injected cooldowns into weapons.yml")