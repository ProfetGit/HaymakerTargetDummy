// Builds the scarecrow in its own Blockbench tab from model_spec.json (make_model.py) and saves scarecrow.bbmodel
// (SNAP picks a snapshot name such as scarecrow_v1.bbmodel). Shared Blockbench: own global WD, own tab by uuid.
(function () {
    const fs = require('fs');
    const dir = '/home/emppu/Projects/Minecraft Datapacks/mods/WhimsyDummy/dev/art/';
    const spec = JSON.parse(fs.readFileSync(dir + 'model_spec.json', 'utf8'));
    window.WD = window.WD || {};
    const old = ModelProject.all.find(p => p.uuid === window.WD.uuid);
    if (old) { old.select(); old.close(true); }
    newProject(Formats.free);
    Project.name = 'scarecrow';
    Project.box_uv = true;
    Project.texture_width = spec.texture[0];
    Project.texture_height = spec.texture[1];
    window.WD.uuid = Project.uuid;
    const t = new Texture({name: 'scarecrow', uv_width: spec.texture[0], uv_height: spec.texture[1]});
    const png = dir + 'out/scarecrow.png';
    const url = fs.existsSync(png) ? 'data:image/png;base64,' + fs.readFileSync(png).toString('base64') : blankPNG(spec.texture[0], spec.texture[1]);
    t.fromDataURL(url);
    t.name = 'scarecrow';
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
    Canvas.updateAll();
    function blankPNG(w, h) {
        const cv = document.createElement('canvas');
        cv.width = w; cv.height = h;
        return cv.toDataURL();
    }
    Blockbench.writeFile(dir + 'scarecrow.bbmodel', {content: Codecs.project.compile()});
    return {uuid: Project.uuid, cubes: Cube.all.length, groups: Group.all.length};
})();
