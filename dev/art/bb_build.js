// Builds the dummy in its own Blockbench tab from model_spec.json (make_model.py) with the painted texture, saves
// dummy.bbmodel and closes the tab. Shared Blockbench: only ever touches the tab it made.
(async function () {
    const fs = require('fs');
    const root = '/home/emppu/Projects/Minecraft Datapacks/mods/WhimsyDummy/';
    const dir = root + 'dev/art/';
    const spec = JSON.parse(fs.readFileSync(dir + 'model_spec.json', 'utf8'));
    newProject(Formats.free);
    const mine = Project;
    Project.name = 'whimsy_dummy';
    Project.box_uv = true;
    Project.texture_width = spec.texture[0];
    Project.texture_height = spec.texture[1];
    const t = new Texture({name: 'dummy', uv_width: spec.texture[0], uv_height: spec.texture[1]});
    t.fromDataURL('data:image/png;base64,' + fs.readFileSync(root + 'src/main/resources/assets/whimsy_dummy/textures/entity/dummy.png').toString('base64'));
    t.add(false);
    const made = {};
    for (const g of spec.groups) {
        const group = new Group({name: g.name, origin: g.pivot, rotation: g.rot || [0, 0, 0]});
        if (g.parent) group.addTo(made[g.parent]);
        group.init();
        made[g.name] = group;
        for (const c of g.cubes) {
            const cube = new Cube({name: c.name, from: c.from, to: c.to, origin: c.origin || g.pivot, rotation: c.rot || [0, 0, 0], box_uv: true, uv_offset: c.uv}).addTo(group).init();
            cube.applyTexture(t, true);
        }
    }
    await new Promise(r => setTimeout(r, 600));
    mine.select();
    Canvas.updateAll();
    Blockbench.writeFile(dir + 'dummy.bbmodel', {content: Codecs.project.compile()});
    const result = {cubes: Cube.all.length, groups: Group.all.length};
    await mine.close(true);
    return result;
})();
