import re

with open(r'src/main/resources/weapons.yml', 'r', encoding='utf-8') as f:
    text = f.read()

text = text.replace('        description:', '      description:')

with open(r'src/main/resources/weapons.yml', 'w', encoding='utf-8') as f:
    f.write(text)

print("Fixed indentation!")