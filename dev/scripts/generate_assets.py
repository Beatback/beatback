from json import dump

COLORS = [
    "red",
    "orange",
    "yellow",
    "green",
    "lime",
    "light_blue",
    "cyan",
    "blue",
    "purple",
    "magenta",
    "pink",
    "gray",
    "light_gray",
    "white",
    "black",
    "brown"
]
PAD_COLORS = [
    "green",
    "yellow",
    "red"
]

for c in COLORS:
    with open(f"../corebundle/src/main/resources/assets/beatback/blockstates/{c}_block.json", "w+") as f:
        dump(
            {
                "variants": {
                    "": {
                        "model": f"beatback:block/{c}_block"
                    }
                }
            },
        f, indent=4)
    with open(f"../corebundle/src/main/resources/assets/beatback/blockstates/{c}_empty_block.json", "w+") as f:
        dump(
            {
                "variants": {
                    "": {
                        "model": f"beatback:block/{c}_empty_block"
                    }
                }
            },
        f, indent=4)
    with open(f"../corebundle/src/main/resources/assets/beatback/blockstates/{c}_spike_block.json", "w+") as f:
        dump(
            {
                "variants": {
                    "face=floor,facing=north": { "model": f"beatback:block/{c}_spike_block" },
                    "face=floor,facing=east":  { "model": f"beatback:block/{c}_spike_block", "y": 90 },
                    "face=floor,facing=south": { "model": f"beatback:block/{c}_spike_block", "y": 180 },
                    "face=floor,facing=west":  { "model": f"beatback:block/{c}_spike_block", "y": 270 },

                    "face=wall,facing=north": { "model": f"beatback:block/{c}_spike_block", "x": 90 },
                    "face=wall,facing=east":  { "model": f"beatback:block/{c}_spike_block", "x": 90, "y": 90 },
                    "face=wall,facing=south": { "model": f"beatback:block/{c}_spike_block", "x": 90, "y": 180 },
                    "face=wall,facing=west":  { "model": f"beatback:block/{c}_spike_block", "x": 90, "y": 270 },

                    "face=ceiling,facing=north": { "model": f"beatback:block/{c}_spike_block", "x": 180 },
                    "face=ceiling,facing=east":  { "model": f"beatback:block/{c}_spike_block", "x": 180, "y": 90 },
                    "face=ceiling,facing=south": { "model": f"beatback:block/{c}_spike_block", "x": 180, "y": 180 },
                    "face=ceiling,facing=west":  { "model": f"beatback:block/{c}_spike_block", "x": 180, "y": 270 }
                }
            },
        f, indent=4)
    with open(f"../corebundle/src/main/resources/assets/beatback/models/block/{c}_block.json", "w+") as f:
        dump(
            {
                "parent": "minecraft:block/cube_all",
                "textures": {
                    "all": f"beatback:block/{c}"
                }
            },
        f, indent=4)
    with open(f"../corebundle/src/main/resources/assets/beatback/models/block/{c}_empty_block.json", "w+") as f:
        dump(
            {
                "parent": "beatback:block/empty_block",
                "textures": {
                    "0": f"beatback:block/{c}",
                    "particle": f"beatback:block/{c}"
                }
            },
        f, indent=4)
    with open(f"../corebundle/src/main/resources/assets/beatback/models/item/{c}_block_item.json", "w+") as f:
        dump(
            {
                "parent": f"beatback:block/{c}_block"
            },
        f, indent=4)
    with open(f"../corebundle/src/main/resources/assets/beatback/models/item/{c}_empty_block.json", "w+") as f:
        dump(
            {
                "parent": f"beatback:block/{c}_empty_block", 
                "display": {
                    "gui": {
                        "rotation": [ 30, 225, 0 ],
                        "translation": [ 0, 0, 0],
                        "scale":[ 0.625, 0.625, 0.625 ]
                    },
                    "ground": {
                        "rotation": [ 0, 0, 0 ],
                        "translation": [ 0, 3, 0],
                        "scale":[ 0.25, 0.25, 0.25 ]
                    },
                    "fixed": {
                        "rotation": [ 0, 0, 0 ],
                        "translation": [ 0, 0, 0],
                        "scale":[ 0.5, 0.5, 0.5 ]
                    },
                    "thirdperson_righthand": {
                        "rotation": [ 75, 45, 0 ],
                        "translation": [ 0, 2.5, 0],
                        "scale": [ 0.375, 0.375, 0.375 ]
                    },
                    "firstperson_righthand": {
                        "rotation": [ 0, 45, 0 ],
                        "translation": [ 0, 0, 0 ],
                        "scale": [ 0.40, 0.40, 0.40 ]
                    },
                    "firstperson_lefthand": {
                        "rotation": [ 0, 225, 0 ],
                        "translation": [ 0, 0, 0 ],
                        "scale": [ 0.40, 0.40, 0.40 ]
                    }
                }
            },
        f, indent=4)
    with open(f"../corebundle/src/main/resources/assets/beatback/items/{c}_empty_block.json", "w+") as f:
        dump(
            {
                "model": {
                    "type": "minecraft:model",
                    "model": f"beatback:item/{c}_empty_block"
                }
            },
        f, indent=4)
    with open(f"../corebundle/src/main/resources/assets/beatback/models/block/{c}_spike_block.json", "w+") as f:
        dump(
            {
                "loader": "neoforge:obj",
                "model": "beatback:models/block/spike_block.obj",
                "textures": {
                    "0": f"beatback:block/{c}",
                    "particle": f"beatback:block/{c}"
                }
            },
        f, indent=4)
    with open(f"../corebundle/src/main/resources/assets/beatback/models/item/{c}_spike_block.json", "w+") as f:
        dump(
            {
                "parent": f"beatback:block/{c}_spike_block", 
                "display": {
                    "gui": {
                        "rotation": [ 30, 225, 0 ],
                        "translation": [ 0, 0, 0],
                        "scale":[ 0.625, 0.625, 0.625 ]
                    },
                    "ground": {
                        "rotation": [ 0, 0, 0 ],
                        "translation": [ 0, 3, 0],
                        "scale":[ 0.25, 0.25, 0.25 ]
                    },
                    "fixed": {
                        "rotation": [ 0, 0, 0 ],
                        "translation": [ 0, 0, 0],
                        "scale":[ 0.5, 0.5, 0.5 ]
                    },
                    "thirdperson_righthand": {
                        "rotation": [ 75, 45, 0 ],
                        "translation": [ 0, 2.5, 0],
                        "scale": [ 0.375, 0.375, 0.375 ]
                    },
                    "firstperson_righthand": {
                        "rotation": [ 0, 45, 0 ],
                        "translation": [ 0, 0, 0 ],
                        "scale": [ 0.40, 0.40, 0.40 ]
                    },
                    "firstperson_lefthand": {
                        "rotation": [ 0, 225, 0 ],
                        "translation": [ 0, 0, 0 ],
                        "scale": [ 0.40, 0.40, 0.40 ]
                    }
                }
            },
        f, indent=4)
    with open(f"../corebundle/src/main/resources/assets/beatback/items/{c}_spike_block.json", "w+") as f:
        dump(
            {
                "model": {
                    "type": "minecraft:model",
                    "model": f"beatback:item/{c}_spike_block"
                }
            },
        f, indent=4)
    with open(f"../corebundle/src/main/resources/assets/beatback/models/block/{c}_slope_block.json", "w+") as f:
        dump(
            {
                "loader": "neoforge:obj",
                "model": "beatback:models/block/slope_block.obj",
                "textures": {
                    "0": f"beatback:block/{c}",
                    "particle": f"beatback:block/{c}"
                }
            },
        f, indent=4)
    with open(f"../corebundle/src/main/resources/assets/beatback/models/item/{c}_slope_block.json", "w+") as f:
        dump(
            {
                "parent": f"beatback:block/{c}_slope_block", 
                "display": {
                    "gui": {
                        "rotation": [ 30, 225, 0 ],
                        "translation": [ 0, 0, 0],
                        "scale":[ 0.625, 0.625, 0.625 ]
                    },
                    "ground": {
                        "rotation": [ 0, 0, 0 ],
                        "translation": [ 0, 3, 0],
                        "scale":[ 0.25, 0.25, 0.25 ]
                    },
                    "fixed": {
                        "rotation": [ 0, 0, 0 ],
                        "translation": [ 0, 0, 0],
                        "scale":[ 0.5, 0.5, 0.5 ]
                    },
                    "thirdperson_righthand": {
                        "rotation": [ 75, 45, 0 ],
                        "translation": [ 0, 2.5, 0],
                        "scale": [ 0.375, 0.375, 0.375 ]
                    },
                    "firstperson_righthand": {
                        "rotation": [ 0, 45, 0 ],
                        "translation": [ 0, 0, 0 ],
                        "scale": [ 0.40, 0.40, 0.40 ]
                    },
                    "firstperson_lefthand": {
                        "rotation": [ 0, 225, 0 ],
                        "translation": [ 0, 0, 0 ],
                        "scale": [ 0.40, 0.40, 0.40 ]
                    }
                }
            },
        f, indent=4)
    with open(f"../corebundle/src/main/resources/assets/beatback/items/{c}_slope_block.json", "w+") as f:
        dump(
            {
                "model": {
                    "type": "minecraft:model",
                    "model": f"beatback:item/{c}_slope_block"
                }
            },
        f, indent=4)
    with open(f"../corebundle/src/main/resources/assets/beatback/blockstates/{c}_slope_block.json", "w+") as f:
        dump(
            {
                "variants": {
                    "facing=east,half=bottom":  { "model": f"beatback:block/{c}_slope_block", "y": 0 },
                    "facing=west,half=bottom":  { "model": f"beatback:block/{c}_slope_block", "y": 180 },
                    "facing=south,half=bottom": { "model": f"beatback:block/{c}_slope_block", "y": 90 },
                    "facing=north,half=bottom": { "model": f"beatback:block/{c}_slope_block", "y": 270 },

                    "facing=east,half=top":  { "model": f"beatback:block/{c}_slope_block", "x": 180, "y": 0 },
                    "facing=west,half=top":  { "model": f"beatback:block/{c}_slope_block", "x": 180, "y": 180 },
                    "facing=south,half=top": { "model": f"beatback:block/{c}_slope_block", "x": 180, "y": 90 },
                    "facing=north,half=top": { "model": f"beatback:block/{c}_slope_block", "x": 180, "y": 270 }
                }
            },
        f, indent=4)
    with open(f"../corebundle/src/main/resources/assets/beatback/models/block/{c}_slab_block.json", "w+") as f:
        dump(
            {
                "parent": "minecraft:block/slab",
                "textures": {
                    "bottom": f"beatback:block/{c}",
                    "side": f"beatback:block/{c}",
                    "top": f"beatback:block/{c}",
                    "particle": f"beatback:block/{c}"
                }
            },
        f, indent=4)
    with open(f"../corebundle/src/main/resources/assets/beatback/models/block/{c}_slab_block_top.json", "w+") as f:
        dump(
            {
                "parent": "minecraft:block/slab_top",
                "textures": {
                    "bottom": f"beatback:block/{c}",
                    "side": f"beatback:block/{c}",
                    "top": f"beatback:block/{c}",
                    "particle": f"beatback:block/{c}"
                }
            },
        f, indent=4)
    with open(f"../corebundle/src/main/resources/assets/beatback/blockstates/{c}_slab_block.json", "w+") as f:
        dump(
            {
                "variants": {
                    "type=bottom": {
                        "model": f"beatback:block/{c}_slab_block"
                    },
                    "type=double": {
                        "model": f"beatback:block/{c}_block"
                    },
                    "type=top": {
                        "model": f"beatback:block/{c}_slab_block_top"
                    }
                }
            },
        f, indent=4)
    with open(f"../corebundle/src/main/resources/assets/beatback/blockstates/{c}_empty_slab_block.json", "w+") as f:
        dump(
            {
                "variants": {
                    "type=bottom": {
                        "model": f"beatback:block/{c}_empty_slab_block"
                    },
                    "type=double": {
                        "model": f"beatback:block/{c}_empty_block"
                    },
                    "type=top": {
                        "model": f"beatback:block/{c}_empty_slab_block_top"
                    }
                }
            },
        f, indent=4)
    with open(f"../corebundle/src/main/resources/assets/beatback/models/block/{c}_empty_slab_block.json", "w+") as f:
        dump(
            {
                "parent": "beatback:block/empty_slab_block",
                "textures": {
                    "0": f"beatback:block/{c}",
                    "particle": f"beatback:block/{c}"
                }
            },
        f, indent=4)
    with open(f"../corebundle/src/main/resources/assets/beatback/models/block/{c}_empty_slab_block_top.json", "w+") as f:
        dump(
            {
                "parent": "beatback:block/empty_slab_block_top",
                "textures": {
                    "0": f"beatback:block/{c}",
                    "particle": f"beatback:block/{c}"
                }
            },
        f, indent=4)
    with open(f"../corebundle/src/main/resources/assets/beatback/models/item/{c}_empty_slab_block.json", "w+") as f:
        dump(
            {
                "parent": f"beatback:block/{c}_empty_slab_block", 
                "display": {
                    "gui": {
                        "rotation": [ 30, 225, 0 ],
                        "translation": [ 0, 0, 0],
                        "scale":[ 0.625, 0.625, 0.625 ]
                    },
                    "ground": {
                        "rotation": [ 0, 0, 0 ],
                        "translation": [ 0, 3, 0],
                        "scale":[ 0.25, 0.25, 0.25 ]
                    },
                    "fixed": {
                        "rotation": [ 0, 0, 0 ],
                        "translation": [ 0, 0, 0],
                        "scale":[ 0.5, 0.5, 0.5 ]
                    },
                    "thirdperson_righthand": {
                        "rotation": [ 75, 45, 0 ],
                        "translation": [ 0, 2.5, 0],
                        "scale": [ 0.375, 0.375, 0.375 ]
                    },
                    "firstperson_righthand": {
                        "rotation": [ 0, 45, 0 ],
                        "translation": [ 0, 0, 0 ],
                        "scale": [ 0.40, 0.40, 0.40 ]
                    },
                    "firstperson_lefthand": {
                        "rotation": [ 0, 225, 0 ],
                        "translation": [ 0, 0, 0 ],
                        "scale": [ 0.40, 0.40, 0.40 ]
                    }
                }
            },
        f, indent=4)
    with open(f"../corebundle/src/main/resources/assets/beatback/items/{c}_empty_slab_block.json", "w+") as f:
        dump(
            {
                "model": {
                    "type": "minecraft:model",
                    "model": f"beatback:item/{c}_empty_slab_block"
                }
            },
        f, indent=4)
