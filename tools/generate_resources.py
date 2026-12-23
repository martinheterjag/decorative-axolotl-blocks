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
    axolotl_head_stairs_and_slabs(en, sv)
    axolotl_beds(en, sv)
    axolotl_cushions(en, sv)
    axolotl_chests(en, sv)
    axolotl_lanterns(en, sv)
    potted_axolotls(en, sv)
    chiseled_stone(en, sv)
    chiseled_sandstone(en, sv)
    axocactus(en, sv)
    axolotl_dimension(en, sv)
    axolotl_mobs(en, sv)
    motion_blocking_tag()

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
    # Lanterns are mined with a pickaxe too.
    tool_tags['mineable/pickaxe'] += [f'{NS}:{name}' for name, _, _, _ in lantern_blocks()]
    tool_tags['mineable/pickaxe'] += [f'{NS}:{CHISELED_STONE}', f'{NS}:{CHISELED_SANDSTONE}']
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
        {'type': 'minecraft:single', 'resource': f'minecraft:entity/axolotl/axolotl_{variant}{age}'}
        for variant, _, _ in VARIANTS for age in ('', '_baby')]})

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


def bed_frame(part):
    """A vanilla bed half (as in minecraft:block/template_bed_head/_foot) with a dyeable blanket.

    The mattress is split into the blanket (top and the upper 4 pixels of the sides, tint index 0)
    and the wooden frame below it, which keeps its colour. On the head half the pillow is laid on
    top again without tint, so it stays white.
    """
    elements = json.loads(json.dumps(BED_FRAME[part]))
    mattress = elements[0]
    blanket = {'from': [0, 5, 0], 'to': [16, 9, 16], 'faces': {}}
    frame = {'from': [0, 3, 0], 'to': [16, 5, 16], 'faces': {}}
    for face, data in mattress['faces'].items():
        if face == 'up':
            blanket['faces'][face] = dict(data, tintindex=0)
        elif face == 'down':
            frame['faces'][face] = data
        else:
            u0, v0, u1, v1 = data['uv']
            frame['faces'][face] = dict(data, uv=[u0, 11, u1, 13])
            upper = dict(data, uv=[u0, 7, u1, 11])
            # The headboard is wood all the way up.
            if data['texture'] != '#north':
                upper['tintindex'] = 0
            blanket['faces'][face] = upper
    elements[0:1] = [blanket, frame]
    if part == 'head':
        elements.append({'from': [2, 9.01, 1], 'to': [14, 9.01, 7], 'faces': {'up': {'uv': [2, 1, 14, 7], 'texture': '#up'}}})
    return elements


# Blanket colours: each axolotl's complementary colour (the opposite hue on the colour wheel),
# softened to a pastel so the axolotl stands out without clashing. Keep in step with AxolotlBedColors.java.
BLANKET_COLOURS = {
    'lucy': 0x9FD8B8,   # pink axolotl, mint green blanket
    'wild': 0x7FA7C9,   # brown axolotl, steel blue blanket
    'gold': 0xA49AD8,   # yellow axolotl, lavender blanket
    'cyan': 0xF0A58F,   # pale blue axolotl, coral blanket
    'blue': 0xE8C866,   # blue axolotl, butter yellow blanket
}


BED_FRAME = {"head": [{"from": [0, 3, 0], "to": [16, 9, 16], "faces": {"down": {"uv": [0, 0, 16, 16], "texture": "#down"}, "up": {"uv": [0, 0, 16, 16], "texture": "#up"}, "north": {"uv": [0, 7, 16, 13], "texture": "#north", "cullface": "north"}, "west": {"uv": [0, 7, 16, 13], "texture": "#west", "cullface": "west"}, "east": {"uv": [0, 7, 16, 13], "texture": "#east", "cullface": "east"}}}, {"from": [0, 0, 0], "to": [3, 3, 3], "faces": {"down": {"uv": [6, 13, 9, 16], "texture": "#west", "cullface": "down"}, "north": {"uv": [13, 13, 16, 16], "texture": "#north", "cullface": "north"}, "south": {"uv": [3, 13, 6, 16], "texture": "#west"}, "west": {"uv": [0, 13, 3, 16], "texture": "#west", "cullface": "west"}, "east": {"uv": [10, 13, 13, 16], "texture": "#north"}}}, {"from": [13, 0, 0], "to": [16, 3, 3], "faces": {"down": {"uv": [7, 13, 10, 16], "texture": "#east", "cullface": "down"}, "north": {"uv": [0, 13, 3, 16], "texture": "#north", "cullface": "north"}, "south": {"uv": [10, 13, 13, 16], "texture": "#east"}, "west": {"uv": [3, 13, 6, 16], "texture": "#north"}, "east": {"uv": [13, 13, 16, 16], "texture": "#east", "cullface": "east"}}}], "foot": [{"from": [0, 3, 0], "to": [16, 9, 16], "faces": {"down": {"uv": [0, 0, 16, 16], "texture": "#down"}, "up": {"uv": [0, 0, 16, 16], "texture": "#up"}, "south": {"uv": [0, 7, 16, 13], "texture": "#south", "cullface": "south"}, "west": {"uv": [0, 7, 16, 13], "texture": "#west", "cullface": "west"}, "east": {"uv": [0, 7, 16, 13], "texture": "#east", "cullface": "east"}}}, {"from": [0, 0, 13], "to": [3, 3, 16], "faces": {"down": {"uv": [7, 13, 10, 16], "texture": "#west", "cullface": "down"}, "north": {"uv": [10, 13, 13, 16], "texture": "#west"}, "south": {"uv": [0, 13, 3, 16], "texture": "#south", "cullface": "south"}, "west": {"uv": [13, 13, 16, 16], "texture": "#west", "cullface": "west"}, "east": {"uv": [3, 13, 6, 16], "texture": "#south"}}}, {"from": [13, 0, 13], "to": [16, 3, 16], "faces": {"down": {"uv": [6, 13, 9, 16], "texture": "#east", "cullface": "down"}, "north": {"uv": [3, 13, 6, 16], "texture": "#east"}, "south": {"uv": [13, 13, 16, 16], "texture": "#south", "cullface": "south"}, "west": {"uv": [10, 13, 13, 16], "texture": "#south"}, "east": {"uv": [0, 13, 3, 16], "texture": "#east", "cullface": "east"}}}]}


def flat(x0, z0, x1, z1, uv, y=9.02, rotation=0, both=False, scale=4):
    """A flat picture lying on the bed, its texture top towards the headboard. uv in texture pixels."""
    u0, v0, u1, v1 = (c * 16 / (scale * 16) for c in uv)
    face = {'uv': [u0, v0, u1, v1], 'texture': '#axolotl'}
    if rotation:
        face['rotation'] = rotation
    faces = {'up': face}
    if both:
        faces['down'] = dict(face)
    return {'from': [x0, y, z0], 'to': [x1, y, z1], 'shade': True, 'faces': faces}


def big_axolotl(part):
    """One grown-up axolotl lying on the bed, looking up at you from the pillow (texture 64x64, scale 1.5)."""
    if part == 'head':
        body_v = 11 + 10 * 4.5 / 14.5
        return [
            flat(2, 0, 14, 4.5, (3, 37, 11, 40)),                      # top gills, over the headboard end
            flat(-2.5, 0.5, 2, 11, (0, 40, 3, 47), both=True),         # side gills, sticking out over the edges
            flat(14, 0.5, 18.5, 11, (11, 40, 14, 47), both=True),
            flat(2, 4, 14, 11.5, (5, 6, 13, 11), y=9.04),               # the face, on the pillow
            flat(2, 11.5, 14, 16, (10, 11, 18, body_v)),                # back
            flat(-2.5, 12, 2, 15.5, (2, 13, 5, 18), rotation=90, both=True),   # front legs
            flat(14, 12, 18.5, 15.5, (2, 13, 5, 18), rotation=270, both=True),
        ]
    body_v = 11 + 10 * 4.5 / 14.5
    return [
        flat(2, 0, 14, 10, (10, body_v, 18, 21)),                      # rest of the back
        flat(-2.5, 6, 2, 9.5, (2, 13, 5, 18), rotation=90, both=True),     # hind legs
        flat(14, 6, 18.5, 9.5, (2, 13, 5, 18), rotation=270, both=True),
        # The tail lies on the blanket and hangs over the foot end of the bed.
        # In the axolotl texture the tail's right end (u 14) is at the body and its left end (u 2) the tip.
        flat(4.5, 10, 11.5, 16, (14, 31, 8, 36), rotation=90),
        {'from': [4.5, 3, 16.02], 'to': [11.5, 9, 16.02], 'shade': True, 'faces': {
            'south': {'uv': [8 / 4, 31 / 4, 2 / 4, 36 / 4], 'rotation': 90, 'texture': '#axolotl'}}},
    ]


def baby_axolotl_figure(c, z0, k):
    """A small baby axolotl lying on the blanket, seen from above, centred on x = c with its gills at z = z0.

    Pieces are (x0, z0, x1, z1, uv, rotation, y) in bed coordinates: z runs from 0 at the headboard to
    32 at the foot end. k is the size of one baby texture pixel (texture 32x32).
    """
    face_y = 9.04
    return [
        (c - 3 * k, z0, c + 3 * k, z0 + 3 * k, (20, 0, 26, 3), 0, 9.02),                     # top gills
        (c - 6 * k, z0 + k, c - 3 * k, z0 + 6 * k, (20, 3, 23, 8), 0, 9.02),                  # side gills
        (c + 3 * k, z0 + k, c + 6 * k, z0 + 6 * k, (20, 8, 23, 13), 0, 9.02),
        (c - 3 * k, z0 + 3 * k, c + 3 * k, z0 + 6 * k, (4, 12, 10, 15), 0, face_y),            # face
        (c - 2 * k, z0 + 6 * k, c + 2 * k, z0 + 12 * k, (6, 0, 10, 6), 0, 9.02),              # back
        (c - 5 * k, z0 + 7 * k, c - 2 * k, z0 + 8 * k, (20, 13, 23, 14), 0, 9.02),           # legs
        (c + 2 * k, z0 + 7 * k, c + 5 * k, z0 + 8 * k, (20, 13, 23, 14), 0, 9.02),
        (c - 5 * k, z0 + 10 * k, c - 2 * k, z0 + 11 * k, (20, 14, 23, 15), 0, 9.02),
        (c + 2 * k, z0 + 10 * k, c + 5 * k, z0 + 11 * k, (20, 14, 23, 15), 0, 9.02),
        # The tail: as on the grown-up, the end of its texture area next to the body is the right one (u 18).
        (c - 1.5 * k, z0 + 12 * k, c + 1.5 * k, z0 + 20 * k, (18, 17, 10, 20), 90, 9.02),     # tail
    ]


