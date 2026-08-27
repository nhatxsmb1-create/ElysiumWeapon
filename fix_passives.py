import re

with open(r'src/main/resources/weapons.yml', 'r', encoding='utf-8') as f:
    lines = f.readlines()

new_lines = []
current_weapon = None
current_node = None

for line in lines:
    if line.startswith("  ") and not line.startswith("   ") and ":" in line:
        current_weapon = line.strip().split(":")[0]
    elif line.startswith("    ") and not line.startswith("     ") and ":" in line:
        current_node = line.strip().split(":")[0]
    
    if current_weapon == "HOA_KIEM" and current_node == "passive" and line.strip().startswith("description:"):
        new_lines.append('        description: "Mỗi lần hạ gục mục tiêu giúp tăng &c+5% Sát thương&7, cộng dồn vô hạn."\n')
        continue
    if current_weapon == "ICE_STAFF" and current_node == "passive" and line.strip().startswith("description:"):
        new_lines.append('        description: "Mọi đòn đánh phép gây Làm Chậm 10% trong 2s."\n')
        continue
    if current_weapon == "HUNTER_BOW" and current_node == "passive" and line.strip().startswith("description:"):
        new_lines.append('        description: "Khoảng cách càng xa, ST càng lớn (tối đa +50%)."\n')
        continue
    if current_weapon == "FLORENTINO_SWORD" and current_node == "passive" and line.strip().startswith("description:"):
        new_lines.append('        description: "Nhặt hoa: Hồi &a8% HP&7, &e-1.5s CD C1&7."\n')
        continue
    if current_weapon == "DRAGON_GREATSWORD" and current_node == "passive" and line.strip().startswith("description:"):
        new_lines.append('        description: "Đòn đánh thường đánh lan &c50% ST&7 ra xung quanh. Chịu sát thương giúp tăng &c5% ST&7 đòn tiếp theo (Cộng dồn 10 lần)."\n')
        continue

    new_lines.append(line)

with open(r'src/main/resources/weapons.yml', 'w', encoding='utf-8') as f:
    f.writelines(new_lines)

print("Fixed the remaining passives!")