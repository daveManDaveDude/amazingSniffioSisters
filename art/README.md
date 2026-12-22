# Amazing Sniffio Sisters artwork

The eight original source PNGs in this folder were made using the built-in ImageGen tool. The packaging script [tools/art.cjs](../tools/art.cjs) cuts sprites from the sheets, scales the landscapes and packs the textures into [site/dist/assets](../site/dist/assets). It also draws the small pixel dogs, retro terrain and control icons. The browser and Android app use the same textures.

The modern title image was the character reference for the puppy frames and the composition reference for the retro title.

## Generation prompts

### [title.png](title.png)

```text
Use case: stylized-concept
Asset type: Professional, finished full bleed main menu artwork and title treatment for an ORIGINAL family platform video game, wide landscape 16:9. Breathtaking polished 3D animated feature film key art with colorful storybook painted details, high-end console quality.
A pair of wildly joyful, adorable, chibi anthropomorphic floppy-eared puppy adventurer sisters in mid jump, huge shiny eyes, round dark noses, little paws, big fluffy expressive floppy ears streaming behind, lively silhouettes, joyful mouths. One larger honey tan and white beagle with chestnut ears and a vivid raspberry pink silk scarf and matching pink sneakers, little brass aviator goggles perched above eyes, little brown backpack, white muzzle, the other slightly smaller black and white spaniel with a vivid teal scarf and teal sneakers, brass aviator goggles perched on forehead. No hats. Both fully visible on RIGHT HALF of canvas, leaping towards camera, outstretched paws, one higher and one lower. They are airborne just above a grass topped floating rock ledge with white daisies at bottom right corner. A small arc of 3 chunky shiny gold coins with embossed paw prints and a few four-point golden sparkles nearby. Sunny turquoise sky with fluffy towering ivory clouds and very distant whimsical lush floating islands, windmill and cascading waterfalls in blue atmospheric perspective. Bright warm rim light, gorgeous saturated colors and soft volume, sun glints.
Composition crucial: A BIG carefully typeset custom toy-like 3D arcade platform game logo on the LEFT ONLY, centered x=29% y=33%, occupying x=6% to 52%, y=9% to 56%: three tight stacked lines of legible, exuberant chunky round dimensional cartoon lettering slanted with energetic arcs and thick deep indigo extrusion, white keyline and glints. Exact words "AMAZING" (smallest, ivory on a curved raspberry red ribbon), then "SNIFFIO" (huge, golden yellow with orange shaded edging), then "SISTERS" (big, warm ivory). No other text. Keep the lower left area under the logo from 59% height to 94% completely free and clear with soft blue distant scenery, for buttons added later. Keep top right 12% clear blue sky for UI added later. Full bleed to all edges. No buttons, no UI, no frames, no watermark, no existing characters or brands.
```

### [retrotitle.png](retrotitle.png)

```text
Use the supplied title screen composition as reference, translate the whole thing into highly polished authentic colorful retro pixel art from an early 90s 16-bit game at apparent 320x180 pixel resolution. Keep logo size, exact spelling "AMAZING SNIFFIO SISTERS", each line of type and poses and colors of both pups in matching positions, black and white and tan and white puppies with their scarves, goggles and sneakers. Everything rendered with big blocky square pixels, clean step edge outlines and selective dithering, hard-edged pixel shading, limited colors. NO smooth gradients. Keep all lower left below logo free for menu, no lettering there. No added elements. Full bleed 16:9.
```

### [pups.png](pups.png)

```text
Use the two puppy sisters from the reference provided as CHARACTER DESIGN reference only. Create a transparent PNG game animation sprite sheet in a clean 4 x 4 grid, square composition of 16 isolated small full-body 3D rendered chibi character sprites with LARGE heads. Rich contrast, bright rim, recognizable silhouettes at tiny scale. All facing RIGHT in strict SIDE view. They wear aviator goggles above eyes, running on two legs like people with matching sneakers, scarves and backpack, bare fur, happy. Keep each entire sprite within its own square, same size, empty gap all around, evenly spaced, no overlap, no scenery or floor or dropshadow, no text, no visible grid, transparent background.
First two rows ONLY the tan beagle sister Pippa (pink scarf, pink sneakers). Row 1 four different poses: idle standing upright, idle sniffing slightly crouched, jumping up paw up, falling with paws out. Row 2 four frames of her running cycle: legs in wide stride, feet together in passing position, opposite leg wide stride, feet close in passing position.
Bottom two rows ONLY the smaller black and white spaniel sister Nell (teal scarf, teal sneakers). Row 3 four poses: idle standing upright, sniffing slightly crouched, jumping up one paw up, falling with paws out. Row 4 four frames of her run cycle: legs wide stride, feet together in passing position, opposite leg wide stride, feet close in passing position.
```