def clip_to_part(pieces, part):
    """Cuts pieces in bed coordinates to one bed half, in that half's block coordinates, with matching UVs."""
    lo, hi = (0, 16) if part == 'head' else (16, 32)
    elements = []
    for x0, z0, x1, z1, (u0, v0, u1, v1), rotation, y in pieces:
        a, b = max(z0, lo), min(z1, hi)
        if b - a < 1e-6:
            continue
        t0, t1 = (a - z0) / (z1 - z0), (b - z0) / (z1 - z0)
        # Without rotation z runs along v; turned 90 degrees, along u.
        if rotation == 0:
            uv = (u0, v0 + (v1 - v0) * t0, u1, v0 + (v1 - v0) * t1)
        else:
            uv = (u0 + (u1 - u0) * t0, v0, u0 + (u1 - u0) * t1, v1)
        elements.append(flat(x0, a - lo, x1, b - lo, uv, y=y, rotation=rotation, scale=2))
    return elements


def baby_axolotls(part):
    """Nine small baby axolotls on the blanket, in three rows of three."""
    k = 0.4
    pieces = []
    for z0 in (7.5, 15.75, 24):
        for c in (2.9, 8, 13.1):
            pieces += baby_axolotl_figure(c, z0, k)
    return clip_to_part(pieces, part)


# Areas of the axolotl texture (64x64, in texture pixels) that cover each side of the head pieces.
HEAD_AREAS = {
    'face': (5, 6, 13, 11),     # the head's front
    'up': (5, 1, 13, 6),        # top of the head
    'down': (13, 1, 21, 6),     # under the chin
    'west': (0, 6, 5, 11),      # sides of the head
    'east': (13, 6, 18, 11),
    'south': (18, 6, 26, 11),   # back of the head
    'north': (10, 11, 18, 21),  # skin of the back, for front faces that are not the face
}


def head_face(side, area, cull, frame):
    """A face of a head piece showing one HEAD_AREAS area stretched over frame (u0, v0, u1, v1 in 0..16)."""
    a0, b0, a1, b1 = HEAD_AREAS[area]
    f0, g0, f1, g1 = frame
    face = {'uv': [(a0 + (a1 - a0) * f0 / 16) / 4, (b0 + (b1 - b0) * g0 / 16) / 4,
                   (a0 + (a1 - a0) * f1 / 16) / 4, (b0 + (b1 - b0) * g1 / 16) / 4], 'texture': '#axolotl'}
    if cull:
        face['cullface'] = side
    return face


def auto_uv(side, frm, to):
    """Where a face of a box lies on a 16x16 picture of that side of the block, as vanilla works it out."""
    x0, y0, z0 = frm
    x1, y1, z1 = to
    return {
        'north': (16 - x1, 16 - y1, 16 - x0, 16 - y0), 'south': (x0, 16 - y1, x1, 16 - y0),
        'west': (z0, 16 - y1, z1, 16 - y0), 'east': (16 - z1, 16 - y1, 16 - z0, 16 - y0),
        'up': (x0, z0, x1, z1), 'down': (x0, 16 - z1, x1, 16 - z0),
    }[side]


def head_box(frm, to, face_frame=None, skip=()):
    """A box of axolotl head. Its sides show the matching side of the head as if the box were part of a
    whole head block. The north side shows the face if face_frame says where the face goes on the
    north side, else plain skin."""
    faces = {}
    for side in ('north', 'south', 'west', 'east', 'up', 'down'):
        if side in skip:
            continue
        on_edge = {'north': frm[2] == 0, 'south': to[2] == 16, 'west': frm[0] == 0, 'east': to[0] == 16,
                   'up': to[1] == 16, 'down': frm[1] == 0}[side]
        frame = auto_uv(side, frm, to)
        area = side
        if side == 'north' and face_frame is not None:
            area = 'face'
            fx0, fy0, fx1, fy1 = face_frame
            u0, v0, u1, v1 = frame
            # Stretch the face over face_frame, the part of the north side it covers.
            frame = (16 * (u0 - fx0) / (fx1 - fx0), 16 * (v0 - fy0) / (fy1 - fy0), 16 * (u1 - fx0) / (fx1 - fx0), 16 * (v1 - fy0) / (fy1 - fy0))
        faces[side] = head_face(side, area, on_edge, frame)
    return {'from': frm, 'to': to, 'faces': faces}


def head_gills(bottom, top, x0=0, x1=16):
    """The gills of a head piece whose head part runs from y = bottom to top and x0 to x1. Like the head
    block's, they stand near the back and reach 6 pixels above the top."""
    z = 16 - 3.2

    def gill(frm, to, area):
        u0, v0, u1, v1 = area
        return {'from': frm, 'to': to, 'shade': True, 'faces': {
            'north': {'uv': [u0 / 4, v0 / 4, u1 / 4, v1 / 4], 'texture': '#axolotl'},
            'south': {'uv': [u1 / 4, v0 / 4, u0 / 4, v1 / 4], 'texture': '#axolotl'}}}

    return [
        gill([x0, top, z], [x1, top + 6, z], (3, 37, 11, 40)),
        gill([-6, bottom, z], [0, top + 6.4, z], (0, 40, 3, 47)),
        gill([16, bottom, z], [22, top + 6.4, z], (11, 40, 14, 47)),
    ]


def flip_y(elements):
    """Turns a model upside down (for top slabs' and upside-down stairs' geometry), keeping textures upright."""
    out = []
    for e in elements:
        e = json.loads(json.dumps(e))
        y0, y1 = 16 - e['to'][1], 16 - e['from'][1]
        e['from'][1], e['to'][1] = y0, y1
        faces = e['faces']
        if 'up' in faces or 'down' in faces:
            up, down = faces.pop('up', None), faces.pop('down', None)
            if down is not None:
                faces['up'] = down
                if 'cullface' in down:
                    down['cullface'] = 'up'
            if up is not None:
                faces['down'] = up
                if 'cullface' in up:
                    up['cullface'] = 'down'
        out.append(e)
    return out


def stairs_elements(shape, half):
    """Stairs facing south, so the face is on the north side: a slab, and steps of 8x8x8 quarters.

    Right is west, the right hand of someone looking south. The face goes on the north side of the
    back quarters that have nothing in front of them, stretched over all of them.
    """
    back = {'straight': ['w', 'e'], 'inner_right': ['w', 'e'], 'inner_left': ['w', 'e'], 'outer_right': ['w'], 'outer_left': ['e']}[shape]
    front = {'inner_right': ['w'], 'inner_left': ['e']}.get(shape, [])
    x = {'w': (0, 8), 'e': (8, 16)}
    lo, hi = (8, 16) if half == 'bottom' else (0, 8)
    open_back = [q for q in back if q not in front]
    fx0 = min(x[q][0] for q in open_back)
    fx1 = max(x[q][1] for q in open_back)
    # On the north side, u runs from 16 - x.
    face_frame = (16 - fx1, 16 - hi, 16 - fx0, 16 - lo)
    slab_y = (0, 8) if half == 'bottom' else (8, 16)
    elements = [head_box([0, slab_y[0], 0], [16, slab_y[1], 16])]
    for q in back:
        elements.append(head_box([x[q][0], lo, 8], [x[q][1], hi, 16], face_frame if q in open_back else None,
                                 skip=('down',) if half == 'bottom' else ('up',)))
    for q in front:
        elements.append(head_box([x[q][0], lo, 0], [x[q][1], hi, 8], skip=('down',) if half == 'bottom' else ('up',)))
    gx0 = min(x[q][0] for q in back)
    gx1 = max(x[q][1] for q in back)
    return elements + head_gills(0, 16, gx0, gx1)


def slab_elements(half):
    """A slab with the whole face on its north side and the gills above it."""
    y0, y1 = (0, 8) if half == 'bottom' else (8, 16)
    box = head_box([0, y0, 0], [16, y1, 16])
    # Stretch every side over the slab, not just its half of a block.
    for side, face in box['faces'].items():
        area = 'face' if side == 'north' else side
        frame = (0, 0, 16, 16)
        face.update(head_face(side, area, 'cullface' in face, frame))
    return [box] + head_gills(y0, y1)


