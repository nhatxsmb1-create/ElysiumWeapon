import re

with open('src/main/java/dev/elysium/weapon/skill/SkillEngine.java', 'r', encoding='utf-8') as f:
    content = f.read()

# 1. Replace the giant switch block with a clean implementation
pattern_switch = r'switch \(skill\.getId\(\)\) \{.*?default -> player\.sendMessage\(color\("&cKỹ năng chưa được khai báo: " \+ skill\.getId\(\)\)\);\s*\}'
replacement_switch = '''// Lõi phân luồng kỹ năng cũ đã được dọn dẹp.
        // Mọi kỹ năng giờ đây được tách riêng rẽ trong thư mục 'custom' (FlorentinoSkill, Katana, IceStaff, v.v.)
        // Nếu kịch bản lọt vào đây tức là vũ khí chưa có file quản lý riêng biệt!
        // player.sendMessage(color("&cKỹ năng chưa được liên kết với Class: " + skill.getId()));'''
content = re.sub(pattern_switch, replacement_switch, content, flags=re.DOTALL)

# 2. Delete all the specific execute methods (e.g. executeBladeDash... to the end of the class, just keeping color at the bottom)
pattern_methods = r'// ── WARRIOR Skills ────────────────────────────────────────────────────────.*?(?=private String color)'
content = re.sub(pattern_methods, '', content, flags=re.DOTALL)

with open('src/main/java/dev/elysium/weapon/skill/SkillEngine.java', 'w', encoding='utf-8') as f:
    f.write(content)