for c in PAD_COLORS:
    with open(f"../corebundle/src/main/resources/assets/beatback/blockstates/{c}_pad.json", "w+") as f:
        dump(
            {
                "variants": {
                    "face=floor,facing=north": { "model": f"beatback:block/{c}_pad" },
                    "face=floor,facing=east":  { "model": f"beatback:block/{c}_pad", "y": 90 },
                    "face=floor,facing=south": { "model": f"beatback:block/{c}_pad", "y": 180 },
                    "face=floor,facing=west":  { "model": f"beatback:block/{c}_pad", "y": 270 },

                    "face=wall,facing=north": { "model": f"beatback:block/{c}_pad", "x": 90 },
                    "face=wall,facing=east":  { "model": f"beatback:block/{c}_pad", "x": 90, "y": 90 },
                    "face=wall,facing=south": { "model": f"beatback:block/{c}_pad", "x": 90, "y": 180 },
                    "face=wall,facing=west":  { "model": f"beatback:block/{c}_pad", "x": 90, "y": 270 },

                    "face=ceiling,facing=north": { "model": f"beatback:block/{c}_pad", "x": 180 },
                    "face=ceiling,facing=east":  { "model": f"beatback:block/{c}_pad", "x": 180, "y": 90 },
                    "face=ceiling,facing=south": { "model": f"beatback:block/{c}_pad", "x": 180, "y": 180 },
                    "face=ceiling,facing=west":  { "model": f"beatback:block/{c}_pad", "x": 180, "y": 270 }
                }
            },
        f, indent=4)
    with open(f"../corebundle/src/main/resources/assets/beatback/models/block/{c}_pad.json", "w+") as f:
        dump(
            {
                "loader": "neoforge:obj",
                "model": "beatback:models/block/pad.obj",
                "textures": {
                    "0": f"beatback:block/{c.replace('green', 'lime')}",
                    "particle": f"beatback:block/{c.replace('green', 'lime')}"
                }
            },
        f, indent=4)
    with open(f"../corebundle/src/main/resources/assets/beatback/models/item/{c}_pad.json", "w+") as f:
        dump(
            {
                "parent": f"beatback:block/{c}_pad", 
                "display": {
                    "gui": {
                        "rotation": [ 30, 225, 0 ],
                        "translation": [ 0, 0, 0],
                        "scale":[ 0.625, 0.625, 0.625 ]
                    },
                    "ground": {
                        "rotation": [ 0, 0, 0 ],
                        "translation": [ 0, 3, 0],
                        "scale":[ 0.25, 0.25, 0.25 ]
                    },
                    "fixed": {
                        "rotation": [ 0, 0, 0 ],
                        "translation": [ 0, 0, 0],
                        "scale":[ 0.5, 0.5, 0.5 ]
                    },
                    "thirdperson_righthand": {
                        "rotation": [ 75, 45, 0 ],
                        "translation": [ 0, 2.5, 0],
                        "scale": [ 0.375, 0.375, 0.375 ]
                    },
                    "firstperson_righthand": {
                        "rotation": [ 0, 45, 0 ],
                        "translation": [ 0, 0, 0 ],
                        "scale": [ 0.40, 0.40, 0.40 ]
                    },
                    "firstperson_lefthand": {
                        "rotation": [ 0, 225, 0 ],
                        "translation": [ 0, 0, 0 ],
                        "scale": [ 0.40, 0.40, 0.40 ]
                    }
                }
            },
        f, indent=4)
    with open(f"../corebundle/src/main/resources/assets/beatback/items/{c}_pad.json", "w+") as f:
        dump(
            {
                "model": {
                    "type": "minecraft:model",
                    "model": f"beatback:item/{c}_pad"
                }
            },
        f, indent=4)

