import re

with open(r'src/main/resources/weapons.yml', 'r', encoding='utf-8') as f:
    text = f.read()

def update_desc(weapon_id, node, new_desc):
    global text
    # node can be 'passive', 'skill1', 'skill2', 'ultimate'
    # Find the weapon block
    pattern = r'(\n  ' + weapon_id + r':.*?)\n  [A-Z_]+:'
    # Actually, let's just find the specific node within the weapon
    # The node is exactly "    node:\n"
    search_str = f"  {weapon_id}:"
    start_idx = text.find(search_str)
    if start_idx == -1: return
    
    # Find next weapon to bound the search
    next_idx = text.find("\n  ", start_idx + 10)
    if next_idx == -1: next_idx = len(text)
    
    weapon_chunk = text[start_idx:next_idx]
    
    node_str = f"\n    {node}:"
    node_idx = weapon_chunk.find(node_str)
    if node_idx == -1: return
    
    desc_idx = weapon_chunk.find("\n      description:", node_idx)
    if desc_idx == -1: return
    
    end_desc = weapon_chunk.find("\n", desc_idx + 1)
    
    new_chunk = weapon_chunk[:desc_idx] + f'\n      description: "{new_desc}"' + weapon_chunk[end_desc:]
    
    text = text[:start_idx] + new_chunk + text[next_idx:]

def update_cd(weapon_id, node, new_cd):
    global text
    search_str = f"  {weapon_id}:"
    start_idx = text.find(search_str)
    if start_idx == -1: return
    next_idx = text.find("\n  ", start_idx + 10)
    if next_idx == -1: next_idx = len(text)
    
    weapon_chunk = text[start_idx:next_idx]
    
    node_str = f"\n    {node}:"
    node_idx = weapon_chunk.find(node_str)
    if node_idx == -1: return
    
    cd_idx = weapon_chunk.find("\n      cooldown:", node_idx)
    if cd_idx == -1: return
    
    end_cd = weapon_chunk.find("\n", cd_idx + 1)
    
    new_chunk = weapon_chunk[:cd_idx] + f'\n      cooldown: {new_cd}' + weapon_chunk[end_cd:]
    
    text = text[:start_idx] + new_chunk + text[next_idx:]


# RESTORE PASSIVES
update_desc('KATANA', 'passive', 'Tăng &c+15% ST&7 khi đánh lén.')
update_desc('HOA_KIEM', 'passive', 'Mỗi lần hạ gục mục tiêu giúp tăng &c+5% Sát thương&7, cộng dồn vô hạn.')
update_desc('ICE_STAFF', 'passive', 'Mọi đòn đánh phép gây Làm Chậm 10% trong 2s.')
update_desc('HUNTER_BOW', 'passive', 'Khoảng cách càng xa, ST càng lớn (tối đa +50%).')
update_desc('FLORENTINO_SWORD', 'passive', 'Nhặt hoa: Hồi &a8% HP&7, &e-1.5s CD C1&7.')
update_desc('DRAGON_GREATSWORD', 'passive', 'Đòn đánh thường đánh lan &c50% ST&7 ra xung quanh. Chịu sát thương giúp tăng &c5% ST&7 đòn tiếp theo (Cộng dồn 10 lần).')

# FIX SKILLS
update_desc('KATANA', 'skill1', 'Phóng phi dao bóng tối về phía trước gây &c120% ST&7. Nếu trúng đích, lập tức dịch chuyển ra sau lưng kẻ địch.')
update_desc('KATANA', 'skill2', 'Tiến vào trạng thái &8Tàng Hình&7 trong 3s, sau đó xuất hiện chớp nhoáng chém liên tiếp 5 nhát gây &c250% ST&7.')
update_desc('KATANA', 'ultimate', 'Vung kiếm chém ra một luồng kiếm khí bán nguyệt khổng lồ, xuyên thấu mọi mục tiêu trên đường bay gây &c300% ST&7.')

update_desc('HOA_KIEM', 'skill1', 'Lướt nhanh về phía trước chém ngang mục tiêu, gây &c160% ST&7. Miễn nhiễm sát thương trong lúc lướt.')
update_desc('HOA_KIEM', 'skill2', 'Xoay người tung ra những nhát kiếm hình lốc xoáy liên tục, quét sạch kẻ địch xung quanh với &c130% ST&7.')
update_desc('HOA_KIEM', 'ultimate', 'Triệu hồi một cơn bão hoa anh đào rực rỡ, liên tục cấu rỉa và làm chậm toàn bộ kẻ địch trong vùng ảnh hưởng.')

update_desc('ICE_STAFF', 'skill1', 'Bắn ra một mảnh băng sắc nhọn, gây &c120% ST Phép&7 và làm chậm mục tiêu trong 2s.')
update_desc('ICE_STAFF', 'skill2', 'Triệu hồi trận bão tuyết dữ dội bao phủ khu vực, liên tục gây sát thương phép và &bđóng băng&7 diện rộng.')
update_desc('ICE_STAFF', 'ultimate', 'Giải phóng luồng khí lạnh tối thượng, lập tức &bĐóng Băng&7 toàn bộ kẻ địch xung quanh trong 3s.')

update_desc('HUNTER_BOW', 'skill1', 'Kéo cung cực nhanh bắn ra 3 mũi tên liên tiếp, mỗi mũi gây &c80% ST&7 vật lý.')
update_desc('HUNTER_BOW', 'skill2', 'Bắn ra mũi tên tẩm kịch độc, bào mòn &a5% HP tối đa&7 của kẻ địch mỗi giây trong vòng 5s.')
update_desc('HUNTER_BOW', 'ultimate', 'Bắn một mũi tên tín hiệu lên trời, kéo theo một cơn &cMưa Tên&7 trút xuống vùng chỉ định gây ST liên tục.')

update_desc('FLORENTINO_SWORD', 'skill1', 'Phóng ra đóa hoa rực rỡ gây &c100% ST chuẩn&7. Nhặt hoa để hồi nội năng và hồi chiêu.')
update_desc('FLORENTINO_SWORD', 'skill2', 'Thi triển chuỗi 3 nhịp chém liên hoàn cực gắt, sát thương tăng dần theo mỗi nhịp.')
update_desc('FLORENTINO_SWORD', 'ultimate', 'Lướt chớp nhoáng đến mục tiêu chỉ định, miễn nhiễm khống chế và cường hóa toàn bộ đòn đánh.')

# FIX KATANA CD TO 6 SECONDS
update_cd('KATANA', 'skill1', 6)

with open(r'src/main/resources/weapons.yml', 'w', encoding='utf-8') as f:
    f.write(text)

print("Properly fixed weapons.yml!")