### [items.png](items.png)

```text
Use case: illustration-story. Asset: a square game sprite atlas 4 columns by 4 rows of 16 SEPARATE different collectible and enemy icons for a premium whimsical 3D cartoon console platform game. Transparent background. Arrange in perfectly regular 4x4 grid. Keep each object entirely within its own square with generous transparent margins. Very clean isolated silhouettes, bold shapes, dense vivid color, bright highlights, toy-like glossy detailed fully rendered, readable at small size. Front view looking straight on, no floor, shadows or visible grid. No text.
Row 1: (1) shiny chunky golden coin with a pawprint embossed, (2) shiny golden dog bone tilted, (3) shiny red heart, (4) shiny teal shield with gold paw print.
Row 2: (1) cubic wooden crate with a pink pawprint on front, (2) large hanging brass bell with red ribbon, (3) a magical open circular blue portal standing on a small gold base with a golden crown on top, (4) a red round trampoline spring pad with a silver coiled spring below.
Row 3: four different angry but appealing small enemy creatures, each has two little feet. (1) round plum violet fuzzy grumpy dust monster with bushy black angry eyebrows and orange feet, (2) cute red crab with big claws, (3) chubby yellow flying hornet with wings, (4) round blue angry bouncing blob slime with orange feet.
Row 4: (1) round black angry dust monster king with a big golden crown with red jewel and red cape and orange feet, (2) small bright red fireball with a face, (3) three sharp steel spikes in a row on a small dark base, (4) cluster of green grass leaves with white and pink daisies.
```

### [crowns.png](crowns.png)

```text
Use case: stylized-concept. An original 2D platformer boss SPRITE SHEET of eight distinct fantasy creatures in 3D rendered chibi console game style. LANDSCAPE wide aspect 2:1. Exactly FOUR columns by TWO rows, exactly EIGHT creatures, full body, facing viewer in a slightly three quarter front view, feet on same level per row. Each one fits in a square cell, extremely cute but grumpy and formidable with angry expressive eyebrows, HUGE eyes, little feet, round compact body, jewel-encrusted big GOLDEN CROWN on top of each head, rich contrast toy-like CGI, beautiful dimensional shading, dimensional highlights. Even spacing with clear space between all silhouettes and outer margins. Individually isolated silhouettes against truly transparent background. No floor, no shadows, no grid or numbers, no text.
Top row (left to right): 1. round fluffy angry purple dust ball beast with feet and gold crown. 2. red pirate crab king with gold crown and two great red pincers. 3. chunky furious queen bumblebee with little wings, striped yellow and black body with gold crown. 4. spunky round orange desert armadillo with gold crown.
Bottom row (left to right): 5. abominable fluffy white snow yeti king, blue horns, gold crown. 6. angry purple crystal golem with glowing cyan eyes and gold crown. 7. pudgy brass steampunk clockwork robot with iron fists and gold crown. 8. evil round black fire dragon with tiny red wings, glowing orange fiery eyes, golden crown with bright rubies.
```

### [ground.png](ground.png)

