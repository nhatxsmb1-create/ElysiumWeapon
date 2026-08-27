import re

with open(r'src/main/resources/weapons.yml', 'r', encoding='utf-8') as f:
    text = f.read()

# Replace HOA_KIEM
text = re.sub(r'(HOA_KIEM:.*?mana-cost-skill1:\s*)\d+', r'\g<1>5', text, flags=re.DOTALL)
text = re.sub(r'(HOA_KIEM:.*?mana-cost-skill2:\s*)\d+', r'\g<1>15', text, flags=re.DOTALL)
text = re.sub(r'(HOA_KIEM:.*?mana-cost-ultimate:\s*)\d+', r'\g<1>35', text, flags=re.DOTALL)

# Replace DRAGON_GREATSWORD
text = re.sub(r'(DRAGON_GREATSWORD:.*?mana-cost-skill1:\s*)\d+', r'\g<1>10', text, flags=re.DOTALL)
text = re.sub(r'(DRAGON_GREATSWORD:.*?mana-cost-skill2:\s*)\d+', r'\g<1>20', text, flags=re.DOTALL)
text = re.sub(r'(DRAGON_GREATSWORD:.*?mana-cost-ultimate:\s*)\d+', r'\g<1>45', text, flags=re.DOTALL)

# Replace KATANA
text = re.sub(r'(KATANA:.*?mana-cost-skill1:\s*)\d+', r'\g<1>5', text, flags=re.DOTALL)
text = re.sub(r'(KATANA:.*?mana-cost-skill2:\s*)\d+', r'\g<1>20', text, flags=re.DOTALL)
text = re.sub(r'(KATANA:.*?mana-cost-ultimate:\s*)\d+', r'\g<1>50', text, flags=re.DOTALL)

# Replace HUNTER_BOW
text = re.sub(r'(HUNTER_BOW:.*?mana-cost-skill1:\s*)\d+', r'\g<1>10', text, flags=re.DOTALL)
text = re.sub(r'(HUNTER_BOW:.*?mana-cost-skill2:\s*)\d+', r'\g<1>20', text, flags=re.DOTALL)
text = re.sub(r'(HUNTER_BOW:.*?mana-cost-ultimate:\s*)\d+', r'\g<1>60', text, flags=re.DOTALL)

# Replace ICE_STAFF
text = re.sub(r'(ICE_STAFF:.*?mana-cost-skill1:\s*)\d+', r'\g<1>25', text, flags=re.DOTALL)
text = re.sub(r'(ICE_STAFF:.*?mana-cost-skill2:\s*)\d+', r'\g<1>60', text, flags=re.DOTALL)
text = re.sub(r'(ICE_STAFF:.*?mana-cost-ultimate:\s*)\d+', r'\g<1>120', text, flags=re.DOTALL)

with open(r'src/main/resources/weapons.yml', 'w', encoding='utf-8') as f:
    f.write(text)

print("Balanced Mana Costs perfectly!")