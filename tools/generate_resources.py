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
    axolotl_beds(en, sv)
    axolotl_cushions(en, sv)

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
        flat(4.5, 10, 11.5, 16, (2, 31, 8, 36), rotation=90),
        {'from': [4.5, 3, 16.02], 'to': [11.5, 9, 16.02], 'shade': True, 'faces': {
            'south': {'uv': [8 / 4, 31 / 4, 14 / 4, 36 / 4], 'rotation': 90, 'texture': '#axolotl'}}},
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
        (c - 1.5 * k, z0 + 12 * k, c + 1.5 * k, z0 + 20 * k, (10, 17, 18, 20), 90, 9.02),     # tail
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


if __name__ == '__main__':
    main()