def axolotl_head_stairs_and_slabs(en, sv):
    """Stairs and slabs of axolotl head, with the face and gills, crafted like any stairs and slabs."""
    rotations = {'south': 0, 'west': 90, 'north': 180, 'east': 270}
    stairs_all, slabs_all = [], []
    for variant, colour_en, colour_sv in VARIANTS:
        block = f'{variant}_axolotl_head_block'
        stairs = f'{variant}_axolotl_head_stairs'
        slab = f'{variant}_axolotl_head_slab'
        stairs_all.append(f'{NS}:{stairs}')
        slabs_all.append(f'{NS}:{slab}')
        textures = {'axolotl': f'minecraft:entity/axolotl/axolotl_{variant}', 'particle': f'minecraft:entity/axolotl/axolotl_{variant}'}
        variants = {}
        for half in ('bottom', 'top'):
            for shape in ('straight', 'inner_left', 'inner_right', 'outer_left', 'outer_right'):
                model = f'{NS}:block/{stairs}_{shape}_{half}'
                write(f'{A}/models/block/{stairs}_{shape}_{half}.json', {
                    'parent': 'minecraft:block/stairs' if (shape, half) == ('straight', 'bottom') else 'minecraft:block/block',
                    'textures': textures, 'elements': stairs_elements(shape, half)})
                for facing, y in rotations.items():
                    variants[f'facing={facing},half={half},shape={shape}'] = {'model': model, 'y': y} if y else {'model': model}
        write(f'{A}/blockstates/{stairs}.json', {'variants': variants})
        write(f'{A}/items/{stairs}.json', {'model': {'type': 'minecraft:model', 'model': f'{NS}:block/{stairs}_straight_bottom'}})

        # The model files are made facing south; the slab's face, like the head block's, is north at y = 0.
        slab_rotations = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
        variants = {}
        for half in ('bottom', 'top'):
            write(f'{A}/models/block/{slab}_{half}.json', {
                'parent': 'minecraft:block/slab' if half == 'bottom' else 'minecraft:block/block',
                'textures': textures, 'elements': slab_elements(half)})
        for facing, y in slab_rotations.items():
            for kind, model in (('bottom', f'{NS}:block/{slab}_bottom'), ('top', f'{NS}:block/{slab}_top'), ('double', f'{NS}:block/{block}')):
                variants[f'facing={facing},type={kind}'] = {'model': model, 'y': y} if y else {'model': model}
        write(f'{A}/blockstates/{slab}.json', {'variants': variants})
        write(f'{A}/items/{slab}.json', {'model': {'type': 'minecraft:model', 'model': f'{NS}:block/{slab}_bottom'}})

        loot(stairs)
        # As vanilla slabs: a double slab drops two.
        write(f'{D}/loot_table/blocks/{slab}.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{
            'type': 'minecraft:item', 'name': f'{NS}:{slab}', 'modifier': [
                {'type': 'minecraft:set_count', 'count': 2,
                 'condition': {'type': 'minecraft:match_block', 'blocks': f'{NS}:{slab}', 'state': {'type': 'double'}}},
                {'type': 'minecraft:explosion_decay'}]}]}], 'random_sequence': f'{NS}:blocks/{slab}'})

        key = {'#': f'{NS}:{block}'}
        write(f'{D}/recipe/{stairs}.json', {'type': 'minecraft:crafting_shaped', 'category': 'building', 'group': 'axolotl_head_stairs',
                                            'key': key, 'pattern': ['#  ', '## ', '###'], 'result': {'count': 4, 'id': f'{NS}:{stairs}'}})
        write(f'{D}/recipe/{slab}.json', {'type': 'minecraft:crafting_shaped', 'category': 'building', 'group': 'axolotl_head_slab',
                                          'key': key, 'pattern': ['###'], 'result': {'count': 6, 'id': f'{NS}:{slab}'}})
        write(f'{D}/recipe/{block}_from_slabs.json', {'type': 'minecraft:crafting_shaped', 'category': 'building', 'group': 'axolotl_head_block',
                                                      'key': {'#': f'{NS}:{slab}'}, 'pattern': ['#', '#'], 'result': {'count': 1, 'id': f'{NS}:{block}'}})

        en[f'block.{NS}.{stairs}'] = f'{colour_en} Axolotl Head Stairs'
        en[f'block.{NS}.{slab}'] = f'{colour_en} Axolotl Head Slab'
        sv[f'block.{NS}.{stairs}'] = f'Axolotlhuvudtrappa ({colour_sv})'
        sv[f'block.{NS}.{slab}'] = f'Axolotlhuvudplatta ({colour_sv})'
    for tag, values in (('stairs', stairs_all), ('slabs', slabs_all)):
        write(f'{R}/data/minecraft/tags/block/{tag}.json', {'replace': False, 'values': values})
        write(f'{R}/data/minecraft/tags/item/{tag}.json', {'replace': False, 'values': values})


def axolotl_beds(en, sv):
    """Beds with axolotl blankets, made by emptying a bucket of axolotl on a bed."""
    rotations = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
    beds = []
    for baby in (False, True):
        for variant, colour_en, colour_sv in VARIANTS:
            name = f'{variant}{"_baby" if baby else ""}_axolotl_bed'
            blanket_tint = [{'type': 'minecraft:constant', 'value': BLANKET_COLOURS[variant]}]
            beds.append(f'{NS}:{name}')
            for part in ('head', 'foot'):
                textures = {
                    'particle': 'minecraft:block/oak_planks', 'down': 'minecraft:block/bed_down',
                    'up': f'minecraft:block/white_bed_{part}_up', 'west': f'minecraft:block/white_bed_{part}_west',
                    'east': f'minecraft:block/white_bed_{part}_east',
                    'axolotl': f'minecraft:entity/axolotl/axolotl_{variant}{"_baby" if baby else ""}'}
                textures['north' if part == 'head' else 'south'] = 'minecraft:block/bed_head_north' if part == 'head' else 'minecraft:block/white_bed_foot_south'
                write(f'{A}/models/block/{name}_{part}.json', {
                    'parent': 'minecraft:block/template_bed', 'textures': textures,
                    'elements': bed_frame(part) + (baby_axolotls(part) if baby else big_axolotl(part))})
            write(f'{A}/blockstates/{name}.json', {'variants': {
                f'facing={facing},part={part}': ({'model': f'{NS}:block/{name}_{part}', 'y': y} if y else {'model': f'{NS}:block/{name}_{part}'})
                for facing, y in rotations.items() for part in ('head', 'foot')}})
            write(f'{A}/items/{name}.json', {'model': {'type': 'minecraft:composite', 'models': [
                {'type': 'minecraft:model', 'model': f'{NS}:block/{name}_head', 'tints': blanket_tint},
                {'type': 'minecraft:model', 'model': f'{NS}:block/{name}_foot', 'tints': blanket_tint, 'transformation': {
                    'left_rotation': [0, 0, 0, 1], 'right_rotation': [0, 0, 0, 1], 'scale': [1, 1, 1], 'translation': [0, 0, 1]}}]}})
            write(f'{D}/loot_table/blocks/{name}.json', {'type': 'minecraft:block', 'pools': [{
                'rolls': 1, 'condition': {'type': 'minecraft:survives_explosion'},
                'entries': [{'type': 'minecraft:item', 'name': f'{NS}:{name}', 'condition': {
                    'type': 'minecraft:match_block', 'blocks': f'{NS}:{name}', 'state': {'part': 'head'}}}]}],
                'random_sequence': f'{NS}:blocks/{name}'})
            if baby:
                en[f'block.{NS}.{name}'] = f'{colour_en} Baby Axolotl Bed'
                sv[f'block.{NS}.{name}'] = f'Säng med axolotlbebisar ({colour_sv})'
            else:
                en[f'block.{NS}.{name}'] = f'{colour_en} Axolotl Bed'
                sv[f'block.{NS}.{name}'] = f'Axolotlsäng ({colour_sv})'
    # Beds tag: sleeping cats, villagers sleeping in them, and so on.
    write(f'{R}/data/minecraft/tags/block/beds.json', {'replace': False, 'values': beds})
    write(f'{R}/data/minecraft/tags/item/beds.json', {'replace': False, 'values': beds})


# The vanilla cushion icon closest in colour to each axolotl.
CUSHION_ICONS = {'lucy': 'pink', 'wild': 'brown', 'gold': 'yellow', 'cyan': 'light_blue', 'blue': 'blue'}


def axolotl_cushions(en, sv):
    """Axolotl cushions: entities drawn by the mod; the item shows the vanilla cushion of the nearest colour."""
    for variant, colour_en, colour_sv in VARIANTS:
        name = f'{variant}_axolotl_cushion'
        write(f'{A}/items/{name}.json', {'model': {'type': 'minecraft:model', 'model': f'minecraft:item/{CUSHION_ICONS[variant]}_cushion'}})
        for key in (f'item.{NS}.{name}', f'entity.{NS}.{name}'):
            en[key] = f'{colour_en} Axolotl Cushion'
            sv[key] = f'Axolotlkudde ({colour_sv})'


def stretched_box(frm, to, areas, cull=()):
    """A box whose every side shows a whole area of the axolotl texture (64x64, texture pixels)."""
    faces = {}
    for side, (u0, v0, u1, v1) in areas.items():
        face = {'uv': [u0 / 4, v0 / 4, u1 / 4, v1 / 4], 'texture': '#axolotl'}
        if side in cull:
            face['cullface'] = side
        faces[side] = face
    return {'from': frm, 'to': to, 'faces': faces}


def flat_plane(frm, to, axis_faces, area, rotation=0):
    """A flat piece (gill, leg, tail) showing an area of the axolotl texture on both its sides, mirrored on the back."""
    u0, v0, u1, v1 = area
    front, back = axis_faces
    faces = {front: {'uv': [u0 / 4, v0 / 4, u1 / 4, v1 / 4], 'texture': '#axolotl'},
             back: {'uv': [u1 / 4, v0 / 4, u0 / 4, v1 / 4], 'texture': '#axolotl'}}
    if rotation:
        for face in faces.values():
            face['rotation'] = rotation
    return {'from': frm, 'to': to, 'shade': True, 'faces': faces}


def chest_lower_jaw():
    """The axolotl chest's lower jaw, legs and tail, facing north. The upper jaw is drawn by the block entity."""
    return [
        stretched_box([1, 0, 1], [15, 8, 15], {
            'north': (10, 21, 18, 25), 'south': (28, 21, 36, 25), 'west': (0, 21, 10, 25), 'east': (18, 21, 28, 25),
            # No top: the block entity renderer draws the floor of the mouth there.
            'down': (18, 11, 26, 21)}, cull=('down',)),
        flat_plane([-2, 0.05, 2], [1, 0.05, 6], ('up', 'down'), (2, 13, 5, 18), rotation=90),     # legs
        flat_plane([15, 0.05, 2], [18, 0.05, 6], ('up', 'down'), (2, 13, 5, 18), rotation=270),
        flat_plane([-2, 0.05, 10], [1, 0.05, 14], ('up', 'down'), (2, 13, 5, 18), rotation=90),
        flat_plane([15, 0.05, 10], [18, 0.05, 14], ('up', 'down'), (2, 13, 5, 18), rotation=270),
        # Tail: in the axolotl texture its right end (u 14) is at the body and its left end (u 2) the tip.
        flat_plane([8, 1, 15], [8, 7, 22], ('west', 'east'), (14, 31, 2, 36)),
    ]


