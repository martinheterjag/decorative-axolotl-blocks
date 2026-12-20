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
    for folder in [f'{A}/blockstates', f'{A}/items', f'{A}/models', f'{D}/loot_table/blocks', f'{D}/recipe',
                   f'{R}/data/minecraft/tags/block', f'{R}/data/minecraft/tags/item', f'{A}/equipment',
                   f'{R}/assets/minecraft/atlases']:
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

    axolotl_statues(en, sv)
    axolotl_vehicles(en, sv)
    axolotl_clothing(en, sv)
    axolotl_head_blocks(en, sv)

    write(f'{A}/lang/en_us.json', en)
    write(f'{A}/lang/sv_se.json', sv)
    print(f'{len(en) - 1} blocks')


# (block id, metal block, English name, Swedish name, vanilla tool tier tag of the metal block)
STATUES = [
    ('golden_axolotl_statue', 'gold_block', 'Golden Axolotl Statue', 'Gyllene axolotlstaty', 'needs_iron_tool'),
    ('iron_axolotl_statue', 'iron_block', 'Iron Axolotl Statue', 'Axolotlstaty i järn', 'needs_stone_tool'),
    ('copper_axolotl_statue', 'copper_block', 'Copper Axolotl Statue', 'Axolotlstaty i koppar', 'needs_stone_tool'),
]


def axolotl_statues(en, sv):
    """Statues: a one block quartz pedestal (block model), with the axolotl drawn on top by a block entity renderer."""
    # The quartz pedestal, smooth quartz with chiseled quartz bands at top and bottom.
    pedestal = f'{NS}:block/axolotl_statue_pedestal'
    chiseled = lambda v: {'uv': v, 'texture': '#chiseled'}
    smooth = lambda v: {'uv': v, 'texture': '#smooth'}
    write(f'{A}/models/block/axolotl_statue_pedestal.json', {
        'parent': 'minecraft:block/block',
        'textures': {'particle': 'minecraft:block/quartz_block_bottom', 'smooth': 'minecraft:block/quartz_block_bottom',
                     'chiseled': 'minecraft:block/chiseled_quartz_block', 'chiseled_end': 'minecraft:block/chiseled_quartz_block_top'},
        'elements': [
            {'from': [0, 0, 0], 'to': [16, 3, 16], 'faces': {
                'down': {'uv': [0, 0, 16, 16], 'texture': '#chiseled_end', 'cullface': 'down'},
                **{d: {**chiseled([0, 13, 16, 16]), 'cullface': d} for d in DIRECTIONS}}},
            {'from': [0, 3, 0], 'to': [16, 13, 16], 'faces': {
                **{d: {**smooth([0, 3, 16, 13]), 'cullface': d} for d in DIRECTIONS}}},
            {'from': [0, 13, 0], 'to': [16, 16, 16], 'faces': {
                'up': {**smooth([0, 0, 16, 16]), 'cullface': 'up'},
                **{d: {**chiseled([0, 0, 16, 3]), 'cullface': d} for d in DIRECTIONS}}},
        ]})
    tool_tags = {'mineable/pickaxe': []}
    for name, metal, en_name, sv_name, tier in STATUES:
        material = name.split('_')[0].replace('golden', 'gold')
        # Head, body and tail parts: invisible (the axolotl is drawn by a block entity renderer); only used for breaking particles.
        write(f'{A}/models/block/{name}.json', {'textures': {'particle': f'minecraft:block/{metal}'}})
        write(f'{A}/blockstates/{name}.json', {'multipart': [
            {'when': {'part': 'pedestal'}, 'apply': {'model': pedestal}},
            {'when': {'part': 'head|body|tail'}, 'apply': {'model': f'{NS}:block/{name}'}}]})
        write(f'{A}/items/{name}.json', {'model': {
            'type': 'minecraft:special', 'base': f'minecraft:block/{metal}',
            'model': {'type': f'{NS}:axolotl_statue', 'material': material}}})
        # Drops are handled in code (one statue for the whole statue), so there is no loot table.
        write(f'{D}/recipe/{name}.json', {
            'type': 'minecraft:crafting_shaped', 'category': 'building',
            'key': {'M': f'minecraft:{metal}', 'A': 'minecraft:axolotl_bucket'},
            'pattern': ['MMM', 'MAM', 'MMM'],
            'result': {'id': f'{NS}:{name}'}})
        # Mined like its metal block: pickaxe of the same tier.
        tool_tags['mineable/pickaxe'].append(f'{NS}:{name}')
        tool_tags.setdefault(tier, []).append(f'{NS}:{name}')
        en[f'block.{NS}.{name}'] = en_name
        sv[f'block.{NS}.{name}'] = sv_name
    for tag, values in tool_tags.items():
        write(f'{R}/data/minecraft/tags/block/{tag}.json', {'replace': False, 'values': values})


