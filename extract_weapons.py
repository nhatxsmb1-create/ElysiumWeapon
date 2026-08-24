import json

with open(r'C:\Users\PC\.gemini\antigravity\brain\02375a00-4a51-4100-af2f-1fcbbed41ba4\.system_generated\logs\transcript_full.jsonl', 'r', encoding='utf-8') as f:
    for line in f:
        data = json.loads(line)
        if data.get('step_index') == 186 and data.get('type') == 'GENERIC':
            content = data.get('content', '')
            with open('original_weapons.yml.txt', 'w', encoding='utf-8') as out:
                out.write(content)
            print("Extracted!")
            break