def chest_upper_jaw():
    """The closed upper jaw, for the item model: as AxolotlChestLidModel draws it."""
    return [
        stretched_box([1, 8, 1], [15, 14, 15], {
            'north': (5, 6, 13, 11), 'south': (18, 6, 26, 11), 'west': (0, 6, 5, 11), 'east': (13, 6, 18, 11),
            'up': (5, 1, 13, 6), 'down': (13, 1, 21, 6)}),
        flat_plane([2, 14, 12.5], [14, 19, 12.5], ('north', 'south'), (3, 37, 11, 40)),
        flat_plane([-3, 8, 12], [1, 17, 12], ('north', 'south'), (0, 40, 3, 47)),
        flat_plane([15, 8, 12], [19, 17, 12], ('north', 'south'), (11, 40, 14, 47)),
    ]


def axolotl_chests(en, sv):
    """Axolotl chests: made with a bucket of axolotl on a chest; they hold as much as a double chest."""
    rotations = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
    for variant, colour_en, colour_sv in VARIANTS:
        name = f'{variant}_axolotl_chest'
        textures = {'axolotl': f'minecraft:entity/axolotl/axolotl_{variant}', 'particle': f'minecraft:entity/axolotl/axolotl_{variant}'}
        write(f'{A}/models/block/{name}.json', {'parent': 'minecraft:block/block', 'textures': textures, 'elements': chest_lower_jaw()})
        write(f'{A}/models/item/{name}.json', {'parent': 'minecraft:block/block', 'textures': textures,
                                                'elements': chest_lower_jaw() + chest_upper_jaw()})
        write(f'{A}/blockstates/{name}.json', {'variants': {
            f'facing={facing}': ({'model': f'{NS}:block/{name}', 'y': y} if y else {'model': f'{NS}:block/{name}'})
            for facing, y in rotations.items()}})
        write(f'{A}/items/{name}.json', {'model': {'type': 'minecraft:model', 'model': f'{NS}:item/{name}'}})
        loot(name)
        en[f'block.{NS}.{name}'] = f'{colour_en} Axolotl Chest'
        sv[f'block.{NS}.{name}'] = f'Axolotlkista ({colour_sv})'
    en[f'container.{NS}.axolotl_chest'] = 'Axolotl Chest'
    sv[f'container.{NS}.axolotl_chest'] = 'Axolotlkista'


# Where the chain of a hanging axolotl lantern starts: just above the top gills of the sitting axolotl.
LANTERN_CHAIN_BOTTOM = {False: 10.5, True: 8.0}


def lantern_blocks():
    """(name, variant, baby, soul) of every axolotl lantern."""
    return [(f'{variant}{"_baby" if baby else ""}_axolotl_{"soul_" if soul else ""}lantern', variant, baby, soul)
            for soul in (False, True) for baby in (False, True) for variant, _, _ in VARIANTS]


def axolotl_lanterns(en, sv):
    """Axolotl lanterns: a glowing axolotl sitting up, made with a bucket of axolotl on a lantern or soul lantern."""
    for soul in (False, True):
        lantern = f'minecraft:block/{"soul_" if soul else ""}lantern'
        prefix = 'axolotl_soul_lantern' if soul else 'axolotl_lantern'
        # Standing: the axolotl is drawn by a block entity renderer, the model only gives breaking particles.
        write(f'{A}/models/block/{prefix}.json', {'parent': 'minecraft:block/block', 'textures': {'particle': lantern}})
        for baby in (False, True):
            bottom = LANTERN_CHAIN_BOTTOM[baby]
            uv_top = 16 - (16 - bottom)
            chain = f'{prefix}_{"baby_" if baby else ""}chain'
            write(f'{A}/models/block/{chain}.json', {
                'parent': 'minecraft:block/block',
                'textures': {'particle': lantern, 'chain': 'minecraft:block/iron_chain'},
                'elements': [
                    {'from': [6.5, bottom, 8], 'to': [9.5, 16, 8],
                     'rotation': {'origin': [8, 8, 8], 'axis': 'y', 'angle': 45}, 'shade_direction_override': 'up',
                     'faces': {'north': {'uv': [3, uv_top, 0, 16], 'texture': '#chain'},
                               'south': {'uv': [0, uv_top, 3, 16], 'texture': '#chain'}}},
                    {'from': [8, bottom, 6.5], 'to': [8, 16, 9.5],
                     'rotation': {'origin': [8, 8, 8], 'axis': 'y', 'angle': 45}, 'shade_direction_override': 'up',
                     'faces': {'west': {'uv': [6, uv_top, 3, 16], 'texture': '#chain'},
                               'east': {'uv': [3, uv_top, 6, 16], 'texture': '#chain'}}},
                ]})
    colours = {variant: (en_name, sv_name) for variant, en_name, sv_name in VARIANTS}
    for name, variant, baby, soul in lantern_blocks():
        prefix = 'axolotl_soul_lantern' if soul else 'axolotl_lantern'
        write(f'{A}/blockstates/{name}.json', {'variants': {
            'hanging=false': {'model': f'{NS}:block/{prefix}'},
            'hanging=true': {'model': f'{NS}:block/{prefix}_{"baby_" if baby else ""}chain'}}})
        special = {'type': f'{NS}:axolotl_lantern', 'variant': variant}
        if baby:
            special['baby'] = True
        if soul:
            special['soul'] = True
        write(f'{A}/items/{name}.json', {'model': {
            'type': 'minecraft:special', 'base': f'{NS}:block/{prefix}', 'model': special}})
        loot(name)
        colour_en, colour_sv = colours[variant]
        en[f'block.{NS}.{name}'] = f'{colour_en} {"Baby " if baby else ""}Axolotl {"Soul " if soul else ""}Lantern'
        sv[f'block.{NS}.{name}'] = f'{"Axolotlunge" if baby else "Axolotl"}{"själs" if soul else ""}lykta ({colour_sv})'


def potted_axolotls(en, sv):
    """Potted axolotls: an axolotl sitting up in a flower pot, made with a bucket of axolotl on an empty flower pot.
    The pot is the vanilla flower pot with moss instead of dirt; the axolotl is drawn by a block entity renderer."""
    model = f'{NS}:block/potted_axolotl'
    write(f'{A}/models/block/potted_axolotl.json', {
        'parent': 'minecraft:block/flower_pot', 'textures': {'dirt': 'minecraft:block/moss_block'}})
    for variant, colour_en, colour_sv in VARIANTS:
        for baby in (False, True):
            name = f'potted_{variant}{"_baby" if baby else ""}_axolotl'
            write(f'{A}/blockstates/{name}.json', {'variants': {f'facing={d}': {'model': model} for d in DIRECTIONS}})
            special = {'type': f'{NS}:potted_axolotl', 'variant': variant}
            if baby:
                special['baby'] = True
            write(f'{A}/items/{name}.json', {'model': {'type': 'minecraft:composite', 'models': [
                {'type': 'minecraft:model', 'model': model},
                {'type': 'minecraft:special', 'base': model, 'model': special}]}})
            loot(name)
            en[f'block.{NS}.{name}'] = f'Potted {colour_en} {"Baby " if baby else ""}Axolotl'
            sv[f'block.{NS}.{name}'] = f'{"Axolotlunge" if baby else "Axolotl"} i kruka ({colour_sv})'


def motion_blocking_tag():
    """In 26.3 a block only counts as solid ground in heightmaps (where trees grow, rain falls, portals
    land), for suffocation and for fluids if it is in minecraft:blocks_motion. Stairs, slabs and beds get
    there through their own tags; the portal is not solid."""
    names = sorted(f[:-5] for f in os.listdir(f'{A}/blockstates'))
    values = [f'{NS}:{n}' for n in names if not any(k in n for k in ('_stairs', '_slab', '_bed', 'axolotl_portal', 'potted_'))]
    write(f'{R}/data/minecraft/tags/block/blocks_motion_no_leaves.json', {'replace': False, 'values': values})


# Vanilla's ore placements (placed feature name, configured feature, count, height range); the Axolotl
# Dimension places each three times as often. Counts are ints, ('uniform', min, max) or ('rarity', chance).
def trapezoid(lo, hi):
    return {'type': 'minecraft:trapezoid', 'min_inclusive': lo, 'max_inclusive': hi}


def uniform(lo, hi):
    return {'type': 'minecraft:uniform', 'min_inclusive': lo, 'max_inclusive': hi}


ORES = [
    ('ore_coal_upper', 'ore_coal', 30, uniform({'absolute': 136}, {'below_top': 0})),
    ('ore_coal_lower', 'ore_coal_buried', 20, trapezoid({'absolute': 0}, {'absolute': 192})),
    ('ore_iron_upper', 'ore_iron', 90, trapezoid({'absolute': 80}, {'absolute': 384})),
    ('ore_iron_middle', 'ore_iron', 10, trapezoid({'absolute': -24}, {'absolute': 56})),
    ('ore_iron_small', 'ore_iron_small', 10, uniform({'above_bottom': 0}, {'absolute': 72})),
    ('ore_gold', 'ore_gold_buried', 4, trapezoid({'absolute': -64}, {'absolute': 32})),
    ('ore_gold_lower', 'ore_gold_buried', ('uniform', 0, 1), uniform({'absolute': -64}, {'absolute': -48})),
    ('ore_redstone', 'ore_redstone', 4, uniform({'above_bottom': 0}, {'absolute': 15})),
    ('ore_redstone_lower', 'ore_redstone', 8, trapezoid({'above_bottom': -32}, {'above_bottom': 32})),
    ('ore_diamond', 'ore_diamond_small', 7, trapezoid({'above_bottom': -80}, {'above_bottom': 80})),
    ('ore_diamond_medium', 'ore_diamond_medium', 2, uniform({'absolute': -64}, {'absolute': -4})),
    ('ore_diamond_large', 'ore_diamond_large', ('rarity', 9), trapezoid({'above_bottom': -80}, {'above_bottom': 80})),
    ('ore_diamond_buried', 'ore_diamond_buried', 4, trapezoid({'above_bottom': -80}, {'above_bottom': 80})),
    ('ore_lapis', 'ore_lapis', 2, trapezoid({'absolute': -32}, {'absolute': 32})),
    ('ore_lapis_buried', 'ore_lapis_buried', 4, uniform({'above_bottom': 0}, {'absolute': 64})),
    ('ore_copper', 'ore_copper_small', 16, trapezoid({'absolute': -16}, {'absolute': 112})),
]
ORE_DENSITY = 3
DIMENSION = 'axolotl_dimension'
CHISELED_STONE = 'axolotl_chiseled_stone'
CHISELED_SANDSTONE = 'axolotl_chiseled_sandstone'


