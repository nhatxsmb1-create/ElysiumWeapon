import re

with open(r'src/main/resources/weapons.yml', 'r', encoding='utf-8') as f:
    text = f.read()

# Katana Skill 1
text = re.sub(r'(KATANA:.*?skill1:.*?description:).*?\n', r'\g<1> "Phóng phi dao bóng tối về phía trước gây &c120% ST&7. Nếu trúng đích, lập tức dịch chuyển ra sau lưng kẻ địch."\n', text, flags=re.DOTALL)
# Katana Skill 2
text = re.sub(r'(KATANA:.*?skill2:.*?description:).*?\n', r'\g<1> "Tiến vào trạng thái &8Tàng Hình&7 trong 3s, sau đó xuất hiện chớp nhoáng chém liên tiếp 5 nhát gây &c250% ST&7."\n', text, flags=re.DOTALL)
# Katana Ult
text = re.sub(r'(KATANA:.*?ultimate:.*?description:).*?\n', r'\g<1> "Vung kiếm chém ra một luồng kiếm khí bán nguyệt khổng lồ, xuyên thấu mọi mục tiêu trên đường bay gây &c300% ST&7."\n', text, flags=re.DOTALL)

# Hoa Kiem Skill 1
text = re.sub(r'(HOA_KIEM:.*?skill1:.*?description:).*?\n', r'\g<1> "Lướt nhanh về phía trước chém ngang mục tiêu, gây &c160% ST&7. Miễn nhiễm sát thương trong lúc lướt."\n', text, flags=re.DOTALL)
# Hoa Kiem Skill 2
text = re.sub(r'(HOA_KIEM:.*?skill2:.*?description:).*?\n', r'\g<1> "Xoay người tung ra những nhát kiếm hình lốc xoáy liên tục, quét sạch kẻ địch xung quanh với &c130% ST&7."\n', text, flags=re.DOTALL)
# Hoa Kiem Ult
text = re.sub(r'(HOA_KIEM:.*?ultimate:.*?description:).*?\n', r'\g<1> "Triệu hồi một cơn bão hoa anh đào rực rỡ, liên tục cấu rỉa và làm chậm toàn bộ kẻ địch trong vùng ảnh hưởng."\n', text, flags=re.DOTALL)

# Ice Staff Skill 1
text = re.sub(r'(ICE_STAFF:.*?skill1:.*?description:).*?\n', r'\g<1> "Bắn ra một mảnh băng sắc nhọn, gây &c120% ST Phép&7 và làm chậm mục tiêu trong 2s."\n', text, flags=re.DOTALL)
# Ice Staff Skill 2
text = re.sub(r'(ICE_STAFF:.*?skill2:.*?description:).*?\n', r'\g<1> "Triệu hồi trận bão tuyết dữ dội bao phủ khu vực, liên tục gây sát thương phép và &bđóng băng&7 diện rộng."\n', text, flags=re.DOTALL)
# Ice Staff Ult
text = re.sub(r'(ICE_STAFF:.*?ultimate:.*?description:).*?\n', r'\g<1> "Giải phóng luồng khí lạnh tối thượng, lập tức &bĐóng Băng&7 toàn bộ kẻ địch xung quanh trong 3s."\n', text, flags=re.DOTALL)

# Hunter Bow Skill 1
text = re.sub(r'(HUNTER_BOW:.*?skill1:.*?description:).*?\n', r'\g<1> "Kéo cung cực nhanh bắn ra 3 mũi tên liên tiếp, mỗi mũi gây &c80% ST&7 vật lý."\n', text, flags=re.DOTALL)
# Hunter Bow Skill 2
text = re.sub(r'(HUNTER_BOW:.*?skill2:.*?description:).*?\n', r'\g<1> "Bắn ra mũi tên tẩm kịch độc, bào mòn &a5% HP tối đa&7 của kẻ địch mỗi giây trong vòng 5s."\n', text, flags=re.DOTALL)
# Hunter Bow Ult
text = re.sub(r'(HUNTER_BOW:.*?ultimate:.*?description:).*?\n', r'\g<1> "Bắn một mũi tên tín hiệu lên trời, kéo theo một cơn &cMưa Tên&7 trút xuống vùng chỉ định gây ST liên tục."\n', text, flags=re.DOTALL)

# Florentino Skill 1
text = re.sub(r'(FLORENTINO_SWORD:.*?skill1:.*?description:).*?\n', r'\g<1> "Phóng ra đóa hoa rực rỡ gây &c100% ST chuẩn&7. Nhặt hoa để hồi nội năng và hồi chiêu."\n', text, flags=re.DOTALL)
# Florentino Skill 2
text = re.sub(r'(FLORENTINO_SWORD:.*?skill2:.*?description:).*?\n', r'\g<1> "Thi triển chuỗi 3 nhịp chém liên hoàn cực gắt, sát thương tăng dần theo mỗi nhịp."\n', text, flags=re.DOTALL)
# Florentino Ult
text = re.sub(r'(FLORENTINO_SWORD:.*?ultimate:.*?description:).*?\n', r'\g<1> "Lướt chớp nhoáng đến mục tiêu chỉ định, miễn nhiễm khống chế và cường hóa toàn bộ đòn đánh."\n', text, flags=re.DOTALL)

with open(r'src/main/resources/weapons.yml', 'w', encoding='utf-8') as f:
    f.write(text)

print("Updated weapon descriptions!")