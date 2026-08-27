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
    
    if current_weapon == "KATANA" and current_node == "passive" and line.strip().startswith("description:"):
        new_lines.append('        description: "Tăng &c+15% ST&7 khi đánh lén."\n')
        continue
    if current_weapon == "KATANA" and current_node == "skill1" and line.strip().startswith("description:"):
        new_lines.append('        description: "Phóng phi dao bóng tối về phía trước gây &c120% ST&7. Nếu trúng đích, lập tức dịch chuyển ra sau lưng kẻ địch."\n')
        continue
    if current_weapon == "KATANA" and current_node == "skill1" and line.strip().startswith("cooldown:"):
        new_lines.append('        cooldown: 6\n')
        continue
    if current_weapon == "KATANA" and current_node == "skill2" and line.strip().startswith("description:"):
        new_lines.append('        description: "Tiến vào trạng thái &8Tàng Hình&7 trong 3s, sau đó xuất hiện chớp nhoáng chém liên tiếp 5 nhát gây &c250% ST&7."\n')
        continue
    if current_weapon == "KATANA" and current_node == "ultimate" and line.strip().startswith("description:"):
        new_lines.append('        description: "Vung kiếm chém ra một luồng kiếm khí bán nguyệt khổng lồ, xuyên thấu mọi mục tiêu trên đường bay gây &c300% ST&7."\n')
        continue
        
    if current_weapon == "HOA_KIEM" and current_node == "skill1" and line.strip().startswith("description:"):
        new_lines.append('        description: "Lướt nhanh về phía trước chém ngang mục tiêu, gây &c160% ST&7. Miễn nhiễm sát thương trong lúc lướt."\n')
        continue
    if current_weapon == "HOA_KIEM" and current_node == "skill2" and line.strip().startswith("description:"):
        new_lines.append('        description: "Xoay người tung ra những nhát kiếm hình lốc xoáy liên tục, quét sạch kẻ địch xung quanh với &c130% ST&7."\n')
        continue
    if current_weapon == "HOA_KIEM" and current_node == "ultimate" and line.strip().startswith("description:"):
        new_lines.append('        description: "Triệu hồi một cơn bão hoa anh đào rực rỡ, liên tục cấu rỉa và làm chậm toàn bộ kẻ địch trong vùng ảnh hưởng."\n')
        continue
        
    if current_weapon == "ICE_STAFF" and current_node == "skill1" and line.strip().startswith("description:"):
        new_lines.append('        description: "Bắn ra một mảnh băng sắc nhọn, gây &c120% ST Phép&7 và làm chậm mục tiêu trong 2s."\n')
        continue
    if current_weapon == "ICE_STAFF" and current_node == "skill2" and line.strip().startswith("description:"):
        new_lines.append('        description: "Triệu hồi trận bão tuyết dữ dội bao phủ khu vực, liên tục gây sát thương phép và &bđóng băng&7 diện rộng."\n')
        continue
    if current_weapon == "ICE_STAFF" and current_node == "ultimate" and line.strip().startswith("description:"):
        new_lines.append('        description: "Giải phóng luồng khí lạnh tối thượng, lập tức &bĐóng Băng&7 toàn bộ kẻ địch xung quanh trong 3s."\n')
        continue

    if current_weapon == "HUNTER_BOW" and current_node == "skill1" and line.strip().startswith("description:"):
        new_lines.append('        description: "Kéo cung cực nhanh bắn ra 3 mũi tên liên tiếp, mỗi mũi gây &c80% ST&7 vật lý."\n')
        continue
    if current_weapon == "HUNTER_BOW" and current_node == "skill2" and line.strip().startswith("description:"):
        new_lines.append('        description: "Bắn ra mũi tên tẩm kịch độc, bào mòn &a5% HP tối đa&7 của kẻ địch mỗi giây trong vòng 5s."\n')
        continue
    if current_weapon == "HUNTER_BOW" and current_node == "ultimate" and line.strip().startswith("description:"):
        new_lines.append('        description: "Bắn một mũi tên tín hiệu lên trời, kéo theo một cơn &cMưa Tên&7 trút xuống vùng chỉ định gây ST liên tục."\n')
        continue
        
    if current_weapon == "FLORENTINO_SWORD" and current_node == "skill1" and line.strip().startswith("description:"):
        new_lines.append('        description: "Phóng ra đóa hoa rực rỡ gây &c100% ST chuẩn&7. Nhặt hoa để hồi nội năng và hồi chiêu."\n')
        continue
    if current_weapon == "FLORENTINO_SWORD" and current_node == "skill2" and line.strip().startswith("description:"):
        new_lines.append('        description: "Thi triển chuỗi 3 nhịp chém liên hoàn cực gắt, sát thương tăng dần theo mỗi nhịp."\n')
        continue
    if current_weapon == "FLORENTINO_SWORD" and current_node == "ultimate" and line.strip().startswith("description:"):
        new_lines.append('        description: "Lướt chớp nhoáng đến mục tiêu chỉ định, miễn nhiễm khống chế và cường hóa toàn bộ đòn đánh."\n')
        continue
    
    new_lines.append(line)

with open(r'src/main/resources/weapons.yml', 'w', encoding='utf-8') as f:
    f.writelines(new_lines)

print("Parsed line by line and fixed!")