def chiseled_stone(en, sv):
    """Axolotl Chiseled Stone: stone with an axolotl cut into it (texture from tools/MakeChiseledStoneTexture.java).
    Four chiseled stone bricks make four; a stonecutter makes one from stone or stone bricks."""
    write(f'{A}/models/block/{CHISELED_STONE}.json', {'parent': 'minecraft:block/cube_all',
                                                     'textures': {'all': f'{NS}:block/{CHISELED_STONE}'}})
    write(f'{A}/blockstates/{CHISELED_STONE}.json', {'variants': {'': {'model': f'{NS}:block/{CHISELED_STONE}'}}})
    write(f'{A}/items/{CHISELED_STONE}.json', {'model': {'type': 'minecraft:model', 'model': f'{NS}:block/{CHISELED_STONE}'}})
    loot(CHISELED_STONE)
    write(f'{D}/recipe/{CHISELED_STONE}.json', {
        'type': 'minecraft:crafting_shaped', 'category': 'building',
        'key': {'#': 'minecraft:chiseled_stone_bricks'}, 'pattern': ['##', '##'],
        'result': {'count': 4, 'id': f'{NS}:{CHISELED_STONE}'}})
    for source in ('stone', 'stone_bricks'):
        write(f'{D}/recipe/{CHISELED_STONE}_from_{source}_stonecutting.json', {
            'type': 'minecraft:stonecutting', 'ingredient': f'minecraft:{source}', 'result': {'id': f'{NS}:{CHISELED_STONE}'}})
    # Ores form in it, as in stone.
    write(f'{R}/data/minecraft/tags/block/stone_ore_replaceables.json', {'replace': False, 'values': [f'{NS}:{CHISELED_STONE}']})
    en[f'block.{NS}.{CHISELED_STONE}'] = 'Axolotl Chiseled Stone'
    sv[f'block.{NS}.{CHISELED_STONE}'] = 'Mejslad axolotlsten'


# The forests: (biome, English, Swedish, ground, trunks, crowns, river beds). The first is the original one.
FORESTS = [
    ('axolotl_forest', 'Axolotl Forest', 'Axolotlskog', 'lucy', 'wild', 'gold', 'blue'),
    ('axolotl_cyan_forest', 'Cyan Axolotl Forest', 'Turkos axolotlskog', 'cyan', 'blue', 'lucy', 'gold'),
    ('axolotl_blue_forest', 'Blue Axolotl Forest', 'Blå axolotlskog', 'blue', 'gold', 'cyan', 'lucy'),
    ('axolotl_brown_forest', 'Brown Axolotl Forest', 'Brun axolotlskog', 'wild', 'lucy', 'blue', 'cyan'),
]
# Ground of the mountains' lower slopes, below the snow and where it is not too steep for it.
MOUNTAIN_GROUND = 'wild'
# The meadow's ground: pink, with flowers.
MEADOW_GROUND = 'lucy'
MOUNTAIN_SNOW_LINE = 135
# Where each biome goes: (biome, temperature, humidity, continentalness, erosion). The ocean is below the
# coast's continentalness, the mountains inland where low erosion makes peaks, the meadow where high erosion
# makes it flattest; the forests and the desert share the rest by temperature and humidity.
LAND = [-0.19, 1.2]
FLAT = [-0.375, 1.2]
# The flattest land (most eroded) is meadow; the forests and the desert have the rest.
ROLLING = [-0.375, 0.3]
MEADOW = [0.3, 1.2]
BIOME_CLIMATES = [
    ('axolotl_ocean', [-1.2, 1.2], [-1.2, 1.2], [-1.2, -0.19], [-1.2, 1.2]),
    ('axolotl_mountains', [-1.2, 1.2], [-1.2, 1.2], [0.03, 1.2], [-1.2, -0.375]),
    ('axolotl_forest', [-1.2, -0.1], [-1.2, 0.05], LAND, ROLLING),
    ('axolotl_cyan_forest', [-1.2, -0.1], [0.05, 1.2], LAND, ROLLING),
    ('axolotl_blue_forest', [-0.1, 1.2], [0.05, 1.2], LAND, ROLLING),
    ('axolotl_brown_forest', [-0.1, 0.15], [-1.2, 0.05], LAND, ROLLING),
    ('axolotl_desert', [0.15, 1.2], [-1.2, 0.05], LAND, ROLLING),
    ('axolotl_meadow', [-1.2, 1.2], [-1.2, 1.2], LAND, MEADOW),
]


def ground_block_state(variant):
    """A head block of the ground: worldgen's ground faces south, its trees east (see AxolotlDimension.isTreeBlock)."""
    return {'id': f'{NS}:{variant}_axolotl_head_block', 'properties': {'facing': 'south'}}


def tree_block_state(variant):
    return {'id': f'{NS}:{variant}_axolotl_head_block', 'properties': {'facing': 'east'}}


def forest_tree(biome):
    return 'axolotl_tree' if biome == 'axolotl_forest' else biome.replace('_forest', '_tree')


def tree_placement(tree, count, ground):
    return {'feature': f'{NS}:{tree}', 'placement': [
        {'type': 'minecraft:count', 'count': count},
        {'type': 'minecraft:in_square'},
        {'type': 'minecraft:surface_water_depth_filter', 'max_water_depth': 0},
        {'type': 'minecraft:heightmap', 'heightmap': 'OCEAN_FLOOR'},
        {'type': 'minecraft:block_predicate_filter', 'predicate': {
            'type': 'minecraft:matching_blocks', 'offset': [0, -1, 0], 'blocks': ground}},
        {'type': 'minecraft:biome'}]}


def int_trapezoid(lo, hi):
    """An int provider (unlike trapezoid(), a height provider)."""
    return {'type': 'minecraft:trapezoid', 'min': lo, 'max': hi, 'plateau': 0}


def block_rule(state):
    return {'type': 'minecraft:block', 'result_state': state}


def when(condition, rule):
    return {'type': 'minecraft:condition', 'if_true': condition, 'then_run': rule}


def biome_surfaces():
    """The surface of each biome. Forests: their ground, and their river bed under water. The desert: golden
    head blocks as sand, chiseled sandstone a good way down, then the stone. The mountains: stone where
    steep, snow up high, else brown ground. The ocean: a golden sandy floor."""
    rules = []
    for name, _, _, ground, _, _, river_bed in FORESTS:
        rules.append(when({'type': 'minecraft:biome', 'biome_is': f'{NS}:{name}'}, when('minecraft:on_floor', {
            'type': 'minecraft:sequence', 'sequence': [
                when('minecraft:not_underwater', block_rule(ground_block_state(ground))),
                block_rule(ground_block_state(river_bed))]})))
    rules.append(when({'type': 'minecraft:biome', 'biome_is': f'{NS}:axolotl_meadow'}, when('minecraft:on_floor', {
        'type': 'minecraft:sequence', 'sequence': [
            when('minecraft:not_underwater', block_rule(ground_block_state(MEADOW_GROUND))),
            block_rule(ground_block_state('blue'))]})))
    sand = block_rule(ground_block_state('gold'))
    deep_sandstone = {'type': 'minecraft:stone_depth', 'add_surface_depth': True, 'offset': 6,
                      'secondary_depth_range': 8, 'surface_type': 'floor'}
    rules.append(when({'type': 'minecraft:biome', 'biome_is': [f'{NS}:axolotl_desert', f'{NS}:axolotl_ocean']}, {
        'type': 'minecraft:sequence', 'sequence': [
            when('minecraft:on_floor', sand),
            when('minecraft:under_floor', sand),
            when({'type': 'minecraft:biome', 'biome_is': f'{NS}:axolotl_desert'},
                 when(deep_sandstone, block_rule({'id': f'{NS}:{CHISELED_SANDSTONE}'})))]}))
    rules.append(when({'type': 'minecraft:biome', 'biome_is': f'{NS}:axolotl_mountains'}, when('minecraft:on_floor', {
        'type': 'minecraft:sequence', 'sequence': [
            when({'type': 'minecraft:steep'}, block_rule({'id': f'{NS}:{CHISELED_STONE}'})),
            when({'type': 'minecraft:y_above', 'anchor': {'absolute': MOUNTAIN_SNOW_LINE}, 'surface_depth_multiplier': 0,
                  'add_stone_depth': False}, block_rule({'id': 'minecraft:snow_block'})),
            when('minecraft:not_underwater', block_rule(ground_block_state(MOUNTAIN_GROUND))),
            block_rule(ground_block_state('blue'))]})))
    return rules


def spawn(mob, weight, lo, hi):
    return {'type': mob if ':' in mob else f'{NS}:{mob}', 'weight': weight,
            'count': {'type': 'minecraft:uniform', 'min_inclusive': lo, 'max_inclusive': hi}}


def dimension_biome(features, temperature=0.8, downfall=0.4, precipitation=True, tropical_fish=False, creatures=()):
    """A biome of the Axolotl Dimension: pink sky, lots of axolotls in the water, the biome's axolotl animals,
    and in the dark only enderlotls."""
    spawns = {'axolotls': [spawn('minecraft:axolotl', 10, 3, 6)],
              'monster': [spawn('enderlotl', 10, 1, 2)]}
    if creatures:
        spawns['creature'] = list(creatures)
    if tropical_fish:
        spawns['water_ambient'] = [{'type': 'minecraft:tropical_fish', 'weight': 25,
                                    'count': {'type': 'minecraft:uniform', 'min_inclusive': 8, 'max_inclusive': 8}}]
    return {
        'attributes': {
            'minecraft:visual/sky_color': '#ffb0d0',
            'minecraft:gameplay/natural_mob_spawns': {'modifier': 'overlay', 'argument': {
                'spawn_costs': {}, 'spawns_by_category': spawns}}},
        'carvers': ['minecraft:cave', 'minecraft:cave_extra_underground', 'minecraft:canyon'],
        'downfall': downfall,
        'effects': {'water_color': '#5fc8ff'},
        'features': features,
        'has_precipitation': precipitation,
        'temperature': temperature}


