import re

with open(r'src/main/resources/weapons.yml', 'r', encoding='utf-8') as f:
    text = f.read()

# Update HOA_KIEM
text = text.replace('mana-cost-skill1: 8', 'mana-cost-skill1: 10')
text = text.replace('mana-cost-skill2: 15', 'mana-cost-skill2: 25')
text = text.replace('mana-cost-ultimate: 30', 'mana-cost-ultimate: 50')

# Update KATANA
katana_old_lore = '''    lore:
      - "&7🩸 Thanh kiếm sắc lẹm trong đêm tối."
    base-damage: 25.0
    base-speed: 2.2
    mana-cost-skill1: 0
    mana-cost-skill2: 0
    mana-cost-ultimate: 0'''

katana_new_lore = '''    lore:
      - "&7🩸 Thanh kiếm sắc lẹm trong đêm tối."
      - "&7Tốc độ vung kiếm nhanh như chớp."
      - ""
      - "&6❖ &eChỉ số:"
      - "  &7▪ ST: &c25.0  &7| Tốc: &f2.2"
      - "  &7▪ Chí Mạng: &c+15%"
    base-damage: 25.0
    base-speed: 2.2
    mana-cost-skill1: 5
    mana-cost-skill2: 30
    mana-cost-ultimate: 60'''
text = text.replace(katana_old_lore, katana_new_lore)

# Update ICE_STAFF
icestaff_old_mana = '''    mana-cost-skill1: 15
    mana-cost-skill2: 30
    mana-cost-ultimate: 100'''
icestaff_new_mana = '''    mana-cost-skill1: 15
    mana-cost-skill2: 40
    mana-cost-ultimate: 80'''
text = text.replace(icestaff_old_mana, icestaff_new_mana)

# Update HUNTER_BOW
bow_old_mana = '''    mana-cost-skill1: 5
    mana-cost-skill2: 20
    mana-cost-ultimate: 80'''
bow_new_mana = '''    mana-cost-skill1: 10
    mana-cost-skill2: 25
    mana-cost-ultimate: 60'''
text = text.replace(bow_old_mana, bow_new_mana)

# Update DRAGON_GREATSWORD
dragon_old_mana = '''    mana-cost-skill1: 0
    mana-cost-skill2: 0
    mana-cost-ultimate: 0'''
dragon_new_mana = '''    mana-cost-skill1: 20
    mana-cost-skill2: 35
    mana-cost-ultimate: 70'''
text = text.replace(dragon_old_mana, dragon_new_mana)

with open(r'src/main/resources/weapons.yml', 'w', encoding='utf-8') as f:
    f.write(text)

print("weapons.yml updated!")