```text
Use case: illustration-story. Asset type: texture sheet for a console side scroller, a SQUARE texture atlas 1:1. Split the image into EXACTLY eight equal height horizontal strips each 1/8 of image height. Each strip covers the entire image width, seamlessly wrapping left to right. Each strip is a different ground texture for a side scrolling platform game, in a bright juicy three-dimensional cartoon storybook art style. SIDE VIEW straight on, NO perspective. Top 1/5 of each strip is a brightly lit horizontal lip of material atop dark rocks. Rest of each strip is solid dark chunky low-detail rocks in cross-section with subtle shading. Very clean and smooth. All strips stack directly edge to edge. No sky, no characters, NO empty space, no letters or numbers.
1st strip: vivid lime green soft tufts of grass covering rich chocolate brown rocky soil.
2nd strip: smooth warm pale yellow sand lip on rugged ochre coral stone.
3rd strip: lush deep green moss and trailing ivy over dark brown tree roots and bark.
4th strip: golden sunset orange sandstone lip on dark red canyon rocks.
5th strip: fluffy white snow with small icicles over dark blue ice blocks.
6th strip: amethyst crystals glowing purple over dark blue cave rocks.
7th strip: shining brass decorative gilded rim on shaded blue slate mechanical bricks.
8th strip: glowing red lava veins on dark black volcanic basalt.
```

### [skies1.png](skies1.png)

```text
Use case: illustration-story. Asset type: SKYBOX atlas for a beautiful 2.5D side-scrolling game. Make ONE wide 16:9 image split into EXACTLY FOUR equal full-bleed 16:9 panoramas aligned edge-to-edge in a perfectly regular 2x2 grid, no gaps or borders. Each is a different landscape for a family console game, painted in a sumptuous, bright and sunny, whimsical stylized animated feature style. Very clear shapes and expressive colors, golden light and soft shadows. Smooth enamel toy-like 3D detail, layered atmospheric perspective. Each is BACKGROUND ONLY, with very distant low contrast detail. No ground plane, no nearby objects, no soil cross sections, no platforms, no characters, no letters or numbers, no buttons, no UI, no frames. Each quadrant is an airy distant landscape seen from high above a valley with its main features at the center, sky fills top 45%, mist at bottom, edges free of focal features.
TOP LEFT: brilliant cyan blue sky, fluffy warm white clouds, lush green floating islands with tall white windmills, little stone viaduct, very tall waterfalls vanishing into blue mist.
TOP RIGHT: peaceful tropical turquoise sea, sandy little islets and bright coral reefs, a red striped lighthouse and sailing ship, palms under soft peach clouds at golden hour.
BOTTOM LEFT: misty enchanted woodland, huge arching trees framing distant treehouses, vines, shafts of chartreuse sunlight through glowing emerald canopy, teal blue mist.
BOTTOM RIGHT: Apricot sunset over the desert, silhouettes of great russet sandstone spires, golden domed towers in the distance, pink sky, soft amber light.
```

### [skies2.png](skies2.png)

```text
Use case: illustration-story. Asset type: SKYBOX atlas for a beautiful 2.5D side-scrolling game. Make ONE wide 16:9 image split into EXACTLY FOUR equal full-bleed 16:9 panoramas aligned edge-to-edge in a perfectly regular 2x2 grid, no gaps or borders. Each is a different landscape for a family console game, painted in a sumptuous, bright and sunny, whimsical stylized animated feature style. Very clear shapes and expressive colors, golden light and soft shadows. Smooth enamel toy-like 3D detail, layered atmospheric perspective. Each is BACKGROUND ONLY, with very distant low contrast detail. No ground plane, no nearby objects, no soil cross sections, no platforms, no characters, no letters or numbers, no buttons, no UI, no frames. Each quadrant is an airy distant landscape seen from high above a valley with its main features at the center, sky fills top 45%, mist at bottom, edges free of focal features.
TOP LEFT: frozen snow capped mountains, chalet village with gold lights, snow pine trees, mountain lake, rosy dawn and cool blue sky.
TOP RIGHT: dark magical cavern with giant luminous purple crystals, glowing blue crystal spires and underground waterfalls, tiny stars of bioluminescence, lavender mist.
BOTTOM LEFT: brilliant royal blue skies above the clouds, art deco golden airships, balloons and brass clock towers emerging from billows of fluffy warm clouds and distant soft lilac mountains.
BOTTOM RIGHT: Epic high fantasy ebony black spired castle with red glowing windows and dramatic mountains, plumes of smoke and lava waterfalls, golden orange sun against fiery pink twilight sky.
```