def chiseled_sandstone(en, sv):
    """Axolotl Chiseled Sandstone: sandstone with an axolotl cut into its sides (texture from
    tools/MakeChiseledStoneTexture.java ... sandstone), the layer under the Axolotl Desert's sand. Four
    chiseled sandstone make four; a stonecutter makes one from sandstone or cut sandstone."""
    write(f'{A}/models/block/{CHISELED_SANDSTONE}.json', {'parent': 'minecraft:block/cube_column', 'textures': {
        'side': f'{NS}:block/{CHISELED_SANDSTONE}', 'end': 'minecraft:block/sandstone_top'}})
    write(f'{A}/blockstates/{CHISELED_SANDSTONE}.json', {'variants': {'': {'model': f'{NS}:block/{CHISELED_SANDSTONE}'}}})
    write(f'{A}/items/{CHISELED_SANDSTONE}.json', {'model': {'type': 'minecraft:model', 'model': f'{NS}:block/{CHISELED_SANDSTONE}'}})
    loot(CHISELED_SANDSTONE)
    write(f'{D}/recipe/{CHISELED_SANDSTONE}.json', {
        'type': 'minecraft:crafting_shaped', 'category': 'building',
        'key': {'#': 'minecraft:chiseled_sandstone'}, 'pattern': ['##', '##'],
        'result': {'count': 4, 'id': f'{NS}:{CHISELED_SANDSTONE}'}})
    for source in ('sandstone', 'cut_sandstone'):
        write(f'{D}/recipe/{CHISELED_SANDSTONE}_from_{source}_stonecutting.json', {
            'type': 'minecraft:stonecutting', 'ingredient': f'minecraft:{source}', 'result': {'id': f'{NS}:{CHISELED_SANDSTONE}'}})
    en[f'block.{NS}.{CHISELED_SANDSTONE}'] = 'Axolotl Chiseled Sandstone'
    sv[f'block.{NS}.{CHISELED_SANDSTONE}'] = 'Mejslad axolotlsandsten'


def axocactus(en, sv):
    """The axocactus: a vanilla cactus with, on its top block, black eyes and pink gills, and on its bottom
    block four pink legs. The parts are separate models, turned by the facing in a multipart blockstate."""
    def uv(u0, v0, u1, v1):
        return [u0 / 4, v0 / 4, u1 / 4, v1 / 4]

    skin = uv(5, 1, 13, 6)  # the top of the pink axolotl's head

    def skin_box(frm, to):
        return {'from': frm, 'to': to, 'faces': {side: {'uv': skin, 'texture': '#axolotl'}
                                                 for side in ('north', 'south', 'west', 'east', 'up', 'down')}}

    def eye(x0):
        return {'from': [x0, 9, 0.4], 'to': [x0 + 3, 12, 1], 'faces': {
            side: {'uv': [0, 0, 3, 3], 'texture': '#eye'} for side in ('north', 'west', 'east', 'up', 'down')}}

    def gill(frm, to, area):
        # Flat, like the head block's gills: the back shows the picture mirrored.
        u0, v0, u1, v1 = area
        return {'from': frm, 'to': to, 'shade': True, 'faces': {
            'north': {'uv': uv(u0, v0, u1, v1), 'texture': '#axolotl'},
            'south': {'uv': uv(u1, v0, u0, v1), 'texture': '#axolotl'}}}

    head = [eye(3), eye(10),
            gill([3, 16, 8], [13, 20, 8], (3, 37, 11, 40)),
            gill([-4, 7, 8], [1, 19, 8], (0, 40, 3, 47)),
            gill([15, 7, 8], [20, 19, 8], (11, 40, 14, 47))]
    legs = [skin_box([-2, 0, 2], [1, 3, 5]), skin_box([15, 0, 2], [18, 3, 5]),
            skin_box([-2, 0, 11], [1, 3, 14]), skin_box([15, 0, 11], [18, 3, 14])]
    textures = {'particle': 'minecraft:block/cactus_side', 'axolotl': 'minecraft:entity/axolotl/axolotl_lucy',
                'eye': 'minecraft:block/black_concrete'}
    write(f'{A}/models/block/axocactus_head.json', {'parent': 'minecraft:block/block', 'textures': textures, 'elements': head})
    write(f'{A}/models/block/axocactus_legs.json', {'parent': 'minecraft:block/block', 'textures': textures, 'elements': legs})
    # The item: the vanilla cactus model's elements with both parts.
    cactus = [
        {'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': {
            'down': {'uv': [0, 0, 16, 16], 'texture': '#bottom'}, 'up': {'uv': [0, 0, 16, 16], 'texture': '#top'}}},
        {'from': [0, 0, 1], 'to': [16, 16, 15], 'faces': {
            'north': {'uv': [0, 0, 16, 16], 'texture': '#side'}, 'south': {'uv': [0, 0, 16, 16], 'texture': '#side'}}},
        {'from': [1, 0, 0], 'to': [15, 16, 16], 'faces': {
            'west': {'uv': [0, 0, 16, 16], 'texture': '#side'}, 'east': {'uv': [0, 0, 16, 16], 'texture': '#side'}}}]
    write(f'{A}/models/item/axocactus.json', {'parent': 'minecraft:block/block', 'textures': {
        **textures, 'bottom': 'minecraft:block/cactus_bottom', 'top': 'minecraft:block/cactus_top', 'side': 'minecraft:block/cactus_side'},
        'elements': cactus + head + legs})
    rotations = {'north': 0, 'east': 90, 'south': 180, 'west': 270}

    def part(model, when):
        return [{'when': {when: 'true', 'facing': facing}, 'apply': {'model': f'{NS}:block/{model}', **({'y': y} if y else {})}}
                for facing, y in rotations.items()]
    write(f'{A}/blockstates/axocactus.json', {'multipart': [{'apply': {'model': 'minecraft:block/cactus'}}]
                                              + part('axocactus_head', 'top') + part('axocactus_legs', 'bottom')})
    write(f'{A}/items/axocactus.json', {'model': {'type': 'minecraft:model', 'model': f'{NS}:item/axocactus'}})
    loot('axocactus')
    # Cactus flowers grow on it as on a cactus.
    write(f'{R}/data/minecraft/tags/block/support_override_cactus_flower.json', {'replace': False, 'values': [f'{NS}:axocactus']})
    en[f'block.{NS}.axocactus'] = 'Axocactus'
    sv[f'block.{NS}.axocactus'] = 'Axokaktus'

    # The potted axocactus: the vanilla potted cactus with the face at a quarter of the size, on a
    # column four pixels wide. Its legs would be in the soil, so it has none. Like a vanilla potted
    # plant it has no item and drops the flower pot and the axocactus.
    small = [
        {'from': [6.5, 13, 5.8], 'to': [7.5, 14, 6], 'faces': {
            side: {'uv': [0, 0, 1, 1], 'texture': '#eye'} for side in ('north', 'west', 'east', 'up', 'down')}},
        {'from': [8.5, 13, 5.8], 'to': [9.5, 14, 6], 'faces': {
            side: {'uv': [0, 0, 1, 1], 'texture': '#eye'} for side in ('north', 'west', 'east', 'up', 'down')}},
        gill([6.75, 16, 8], [9.25, 17, 8], (3, 37, 11, 40)),
        gill([4.75, 12.5, 8], [6, 15.5, 8], (0, 40, 3, 47)),
        gill([10, 12.5, 8], [11.25, 15.5, 8], (11, 40, 14, 47))]
    write(f'{A}/models/block/potted_axocactus_face.json', {'parent': 'minecraft:block/block', 'ambientocclusion': False,
                                                            'textures': textures, 'elements': small})
    write(f'{A}/blockstates/potted_axocactus.json', {'multipart': [{'apply': {'model': 'minecraft:block/potted_cactus'}}] + [
        {'when': {'facing': facing}, 'apply': {'model': f'{NS}:block/potted_axocactus_face', **({'y': y} if y else {})}}
        for facing, y in rotations.items()]})
    write(f'{D}/loot_table/blocks/potted_axocactus.json', {
        'type': 'minecraft:block',
        'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': item}],
                   'condition': {'type': 'minecraft:survives_explosion'}}
                  for item in ('minecraft:flower_pot', f'{NS}:axocactus')],
        'random_sequence': f'{NS}:blocks/potted_axocactus'})
    write(f'{R}/data/minecraft/tags/block/flower_pots.json', {'replace': False, 'values': [f'{NS}:potted_axocactus']})
    en[f'block.{NS}.potted_axocactus'] = 'Potted Axocactus'
    sv[f'block.{NS}.potted_axocactus'] = 'Axokaktus i kruka'