# Tint for the vehicle item icons, multiplied with the vanilla minecart and birch boat sprites.
VARIANT_TINTS = {'lucy': 0xFFB7D5, 'wild': 0xB0876A, 'gold': 0xFFD25A, 'cyan': 0xD8F4FA, 'blue': 0x7E8FFF}


def axolotl_vehicles(en, sv):
    """Axolotl minecarts and boats: entities drawn in code, items use a tinted vanilla sprite."""
    for kind, sprite, en_kind, sv_kind in [('minecart', 'minecraft:item/minecart', 'Minecart', 'gruvvagn'),
                                           ('boat', 'minecraft:item/birch_boat', 'Boat', 'båt')]:
        write(f'{A}/models/item/axolotl_{kind}.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': sprite}})
        for variant, colour_en, colour_sv in VARIANTS:
            name = f'{variant}_axolotl_{kind}'
            write(f'{A}/items/{name}.json', {'model': {
                'type': 'minecraft:model', 'model': f'{NS}:item/axolotl_{kind}',
                'tints': [{'type': 'minecraft:constant', 'value': VARIANT_TINTS[variant]}]}})
            for prefix in ['item', 'entity']:
                en[f'{prefix}.{NS}.{name}'] = f'{colour_en} Axolotl {en_kind}'
                sv[f'{prefix}.{NS}.{name}'] = f'Axolotl{sv_kind} ({colour_sv})'


# (piece, leather armour item, English, Swedish, item tag, icon tint: None for the axolotl colour, or a colour)
CLOTHING = [
    ('hood', 'leather_helmet', 'Hood', 'huva', 'head_armor', None),
    ('sweater', 'leather_chestplate', 'Sweater', 'tröja', 'chest_armor', 0x6FBF4A),
    ('pants', 'leather_leggings', 'Pants', 'byxor', 'leg_armor', 0x6FBF4A),
    ('slippers', 'leather_boots', 'Slippers', 'tofflor', 'foot_armor', None),
]


def axolotl_clothing(en, sv):
    """Axolotl clothing: one recipe per piece (the colour comes from the bucket), items, equipment assets, tags."""
    for variant, _, _ in VARIANTS:
        # Sweaters and pants are drawn by vanilla with these generated textures; hoods and slippers by the mod.
        layer = [{'texture': f'{NS}:{variant}_axolotl'}]
        write(f'{A}/equipment/{variant}_axolotl.json', {'layers': {'humanoid': layer, 'humanoid_leggings': layer}})
    freeze_immune = []
    for piece, leather, en_piece, sv_piece, tag, tint in CLOTHING:
        write(f'{D}/recipe/axolotl_{piece}.json', {
            'type': f'{NS}:axolotl_clothing', 'base': f'minecraft:{leather}', 'piece': piece})
        write(f'{A}/models/item/axolotl_{piece}.json', {'parent': 'minecraft:item/generated', 'textures': {
            'layer0': f'minecraft:item/{leather}', 'layer1': f'minecraft:item/{leather}_overlay'}})
        names = []
        for variant, colour_en, colour_sv in VARIANTS:
            name = f'{variant}_axolotl_{piece}'
            names.append(f'{NS}:{name}')
            colour = VARIANT_TINTS[variant] if tint is None else tint
            write(f'{A}/items/{name}.json', {'model': {
                'type': 'minecraft:model', 'model': f'{NS}:item/axolotl_{piece}',
                'tints': [{'type': 'minecraft:constant', 'value': colour}, {'type': 'minecraft:constant', 'value': 0xFFFFFF}]}})
            en[f'item.{NS}.{name}'] = f'{colour_en} Axolotl {en_piece}'
            sv[f'item.{NS}.{name}'] = f'Axolotl{sv_piece} ({colour_sv})'
        # Armour tags make them enchantable like armour; like leather, they keep powder snow from freezing you.
        write(f'{R}/data/minecraft/tags/item/{tag}.json', {'replace': False, 'values': names})
        freeze_immune += names
    write(f'{R}/data/minecraft/tags/item/freeze_immune_wearables.json', {'replace': False, 'values': freeze_immune})