with open(f"../corebundle/src/main/resources/data/beatback/tags/block/color_blocks.json", "w+") as f:
    dump(
        {
            "values": [
                f"beatback:{c}_block" for c in COLORS
            ]
        },
    f, indent=4)
with open(f"../corebundle/src/main/resources/data/beatback/tags/item/color_block_items.json", "w+") as f:
    dump(
        {
            "values": [
                f"beatback:{c}_block_item" for c in COLORS
            ]
        },
    f, indent=4)
with open(f"../corebundle/src/main/resources/data/beatback/tags/block/slab_blocks.json", "w+") as f:
    dump(
        {
            "values": [
                f"beatback:{c}_slab_block" for c in COLORS
            ]
        },
    f, indent=4)
with open(f"../corebundle/src/main/resources/data/beatback/tags/block/empty_blocks.json", "w+") as f:
    dump(
        {
            "values": [
                f"beatback:{c}_empty_block" for c in COLORS
            ]
        },
    f, indent=4)
with open(f"../corebundle/src/main/resources/data/beatback/tags/block/empty_slab_blocks.json", "w+") as f:
    dump(
        {
            "values": [
                f"beatback:{c}_empty_slab_block" for c in COLORS
            ]
        },
    f, indent=4)
with open(f"../corebundle/src/main/resources/data/beatback/tags/block/spike_blocks.json", "w+") as f:
    dump(
        {
            "values": [
                f"beatback:{c}_spike_block" for c in COLORS
            ]
        },
    f, indent=4)
with open(f"../corebundle/src/main/resources/data/beatback/tags/block/slope_blocks.json", "w+") as f:
    dump(
        {
            "values": [
                f"beatback:{c}_slope_block" for c in COLORS
            ]
        },
    f, indent=4)
with open(f"../corebundle/src/main/resources/data/beatback/tags/block/pads.json", "w+") as f:
    dump(
        {
            "values": [
                f"beatback:{c}_pad" for c in PAD_COLORS
            ]
        },
    f, indent=4)