def axolotl_dimension(en, sv):
    """The Axolotl Dimension: land like the overworld's, with seas, made of axolotl head blocks: four forests
    in different colours, a desert of axocacti, snowy mountains and an ocean of palm islands, and three
    times the ores."""
    W = f'{D}/worldgen'
    # The portal: vanilla's nether portal shape with our own golden swirl.
    for axis, model in (('x', 'nether_portal_ns'), ('z', 'nether_portal_ew')):
        write(f'{A}/models/block/axolotl_portal_{model.split("_")[-1]}.json', {
            'parent': f'minecraft:block/{model}',
            'textures': {'portal': f'{NS}:block/axolotl_portal', 'particle': f'{NS}:block/axolotl_portal'}})
    write(f'{A}/blockstates/axolotl_portal.json', {'variants': {
        'axis=x': {'model': f'{NS}:block/axolotl_portal_ns'}, 'axis=z': {'model': f'{NS}:block/axolotl_portal_ew'}}})
    en[f'block.{NS}.axolotl_portal'] = 'Axolotl Portal'
    sv[f'block.{NS}.axolotl_portal'] = 'Axolotlportal'
    write(f'{D}/tags/block/axolotl_portal_frame.json', {'values': [f'{NS}:{v}_axolotl_head_block' for v, _, _ in VARIANTS]})

    # Overworld-like, with a pink sky and fog.
    write(f'{D}/dimension_type/{DIMENSION}.json', {
        'ambient_light': 0.0,
        'attributes': {
            'minecraft:gameplay/nether_portal_spawns_piglin': False,
            'minecraft:gameplay/respawn_anchor_works': False,
            'minecraft:visual/cloud_color': '#ccfff0f6',
            'minecraft:visual/fog_color': '#ffd9ea',
            'minecraft:visual/sky_color': '#ffb0d0',
        },
        'coordinate_scale': 1.0, 'default_clock': 'minecraft:overworld', 'has_ceiling': False,
        'has_ender_dragon_fight': False, 'has_skylight': True, 'height': 384, 'logical_height': 384, 'min_y': -64,
        'infiniburn': '#minecraft:infiniburn_overworld',
        'monster_spawn_block_light_limit': 0,
        'monster_spawn_light_level': {'type': 'minecraft:uniform', 'min_inclusive': 0, 'max_inclusive': 7},
        'timelines': '#minecraft:in_overworld'})
    write(f'{D}/dimension/{DIMENSION}.json', {
        'type': f'{NS}:{DIMENSION}',
        'generator': {'type': 'minecraft:noise',
                      'biome_source': {'type': 'minecraft:multi_noise', 'biomes': [
                          {'biome': f'{NS}:{name}', 'parameters': {
                              'temperature': t, 'humidity': h, 'continentalness': c, 'erosion': e,
                              'weirdness': [-1.2, 1.2], 'depth': 0.0, 'offset': 0.0}}
                          for name, t, h, c, e in BIOME_CLIMATES]},
                      'settings': f'{NS}:{DIMENSION}'}})
    write(f'{W}/noise_settings/{DIMENSION}.json', overworld_noise_settings(f'{NS}:{DIMENSION}'))
    write(f'{W}/material_rule/{DIMENSION}.json', {'type': 'minecraft:sequence', 'sequence': [
        'minecraft:bedrock_floor',
        {'type': 'minecraft:condition', 'if_true': {'type': 'minecraft:above_preliminary_surface'},
         'then_run': {'type': 'minecraft:sequence', 'sequence': biome_surfaces()}},
        'minecraft:overworld/underground']})

    # Each forest's trees: straight trunks with round crowns, in its own colours.
    for name, _, _, ground, trunk, crown, _ in FORESTS:
        tree = forest_tree(name)
        write(f'{W}/feature/{tree}.json', {
            'type': 'minecraft:tree',
            'below_trunk_provider': {'type': 'minecraft:rule_based', 'rules': []},
            'decorators': [],
            'foliage_placer': {'type': 'minecraft:blob_foliage_placer', 'height': 3, 'offset': 0, 'radius': 2},
            'foliage_provider': tree_block_state(crown),
            'ignore_vines': True,
            'minimum_size': {'type': 'minecraft:two_layers_feature_size'},
            'trunk_placer': {'type': 'minecraft:straight_trunk_placer', 'base_height': 4, 'height_rand_a': 3, 'height_rand_b': 0},
            'trunk_provider': tree_block_state(trunk)})
        write(f'{W}/placed_feature/{tree}s.json', tree_placement(tree, 6, f'{NS}:{ground}_axolotl_head_block'))
    # A few pointed trees on the mountains' lower slopes: brown trunks, cyan crowns.
    write(f'{W}/feature/axolotl_mountain_tree.json', {
        'type': 'minecraft:tree',
        'below_trunk_provider': {'type': 'minecraft:rule_based', 'rules': []},
        'decorators': [],
        'foliage_placer': {'type': 'minecraft:spruce_foliage_placer', 'offset': uniform(0, 1), 'radius': uniform(2, 3),
                           'trunk_height': uniform(1, 2)},
        'foliage_provider': tree_block_state('cyan'),
        'ignore_vines': True,
        'minimum_size': {'type': 'minecraft:two_layers_feature_size', 'limit': 2, 'upper_size': 2},
        'trunk_placer': {'type': 'minecraft:straight_trunk_placer', 'base_height': 5, 'height_rand_a': 2, 'height_rand_b': 1},
        'trunk_provider': tree_block_state('wild')})
    write(f'{W}/placed_feature/axolotl_mountain_trees.json',
          tree_placement('axolotl_mountain_tree', 2, f'{NS}:{MOUNTAIN_GROUND}_axolotl_head_block'))
    # Axocacti in the desert, in patches like vanilla's cacti.
    write(f'{W}/feature/axocactus.json', {'type': f'{NS}:axocactus'})
    write(f'{W}/placed_feature/axocacti.json', {'feature': f'{NS}:axocactus', 'placement': [
        {'type': 'minecraft:rarity_filter', 'chance': 2}, {'type': 'minecraft:in_square'},
        {'type': 'minecraft:heightmap', 'heightmap': 'MOTION_BLOCKING'}, {'type': 'minecraft:biome'},
        {'type': 'minecraft:count', 'count': 10},
        {'type': 'minecraft:offset', 'x': int_trapezoid(-7, 7), 'y': int_trapezoid(-3, 3), 'z': int_trapezoid(-7, 7)}]})
    # Tropical islands with axolotl palms in the ocean.
    write(f'{W}/feature/axolotl_island.json', {'type': f'{NS}:axolotl_island'})
    write(f'{W}/placed_feature/axolotl_islands.json', {'feature': f'{NS}:axolotl_island', 'placement': [
        {'type': 'minecraft:rarity_filter', 'chance': 14}, {'type': 'minecraft:in_square'},
        {'type': 'minecraft:heightmap', 'heightmap': 'OCEAN_FLOOR_WG'}, {'type': 'minecraft:biome'}]})
    ores = []
    for name, feature, count, height in ORES:
        if isinstance(count, int):
            frequency = {'type': 'minecraft:count', 'count': count * ORE_DENSITY}
        elif count[0] == 'uniform':
            frequency = {'type': 'minecraft:count', 'count': {'type': 'minecraft:uniform',
                                                             'min_inclusive': count[1] * ORE_DENSITY, 'max_inclusive': count[2] * ORE_DENSITY}}
        else:
            frequency = {'type': 'minecraft:rarity_filter', 'chance': max(1, count[1] // ORE_DENSITY)}
        write(f'{W}/placed_feature/axolotl_{name}.json', {'feature': f'minecraft:{feature}', 'placement': [
            frequency, {'type': 'minecraft:in_square'}, {'type': 'minecraft:height_range', 'height': height}, {'type': 'minecraft:biome'}]})
        ores.append(f'{NS}:axolotl_{name}')
    # Steps: raw generation, lakes, local modifications, underground structures, surface structures,
    # strongholds, underground ores, underground decoration, fluid springs, vegetal decoration, top layer.
    buildings = [f'{NS}:{b}' for b, _ in BUILDINGS]
    schools = [f'{NS}:axolotl_schools']
    cows = spawn('axolotl_cow', 8, 2, 4)
    for name, en_name, sv_name, *_ in FORESTS:
        write(f'{W}/biome/{name}.json', dimension_biome(
            [[], [f'{NS}:axolotl_pond'], [], [], [], [], ores, [], ['minecraft:spring_water'],
             [f'{NS}:{forest_tree(name)}s'] + buildings + schools, []], creatures=[cows]))
        en[f'biome.{NS}.{name}'] = en_name
        sv[f'biome.{NS}.{name}'] = sv_name
    write(f'{W}/biome/axolotl_desert.json', dimension_biome(
        [[], [], [], [], [], [], ores, [], [], [f'{NS}:axocacti'] + buildings + schools, []],
        temperature=2.0, downfall=0.0, precipitation=False))
    write(f'{W}/biome/axolotl_mountains.json', dimension_biome(
        [[], [], [], [], [], [], ores, [], ['minecraft:spring_water'], [f'{NS}:axolotl_mountain_trees'] + buildings + schools, []],
        temperature=0.3, creatures=[spawn('axolotl_sheep', 12, 2, 4)]))
    write(f'{W}/biome/axolotl_ocean.json', dimension_biome(
        [[], [], [], [], [], [], ores, [], [], [f'{NS}:axolotl_islands', f'{NS}:axolotl_ocean_schools'], []],
        tropical_fish=True, creatures=[spawn('axolotl_turtle', 5, 2, 5)]))
    # The meadow: flat pink ground, flowers everywhere and a rare lone tree, with axolotl horses and cows.
    write(f'{W}/feature/axolotl_meadow_flowers.json', {'type': 'minecraft:simple_block', 'to_place': {
        'type': 'minecraft:weighted', 'entries': [
            {'weight': w, 'data': f'minecraft:{flower}'} for flower, w in MEADOW_FLOWERS]}})
    write(f'{W}/placed_feature/axolotl_meadow_flowers.json', {'feature': f'{NS}:axolotl_meadow_flowers', 'placement': [
        {'type': 'minecraft:in_square'}, {'type': 'minecraft:heightmap', 'heightmap': 'MOTION_BLOCKING'}, {'type': 'minecraft:biome'},
        {'type': 'minecraft:count', 'count': 128},
        {'type': 'minecraft:offset', 'x': int_trapezoid(-6, 6), 'y': int_trapezoid(-2, 2), 'z': int_trapezoid(-6, 6)},
        {'type': 'minecraft:block_predicate_filter', 'predicate': {'type': 'minecraft:matching_block_tag', 'tag': 'minecraft:air'}}]})
    meadow_tree = {'feature': f'{NS}:axolotl_tree', 'placement': [
        {'type': 'minecraft:rarity_filter', 'chance': 6}, *tree_placement('axolotl_tree', 1, f'{NS}:{MEADOW_GROUND}_axolotl_head_block')['placement'][1:]]}
    write(f'{W}/placed_feature/axolotl_meadow_trees.json', meadow_tree)
    write(f'{W}/biome/axolotl_meadow.json', dimension_biome(
        [[], [f'{NS}:axolotl_pond'], [], [], [], [], ores, [], ['minecraft:spring_water'],
         [f'{NS}:axolotl_meadow_trees', f'{NS}:axolotl_meadow_flowers'] + buildings + schools, []],
        creatures=[spawn('axolotl_horse', 10, 2, 6), spawn('axolotl_cow', 4, 2, 4)]))
    # Flowers grow on the dimension's ground: every head block supports vegetation.
    write(f'{R}/data/minecraft/tags/block/supports_vegetation.json', {'replace': False, 'values': [
        f'{NS}:{v}_axolotl_head_block' for v in ('lucy', 'wild', 'gold', 'cyan', 'blue')]})
    for name, en_name, sv_name in (('axolotl_meadow', 'Axolotl Meadow', 'Axolotläng'),
                                   ('axolotl_desert', 'Axolotl Desert', 'Axolotlöken'),
                                   ('axolotl_mountains', 'Axolotl Mountains', 'Axolotlberg'),
                                   ('axolotl_ocean', 'Axolotl Ocean', 'Axolotlhav')):
        en[f'biome.{NS}.{name}'] = en_name
        sv[f'biome.{NS}.{name}'] = sv_name
    axolotl_dimension_life(W)
    en[f'entity.{NS}.axolotl_dragon'] = 'Axolotl Dragon'
    sv[f'entity.{NS}.axolotl_dragon'] = 'Axolotldrake'


# The axolotl mobs: (entity, English, Swedish, vanilla mob whose loot it drops).
MOBS = [('axolotl_cow', 'Axolotl Cow', 'Axolotlko', 'cow'),
        ('axolotl_horse', 'Axolotl Horse', 'Axolotlhäst', 'horse'),
        ('axolotl_sheep', 'Axolotl Sheep', 'Axolotlfår', 'sheep'),
        ('axolotl_turtle', 'Axolotl Turtle', 'Axolotlsköldpadda', 'turtle'),
        ('enderlotl', 'Enderlotl', 'Enderlotl', 'enderman'),
        ('axolotl_villager', 'Axolotl Villager', 'Axolotlbybo', None)]


def axolotl_mobs(en, sv):
    """The Axolotl Dimension's mobs drop what the vanilla mobs do (the loot tables are read from the vanilla jar),
    except that enderlotls drop axolotl pearls instead of ender pearls. The axolotl pearl is thrown like an
    ender pearl (texture from tools/MakePearlTexture.java)."""
    import zipfile
    jar = os.path.expanduser('~/.gradle/caches/fabric-loom/26.3/minecraft-common.jar')
    with zipfile.ZipFile(jar) as z:
        for name, en_name, sv_name, vanilla in MOBS:
            en[f'entity.{NS}.{name}'] = en_name
            sv[f'entity.{NS}.{name}'] = sv_name
            if vanilla is None:
                continue
            table = json.loads(z.read(f'data/minecraft/loot_table/entities/{vanilla}.json'))
            table['random_sequence'] = f'{NS}:entities/{name}'
            text = json.dumps(table).replace('"minecraft:ender_pearl"', f'"{NS}:axolotl_pearl"')
            write(f'{D}/loot_table/entities/{name}.json', json.loads(text))
    write(f'{A}/items/axolotl_pearl.json', {'model': {'type': 'minecraft:model', 'model': f'{NS}:item/axolotl_pearl'}})
    write(f'{A}/models/item/axolotl_pearl.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{NS}:item/axolotl_pearl'}})
    en[f'item.{NS}.axolotl_pearl'] = 'Axolotl Pearl'
    sv[f'item.{NS}.axolotl_pearl'] = 'Axolotlpärla'