def axolotl_head_blocks(en, sv):
    """Full axolotl head blocks with the gills sticking out, textured straight from the axolotl textures.

    The axolotl textures are added to the block atlas, so the block models can use them. Model UVs run
    0..16 over the whole 64x64 texture, so a texture pixel is a quarter of a UV unit. The head cube in
    the axolotl texture is 8x5x5 at offset (0, 1); its faces are stretched over the whole block.
    """
    write(f'{R}/assets/minecraft/atlases/blocks.json', {'sources': [
        {'type': 'minecraft:single', 'resource': f'minecraft:entity/axolotl/axolotl_{variant}'} for variant, _, _ in VARIANTS]})

    def uv(u0, v0, u1, v1):
        return [u0 / 4, v0 / 4, u1 / 4, v1 / 4]

    def gill(frm, to, area):
        # Flat gill, textured on the front; the back shows the same picture mirrored, as on the axolotl.
        u0, v0, u1, v1 = area
        return {'from': frm, 'to': to, 'shade': True, 'faces': {
            'north': {'uv': uv(u0, v0, u1, v1), 'texture': '#axolotl'},
            'south': {'uv': uv(u1, v0, u0, v1), 'texture': '#axolotl'}}}

    # Gills sit 1 axolotl pixel in front of the back of the head (3.2 block pixels), at twice their size.
    gill_z = 16 - 3.2
    elements = [
        {'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': {
            'north': {'uv': uv(5, 6, 13, 11), 'texture': '#axolotl', 'cullface': 'north'},
            'south': {'uv': uv(18, 6, 26, 11), 'texture': '#axolotl', 'cullface': 'south'},
            'west': {'uv': uv(0, 6, 5, 11), 'texture': '#axolotl', 'cullface': 'west'},
            'east': {'uv': uv(13, 6, 18, 11), 'texture': '#axolotl', 'cullface': 'east'},
            'up': {'uv': uv(5, 1, 13, 6), 'texture': '#axolotl', 'cullface': 'up'},
            'down': {'uv': uv(13, 1, 21, 6), 'texture': '#axolotl', 'cullface': 'down'}}},
        gill([0, 16, gill_z], [16, 22, gill_z], (3, 37, 11, 40)),
        gill([-6, 0, gill_z], [0, 22.4, gill_z], (0, 40, 3, 47)),
        gill([16, 0, gill_z], [22, 22.4, gill_z], (11, 40, 14, 47)),
    ]
    rotations = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
    for variant, colour_en, colour_sv in VARIANTS:
        name = f'{variant}_axolotl_head_block'
        write(f'{A}/models/block/{name}.json', {
            'parent': 'minecraft:block/block',
            'textures': {'axolotl': f'minecraft:entity/axolotl/axolotl_{variant}', 'particle': f'minecraft:entity/axolotl/axolotl_{variant}'},
            'elements': elements})
        write(f'{A}/blockstates/{name}.json', {'variants': {
            f'facing={facing}': ({'model': f'{NS}:block/{name}', 'y': y} if y else {'model': f'{NS}:block/{name}'})
            for facing, y in rotations.items()}})
        write(f'{A}/items/{name}.json', {'model': {'type': 'minecraft:model', 'model': f'{NS}:block/{name}'}})
        loot(name)
        en[f'block.{NS}.{name}'] = f'{colour_en} Axolotl Head Block'
        sv[f'block.{NS}.{name}'] = f'Axolotlhuvudblock ({colour_sv})'
    write(f'{D}/recipe/axolotl_head_blocks.json', {'type': f'{NS}:axolotl_head_blocks', 'wool': 'minecraft:white_wool'})


if __name__ == '__main__':
    main()
