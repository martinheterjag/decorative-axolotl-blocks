#!/usr/bin/env python3
"""Generates blockstates, item models, loot tables and lang files for every axolotl glass block.

Run from the repository root: python3 tools/generate_resources.py
Generated folders are wiped and rewritten, so edit this script rather than the JSON files.
"""
import json
import os
import shutil

NS = 'decorative_axolotl_blocks'
R = 'src/main/resources'
A = f'{R}/assets/{NS}'
D = f'{R}/data/{NS}'

# (id, English, Swedish)
VARIANTS = [('lucy', 'Pink', 'rosa'), ('wild', 'Brown', 'brun'), ('gold', 'Gold', 'guldfärgad'),
            ('cyan', 'Cyan', 'turkos'), ('blue', 'Blue', 'blå')]
# (dye id or None for clear glass, English, Swedish glass name)
GLASS = [(None, 'Glass', 'Glas')] + [
    ('white', 'White Stained Glass', 'Vitt glas'), ('orange', 'Orange Stained Glass', 'Orange glas'),
    ('magenta', 'Magenta Stained Glass', 'Magenta glas'), ('light_blue', 'Light Blue Stained Glass', 'Ljusblått glas'),
    ('yellow', 'Yellow Stained Glass', 'Gult glas'), ('lime', 'Lime Stained Glass', 'Limegrönt glas'),
    ('pink', 'Pink Stained Glass', 'Rosa glas'), ('gray', 'Gray Stained Glass', 'Grått glas'),
    ('light_gray', 'Light Gray Stained Glass', 'Ljusgrått glas'), ('cyan', 'Cyan Stained Glass', 'Turkost glas'),
    ('purple', 'Purple Stained Glass', 'Lila glas'), ('blue', 'Blue Stained Glass', 'Blått glas'),
    ('brown', 'Brown Stained Glass', 'Brunt glas'), ('green', 'Green Stained Glass', 'Grönt glas'),
    ('red', 'Red Stained Glass', 'Rött glas'), ('black', 'Black Stained Glass', 'Svart glas')]
DIRECTIONS = ['north', 'south', 'east', 'west']


def write(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w', encoding='utf-8') as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write('\n')


def glass_name(dye):
    return 'glass' if dye is None else f'{dye}_stained_glass'


def loot(name):
    write(f'{D}/loot_table/blocks/{name}.json', {
        'type': 'minecraft:block',
        'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': f'{NS}:{name}'}],
                   'condition': {'type': 'minecraft:survives_explosion'}}],
        'random_sequence': f'{NS}:blocks/{name}'})


def main():
    for folder in [f'{A}/blockstates', f'{A}/items', f'{A}/models', f'{D}/loot_table/blocks']:
        shutil.rmtree(folder, ignore_errors=True)
    en = {f'itemGroup.{NS}': 'Decorative Axolotl Blocks'}
    sv = {f'itemGroup.{NS}': 'Dekorativa axolotlblock'}

    for dye, glass_en, glass_sv in GLASS:
        # The vanilla glass model is reused as is, so the block looks exactly like the glass it was made from.
        model = f'minecraft:block/{glass_name(dye)}'
        for variant, var_en, var_sv in VARIANTS:
            for baby in (False, True):
                name = f'{glass_name(dye)}_with_{"baby_" if baby else ""}{variant}_axolotl'
                write(f'{A}/blockstates/{name}.json',
                      {'variants': {f'facing={d}': {'model': model} for d in DIRECTIONS}})
                special = {'type': f'{NS}:stuffed_axolotl', 'variant': variant}
                if baby:
                    special['baby'] = True
                write(f'{A}/items/{name}.json', {'model': {'type': 'minecraft:composite', 'models': [
                    {'type': 'minecraft:model', 'model': model},
                    {'type': 'minecraft:special', 'base': model, 'model': special}]}})
                loot(name)
                en[f'block.{NS}.{name}'] = f'{glass_en} with {"Baby " if baby else ""}{var_en} Axolotl'
                sv[f'block.{NS}.{name}'] = f'{glass_sv} med {var_sv} {"axolotlunge" if baby else "axolotl"}'

    write(f'{A}/lang/en_us.json', en)
    write(f'{A}/lang/sv_se.json', sv)
    print(f'{len(en) - 1} blocks')


if __name__ == '__main__':
    main()