# The meadow's flowers, mostly pink, and how common each is.
MEADOW_FLOWERS = [('pink_tulip', 6), ('allium', 5), ('azure_bluet', 3), ('oxeye_daisy', 3), ('cornflower', 2),
                  ('dandelion', 2), ('poppy', 1), ('short_grass', 8)]


# The strange buildings (features in AxolotlDimensionFeatures) and how rare each is, in chunks.
BUILDINGS = [('axolotl_head_house', 48), ('axolotl_upside_down_tower', 64), ('axolotl_aquarium', 56)]


def axolotl_dimension_life(W):
    """Axolotls, ponds for them, and the strange buildings with chests of the mod's things."""
    # Axolotls spawn on the river beds, whatever colour they are, as on clay in lush caves.
    write(f'{R}/data/minecraft/tags/block/axolotls_spawnable_on.json', {'replace': False,
          'values': [f'{NS}:{v}_axolotl_head_block' for v, _, _ in VARIANTS]})
    write(f'{W}/feature/axolotl_pond.json', {
        'type': 'minecraft:lake',
        'barrier': ground_block_state('blue'),
        'can_place_feature': {'type': 'minecraft:true'},
        'can_replace_with_air_or_fluid': {'type': 'minecraft:not', 'predicate': {
            'type': 'minecraft:matching_block_tag', 'tag': 'minecraft:features_cannot_replace'}},
        'can_replace_with_barrier': {'type': 'minecraft:not', 'predicate': {
            'type': 'minecraft:matching_block_tag', 'tag': 'minecraft:features_cannot_replace'}},
        'fluid': {'id': 'minecraft:water', 'properties': {'level': '0'}}})
    write(f'{W}/placed_feature/axolotl_pond.json', {'feature': f'{NS}:axolotl_pond', 'placement': [
        {'type': 'minecraft:rarity_filter', 'chance': 6}, {'type': 'minecraft:in_square'},
        {'type': 'minecraft:heightmap', 'heightmap': 'WORLD_SURFACE_WG'}, {'type': 'minecraft:biome'}]})
    write(f'{W}/feature/axolotl_school.json', {'type': f'{NS}:axolotl_school'})
    # Three schools a chunk in the rivers and ponds; in the open sea, one now and then.
    for name, frequency in (('axolotl_schools', {'type': 'minecraft:count', 'count': 3}),
                            ('axolotl_ocean_schools', {'type': 'minecraft:rarity_filter', 'chance': 3})):
        write(f'{W}/placed_feature/{name}.json', {'feature': f'{NS}:axolotl_school', 'placement': [
            frequency, {'type': 'minecraft:in_square'},
            {'type': 'minecraft:heightmap', 'heightmap': 'OCEAN_FLOOR'},
            {'type': 'minecraft:block_predicate_filter', 'predicate': {'type': 'minecraft:matching_fluids', 'fluids': 'minecraft:water'}},
            {'type': 'minecraft:biome'}]})
    for name, chance in BUILDINGS:
        write(f'{W}/feature/{name}.json', {'type': f'{NS}:{name}'})
        write(f'{W}/placed_feature/{name}.json', {'feature': f'{NS}:{name}', 'placement': [
            {'type': 'minecraft:rarity_filter', 'chance': chance}, {'type': 'minecraft:in_square'},
            {'type': 'minecraft:heightmap', 'heightmap': 'OCEAN_FLOOR'}, {'type': 'minecraft:biome'}]})

    def item(name, weight, lo=1, hi=1):
        entry = {'type': 'minecraft:item', 'name': name, 'weight': weight}
        if hi > 1:
            entry['modifier'] = {'type': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': lo, 'max': hi}}
        return entry
    mod = []
    for v, _, _ in VARIANTS:
        mod += [item(f'{NS}:{v}_axolotl_{piece}', 6) for piece in ('hood', 'sweater', 'pants', 'slippers')]
        mod += [item(f'{NS}:{v}_axolotl_boat', 5), item(f'{NS}:{v}_axolotl_minecart', 3),
                item(f'{NS}:{v}_axolotl_bed', 4), item(f'{NS}:{v}_baby_axolotl_bed', 3),
                item(f'{NS}:{v}_axolotl_cushion', 4), item(f'{NS}:{v}_axolotl_chest', 3),
                item(f'{NS}:{v}_axolotl_lantern', 3, 1, 3), item(f'{NS}:{v}_baby_axolotl_lantern', 3, 1, 3),
                item(f'{NS}:potted_{v}_axolotl', 3), item(f'{NS}:potted_{v}_baby_axolotl', 3),
                item(f'{NS}:{v}_axolotl_head_block', 4, 4, 16)]
    mod += [item(f'{NS}:{m}_axolotl_statue', w) for m, w in (('copper', 3), ('iron', 2), ('golden', 1))]
    treasure = [item('minecraft:axolotl_bucket', 10), item('minecraft:tropical_fish_bucket', 6),
                item('minecraft:gold_ingot', 15, 2, 7), item('minecraft:iron_ingot', 15, 2, 8),
                item('minecraft:diamond', 5, 1, 3), item('minecraft:golden_apple', 6),
                item('minecraft:name_tag', 6), item('minecraft:emerald', 8, 1, 5)]
    write(f'{D}/loot_table/chests/axolotl_dimension_building.json', {'type': 'minecraft:chest', 'pools': [
        {'rolls': {'type': 'minecraft:uniform', 'min': 3, 'max': 6}, 'entries': mod},
        {'rolls': {'type': 'minecraft:uniform', 'min': 2, 'max': 4}, 'entries': treasure}]})


TOOLS = os.path.dirname(os.path.abspath(__file__))
# Mostly land: continentalness is squeezed from [-1, 1] into [LAND_MIN, 1], so there are seas (below the
# coast, -0.19) but few, and no deep oceans. Rivers still cut through where the ridges noise makes valleys.
LAND_MIN = -0.7


def overworld_density(text):
    """Points vanilla overworld density function references at our copies."""
    return text.replace('"minecraft:overworld/', f'"{NS}:{DIMENSION}/')


def overworld_noise_settings(material_rule):
    """Vanilla's overworld noise settings and density functions (copied to tools/overworld_noise_settings.json
    and tools/overworld_density_functions), with our own surface and fewer seas."""
    source = os.path.join(TOOLS, 'overworld_density_functions')
    for root, _, files in os.walk(source):
        for name in files:
            relative = os.path.relpath(os.path.join(root, name), source)
            with open(os.path.join(root, name)) as f:
                function = json.loads(overworld_density(f.read()))
            if relative == 'continents.json':
                half = (1 - LAND_MIN) / 2
                function = {'type': 'minecraft:cache', 'input': {
                    'type': 'minecraft:add', 'left': 1 - half,
                    'right': {'type': 'minecraft:mul', 'left': half, 'right': function['input']}}}
            write(f'{D}/worldgen/density_function/{DIMENSION}/{relative}', function)
    with open(os.path.join(TOOLS, 'overworld_noise_settings.json')) as f:
        settings = json.loads(overworld_density(f.read()))
    settings['material_rule'] = material_rule
    # Below the surface (and above the deepslate), axolotl chiseled stone instead of stone.
    settings['default_block'] = f'{NS}:{CHISELED_STONE}'
    return settings


if __name__ == '__main__':
    main()
